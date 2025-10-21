package com.cognitionthirst.mask.digifinancier;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsMessage;
import androidx.core.content.ContextCompat;
import org.json.JSONArray;
import org.json.JSONObject;

public class SmsReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (ContextCompat.checkSelfPermission(context, "android.permission.READ_SMS") != PackageManager.PERMISSION_GRANTED) {
            android.util.Log.e("SmsReceiver", "READ_SMS permission not granted");
            return;
        }
        Bundle bundle = intent.getExtras();
        if (bundle != null) {
            Object[] pdus = (Object[]) bundle.get("pdus");
            if (pdus != null) {
                for (Object pdu : pdus) {
                    SmsMessage sms = SmsMessage.createFromPdu((byte[]) pdu);
                    String body = sms.getMessageBody();
                    long date = sms.getTimestampMillis();
                    
                    if (isTransactionSms(body)) {
                        saveTransaction(context, body, date);
                    }
                }
            }
        }
    }
    
    private boolean isTransactionSms(String body) {
        return body.matches(".*(?:debited|credited|spent|paid|received|deposited).*(?:Rs\\.?|INR|₹).*");
    }
    
    private void saveTransaction(Context context, String body, long date) {
        try {
            SharedPreferences prefs = context.getSharedPreferences("transactions", Context.MODE_PRIVATE);
            String existing = prefs.getString("data", "[]");
            JSONArray array = new JSONArray(existing);
            
            JSONObject transaction = new JSONObject();
            transaction.put("body", body);
            transaction.put("date", date);
            array.put(transaction);
            
            if (array.length() > 100) {
                array.remove(0);
            }
            
            prefs.edit().putString("data", array.toString()).apply();
        } catch (Exception e) {
            android.util.Log.e("SmsReceiver", "Error saving transaction", e);
        }
    }
}
