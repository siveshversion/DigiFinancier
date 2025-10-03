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
import com.jjoe64.graphview.GraphView;
import com.jjoe64.graphview.series.DataPoint;
import com.jjoe64.graphview.series.LineGraphSeries;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ExpenseTracker extends AppCompatActivity {
    private static final int SMS_PERMISSION_CODE = 101;
    private GraphView graphView;
    private RecyclerView recyclerView;
    private List<Transaction> transactions = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_tracker);

        graphView = findViewById(R.id.graph);
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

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

        displayData();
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

    private void displayData() {
        recyclerView.setAdapter(new TransactionAdapter(transactions));

        if (!transactions.isEmpty()) {
            double[] monthlyExpenses = new double[12];
            for (Transaction t : transactions) {
                java.util.Calendar cal = java.util.Calendar.getInstance();
                cal.setTimeInMillis(t.date);
                int month = cal.get(java.util.Calendar.MONTH);
                if (t.type.equals("DEBIT")) {
                    monthlyExpenses[month] += t.amount;
                }
            }
            
            DataPoint[] dataPoints = new DataPoint[12];
            for (int i = 0; i < 12; i++) {
                dataPoints[i] = new DataPoint(i + 1, monthlyExpenses[i]);
            }
            LineGraphSeries<DataPoint> series = new LineGraphSeries<>(dataPoints);
            graphView.addSeries(series);
            graphView.setTitle("Monthly Expenses");
            graphView.getViewport().setScalable(true);
            graphView.getViewport().setScrollable(true);
        }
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
