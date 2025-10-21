package com.cognitionthirst.mask.digifinancier;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.utils.ColorTemplate;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ExpenseTracker extends AppCompatActivity {
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("(?:Rs\\.?|INR|₹)\\s*([0-9,]+\\.?[0-9]*)", Pattern.CASE_INSENSITIVE);
    private static final String[] BANKS = {"HDFC", "ICICI", "SBI", "AXIS", "KOTAK", "PNB", "BOB", "CANARA", "UNION", "IDBI", "YES", "INDUSIND"};
    private static final String[] MONTHS = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
    
    private PieChart pieChart;
    private BarChart barChart;
    private LineChart lineChart;
    private RecyclerView recyclerView;
    private final List<Transaction> transactions = new ArrayList<>();
    private Map<String, Double> bankExpenses;
    private double[] monthlyExpenses;
    private int selectedCategory = 0, selectedChartType = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_tracker);
        
        initViews();
        setupSpinners();
        checkPermissions();
    }
    
    private void initViews() {
        pieChart = findViewById(R.id.pieChart);
        barChart = findViewById(R.id.barChart);
        lineChart = findViewById(R.id.lineChart);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);
    }
    
    private void setupSpinners() {
        Spinner categorySpinner = findViewById(R.id.spinnerCategory);
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, new String[]{"Bank-wise", "Monthly"});
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);
        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { selectedCategory = pos; updateChart(); }
            public void onNothingSelected(AdapterView<?> p) {}
        });
        
        Spinner chartTypeSpinner = findViewById(R.id.spinnerChartType);
        ArrayAdapter<String> chartTypeAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, new String[]{"Pie Chart", "Bar Chart", "Line Chart"});
        chartTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        chartTypeSpinner.setAdapter(chartTypeAdapter);
        chartTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { selectedChartType = pos; updateChart(); }
            public void onNothingSelected(AdapterView<?> p) {}
        });
    }
    
    private void checkPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("SMS Access Required")
                .setMessage("DigiFinancier needs SMS access to automatically track your bank transactions and expenses. We only read transaction messages.")
                .setPositiveButton("Allow", (d, w) -> requestSmsPermissions())
                .setNegativeButton("Deny", null)
                .setCancelable(false)
                .show();
        } else {
            loadTransactions();
        }
    }
    
    private void requestSmsPermissions() {
        androidx.core.app.ActivityCompat.requestPermissions(this, 
            new String[]{
                Manifest.permission.READ_SMS, 
                Manifest.permission.RECEIVE_SMS,
                Manifest.permission.SEND_SMS
            }, 101);
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 101 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            loadTransactions();
        } else {
            Toast.makeText(this, "SMS permission denied. Limited functionality.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED) {
            loadTransactions();
        }
    }

    private void loadTransactions() {
        new Thread(() -> {
            transactions.clear();
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED) {
                readFromSmsInbox();
            }
            readFromSharedPreferences();
            runOnUiThread(this::processAndDisplay);
        }).start();
    }
    
    private void readFromSmsInbox() {
        try (Cursor cursor = getContentResolver().query(Uri.parse("content://sms/inbox"), new String[]{"body", "date"}, null, null, "date DESC LIMIT 100")) {
            if (cursor != null) {
                int bodyIdx = cursor.getColumnIndexOrThrow("body"), dateIdx = cursor.getColumnIndexOrThrow("date");
                while (cursor.moveToNext()) {
                    Transaction t = parseTransaction(cursor.getString(bodyIdx), cursor.getLong(dateIdx));
                    if (t != null) transactions.add(t);
                }
            }
        } catch (Exception e) {
            android.util.Log.e("ExpenseTracker", "SMS read error", e);
        }
    }
    
    private void readFromSharedPreferences() {
        try {
            SharedPreferences prefs = getSharedPreferences("transactions", MODE_PRIVATE);
            JSONArray array = new JSONArray(prefs.getString("data", "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                Transaction t = parseTransaction(obj.getString("body"), obj.getLong("date"));
                if (t != null) transactions.add(t);
            }
        } catch (Exception e) {
            android.util.Log.e("ExpenseTracker", "Prefs read error", e);
        }
    }

    private Transaction parseTransaction(String sms, long date) {
        String lower = sms.toLowerCase();
        boolean isDebit = lower.contains("debited") || lower.contains("spent") || lower.contains("paid");
        boolean isCredit = lower.contains("credited") || lower.contains("received") || lower.contains("deposited");
        if (!isDebit && !isCredit) return null;
        
        Matcher m = AMOUNT_PATTERN.matcher(sms);
        if (m.find()) {
            try {
                double amt = Double.parseDouble(m.group(1).replace(",", ""));
                String bank = extractBank(sms.toUpperCase());
                return new Transaction(amt, date, sms.substring(0, Math.min(60, sms.length())), isDebit ? "DEBIT" : "CREDIT", bank);
            } catch (NumberFormatException e) { return null; }
        }
        return null;
    }
    
    private String extractBank(String upperSms) {
        for (String bank : BANKS) if (upperSms.contains(bank)) return bank;
        return "UNKNOWN";
    }

    private void processAndDisplay() {
        if (transactions.isEmpty()) return;
        
        recyclerView.setAdapter(new TransactionAdapter(transactions));
        bankExpenses = new HashMap<>();
        monthlyExpenses = new double[12];
        Calendar cal = Calendar.getInstance();
        
        for (Transaction t : transactions) {
            if ("DEBIT".equals(t.type)) {
                bankExpenses.merge(t.bank, t.amount, Double::sum);
                cal.setTimeInMillis(t.date);
                monthlyExpenses[cal.get(Calendar.MONTH)] += t.amount;
            }
        }
        updateChart();
    }
    
    private void updateChart() {
        pieChart.setVisibility(selectedChartType == 0 ? View.VISIBLE : View.GONE);
        barChart.setVisibility(selectedChartType == 1 ? View.VISIBLE : View.GONE);
        lineChart.setVisibility(selectedChartType == 2 ? View.VISIBLE : View.GONE);
        
        if (transactions.isEmpty()) return;
        
        if (selectedCategory == 0) {
            if (selectedChartType == 0) setupPieChart(bankExpenses, "Bank-wise\nExpenses");
            else if (selectedChartType == 1) setupBarChart(bankExpenses);
            else setupLineChart(bankExpenses);
        } else {
            if (selectedChartType == 0) setupMonthlyPieChart();
            else if (selectedChartType == 1) setupMonthlyBarChart();
            else setupMonthlyLineChart();
        }
    }
    
    private void setupPieChart(Map<String, Double> data, String centerText) {
        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Double> e : data.entrySet()) if (e.getValue() > 0) entries.add(new PieEntry(e.getValue().floatValue(), e.getKey()));
        if (entries.isEmpty()) { pieChart.clear(); return; }
        
        PieDataSet ds = new PieDataSet(entries, "");
        ds.setColors(ColorTemplate.MATERIAL_COLORS);
        ds.setValueTextSize(14f);
        ds.setValueTextColor(Color.WHITE);
        ds.setSliceSpace(3f);
        
        pieChart.setData(new PieData(ds));
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(40f);
        pieChart.setCenterText(centerText);
        pieChart.setCenterTextSize(16f);
        pieChart.setDescription(null);
        pieChart.getLegend().setTextSize(12f);
        pieChart.animateY(800);
        pieChart.invalidate();
    }
    
    private void setupMonthlyPieChart() {
        List<PieEntry> entries = new ArrayList<>();
        for (int i = 0; i < 12; i++) if (monthlyExpenses[i] > 0) entries.add(new PieEntry((float) monthlyExpenses[i], MONTHS[i]));
        if (entries.isEmpty()) { pieChart.clear(); return; }
        
        PieDataSet ds = new PieDataSet(entries, "");
        ds.setColors(ColorTemplate.COLORFUL_COLORS);
        ds.setValueTextSize(14f);
        ds.setValueTextColor(Color.WHITE);
        
        pieChart.setData(new PieData(ds));
        pieChart.setDrawHoleEnabled(true);
        pieChart.setCenterText("Monthly\nExpenses");
        pieChart.setDescription(null);
        pieChart.animateY(800);
        pieChart.invalidate();
    }
    
    private void setupBarChart(Map<String, Double> data) {
        List<BarEntry> entries = new ArrayList<>();
        int i = 0;
        for (Map.Entry<String, Double> e : data.entrySet()) if (e.getValue() > 0) entries.add(new BarEntry(i++, e.getValue().floatValue()));
        
        BarDataSet ds = new BarDataSet(entries, "Bank-wise");
        ds.setColors(ColorTemplate.MATERIAL_COLORS);
        barChart.setData(new BarData(ds));
        barChart.setDescription(null);
        barChart.animateY(800);
        barChart.invalidate();
    }
    
    private void setupMonthlyBarChart() {
        List<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < 12; i++) if (monthlyExpenses[i] > 0) entries.add(new BarEntry(i, (float) monthlyExpenses[i]));
        
        BarDataSet ds = new BarDataSet(entries, "Monthly");
        ds.setColors(ColorTemplate.COLORFUL_COLORS);
        barChart.setData(new BarData(ds));
        barChart.setDescription(null);
        barChart.animateY(800);
        barChart.invalidate();
    }
    
    private void setupLineChart(Map<String, Double> data) {
        List<Entry> entries = new ArrayList<>();
        int i = 0;
        for (Map.Entry<String, Double> e : data.entrySet()) if (e.getValue() > 0) entries.add(new Entry(i++, e.getValue().floatValue()));
        
        LineDataSet ds = new LineDataSet(entries, "Bank-wise");
        ds.setColor(Color.rgb(237, 134, 71));
        ds.setLineWidth(2f);
        ds.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        lineChart.setData(new LineData(ds));
        lineChart.setDescription(null);
        lineChart.animateX(800);
        lineChart.invalidate();
    }
    
    private void setupMonthlyLineChart() {
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < 12; i++) entries.add(new Entry(i, (float) monthlyExpenses[i]));
        
        LineDataSet ds = new LineDataSet(entries, "Monthly");
        ds.setColor(Color.rgb(237, 134, 71));
        ds.setLineWidth(2f);
        ds.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        lineChart.setData(new LineData(ds));
        lineChart.setDescription(null);
        lineChart.animateX(800);
        lineChart.invalidate();
    }

    static class Transaction {
        double amount;
        long date;
        String description, type, bank;
        Transaction(double amount, long date, String description, String type, String bank) {
            this.amount = amount; this.date = date; this.description = description; this.type = type; this.bank = bank;
        }
    }
}
