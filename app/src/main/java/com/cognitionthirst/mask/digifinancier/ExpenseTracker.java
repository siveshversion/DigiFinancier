package com.cognitionthirst.mask.digifinancier;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.github.mikephil.charting.components.Legend;
import android.widget.Button;
import android.view.View;
import android.graphics.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ExpenseTracker extends AppCompatActivity {
    private static final int SMS_PERMISSION_CODE = 101;
    private PieChart pieChart;
    private BarChart barChart;
    private LineChart lineChart;
    private RecyclerView recyclerView;
    private List<Transaction> transactions = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_tracker);

        pieChart = findViewById(R.id.pieChart);
        barChart = findViewById(R.id.barChart);
        lineChart = findViewById(R.id.lineChart);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        findViewById(R.id.btnPieChart).setOnClickListener(v -> showChart(0));
        findViewById(R.id.btnBarChart).setOnClickListener(v -> showChart(1));
        findViewById(R.id.btnLineChart).setOnClickListener(v -> showChart(2));

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_SMS}, SMS_PERMISSION_CODE);
        } else {
            readSMSAndExtractExpenses();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            readSMSAndExtractExpenses();
        } else {
            Toast.makeText(this, "SMS permission required", Toast.LENGTH_SHORT).show();
        }
    }

    private void readSMSAndExtractExpenses() {
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            readFromSharedPreferences();
        } else {
            readFromSmsInbox();
        }
        displayData();
    }
    
    private void readFromSharedPreferences() {
        try {
            android.content.SharedPreferences prefs = getSharedPreferences("transactions", MODE_PRIVATE);
            String data = prefs.getString("data", "[]");
            org.json.JSONArray array = new org.json.JSONArray(data);
            
            for (int i = 0; i < array.length(); i++) {
                org.json.JSONObject obj = array.getJSONObject(i);
                String body = obj.getString("body");
                long date = obj.getLong("date");
                Transaction transaction = parseTransaction(body, date);
                if (transaction != null) {
                    transactions.add(transaction);
                }
            }
        } catch (Exception e) {
            android.util.Log.e("ExpenseTracker", "Error reading transactions", e);
            Toast.makeText(this, "No transactions found. SMS will be captured automatically.", Toast.LENGTH_LONG).show();
        }
    }
    
    private void readFromSmsInbox() {
        Uri uri = Uri.parse("content://sms/inbox");
        Cursor cursor = getContentResolver().query(uri, null, null, null, "date DESC");

        if (cursor != null && cursor.moveToFirst()) {
            int bodyIndex = cursor.getColumnIndex("body");
            int dateIndex = cursor.getColumnIndex("date");

            do {
                String body = cursor.getString(bodyIndex);
                long date = cursor.getLong(dateIndex);
                Transaction transaction = parseTransaction(body, date);
                if (transaction != null) {
                    transactions.add(transaction);
                }
            } while (cursor.moveToNext() && transactions.size() < 50);
            cursor.close();
        }
    }

    private Transaction parseTransaction(String sms, long date) {
        Pattern pattern = Pattern.compile("(?:Rs\\.?|INR|₹)\\s*([0-9,]+\\.?[0-9]*)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(sms);
        
        if (matcher.find()) {
            String amountStr = matcher.group(1).replace(",", "");
            double amount = Double.parseDouble(amountStr);
            
            boolean isDebit = sms.toLowerCase().contains("debited") || sms.toLowerCase().contains("spent") || sms.toLowerCase().contains("paid");
            boolean isCredit = sms.toLowerCase().contains("credited") || sms.toLowerCase().contains("received") || sms.toLowerCase().contains("deposited");
            
            if (isDebit || isCredit) {
                String bank = extractBank(sms);
                String type = isDebit ? "DEBIT" : "CREDIT";
                return new Transaction(amount, date, sms.substring(0, Math.min(60, sms.length())), type, bank);
            }
        }
        return null;
    }
    
    private String extractBank(String sms) {
        String[] banks = {"HDFC", "ICICI", "SBI", "AXIS", "KOTAK", "PNB", "BOB", "CANARA", "UNION", "IDBI", "YES", "INDUSIND"};
        for (String bank : banks) {
            if (sms.toUpperCase().contains(bank)) {
                return bank;
            }
        }
        return "UNKNOWN";
    }

    private void showChart(int type) {
        pieChart.setVisibility(type == 0 ? View.VISIBLE : View.GONE);
        barChart.setVisibility(type == 1 ? View.VISIBLE : View.GONE);
        lineChart.setVisibility(type == 2 ? View.VISIBLE : View.GONE);
    }
    
    private void displayData() {
        recyclerView.setAdapter(new TransactionAdapter(transactions));

        if (!transactions.isEmpty()) {
            java.util.Map<String, Double> bankExpenses = new java.util.HashMap<>();
            double[] monthlyExpenses = new double[12];
            
            for (Transaction t : transactions) {
                java.util.Calendar cal = java.util.Calendar.getInstance();
                cal.setTimeInMillis(t.date);
                int month = cal.get(java.util.Calendar.MONTH);
                
                if (t.type.equals("DEBIT")) {
                    monthlyExpenses[month] += t.amount;
                    bankExpenses.put(t.bank, bankExpenses.getOrDefault(t.bank, 0.0) + t.amount);
                }
            }
            
            setupPieChart(bankExpenses);
            setupBarChart(monthlyExpenses);
            setupLineChart(monthlyExpenses);
        }
    }
    
    private void setupPieChart(java.util.Map<String, Double> bankExpenses) {
        ArrayList<PieEntry> entries = new ArrayList<>();
        for (java.util.Map.Entry<String, Double> entry : bankExpenses.entrySet()) {
            entries.add(new PieEntry(entry.getValue().floatValue(), entry.getKey()));
        }
        
        PieDataSet dataSet = new PieDataSet(entries, "Bank-wise Expenses");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.WHITE);
        
        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(40f);
        pieChart.setTransparentCircleRadius(45f);
        pieChart.setDescription(null);
        pieChart.getLegend().setEnabled(true);
        pieChart.animateY(1000);
        pieChart.invalidate();
    }
    
    private void setupBarChart(double[] monthlyExpenses) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
        
        for (int i = 0; i < 12; i++) {
            if (monthlyExpenses[i] > 0) {
                entries.add(new BarEntry(i, (float) monthlyExpenses[i]));
            }
        }
        
        BarDataSet dataSet = new BarDataSet(entries, "Monthly Expenses");
        dataSet.setColors(ColorTemplate.COLORFUL_COLORS);
        dataSet.setValueTextSize(10f);
        
        BarData data = new BarData(dataSet);
        barChart.setData(data);
        barChart.setDescription(null);
        barChart.animateY(1000);
        barChart.invalidate();
    }
    
    private void setupLineChart(double[] monthlyExpenses) {
        ArrayList<Entry> entries = new ArrayList<>();
        
        for (int i = 0; i < 12; i++) {
            entries.add(new Entry(i, (float) monthlyExpenses[i]));
        }
        
        LineDataSet dataSet = new LineDataSet(entries, "Monthly Trend");
        dataSet.setColor(Color.rgb(237, 134, 71));
        dataSet.setCircleColor(Color.rgb(237, 134, 71));
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);
        dataSet.setValueTextSize(10f);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        
        LineData data = new LineData(dataSet);
        lineChart.setData(data);
        lineChart.setDescription(null);
        lineChart.animateX(1000);
        lineChart.invalidate();
    }

    static class Transaction {
        double amount;
        long date;
        String description;
        String type;
        String bank;

        Transaction(double amount, long date, String description, String type, String bank) {
            this.amount = amount;
            this.date = date;
            this.description = description;
            this.type = type;
            this.bank = bank;
        }
    }
}
