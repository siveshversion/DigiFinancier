package com.cognitionthirst.mask.digifinancier;

import android.content.SharedPreferences;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import org.json.JSONArray;
import org.json.JSONObject;

public class NotificationListener extends NotificationListenerService {
    
    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        String packageName = sbn.getPackageName();
        String title = "";
        String text = "";
        
        if (sbn.getNotification().extras != null) {
            title = sbn.getNotification().extras.getString("android.title", "");
            text = sbn.getNotification().extras.getString("android.text", "");
        }
        
        String fullText = title + " " + text;
        
        if (isTransactionNotification(fullText)) {
            saveTransaction(fullText, System.currentTimeMillis());
        }
    }
    
    private boolean isTransactionNotification(String text) {
        return text.matches(".*(?:debited|credited|spent|paid|received|deposited).*(?:Rs\\.?|INR|₹).*");
    }
    
    private void saveTransaction(String body, long date) {
        try {
            SharedPreferences prefs = getSharedPreferences("transactions", MODE_PRIVATE);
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
            android.util.Log.e("NotificationListener", "Error saving transaction", e);
        }
    }
}
