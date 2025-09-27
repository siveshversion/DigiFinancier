package com.cognitionthirst.mask.digifinancier;

import android.content.Intent;
import android.content.SharedPreferences;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;


public class Default extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_default);

        try {
            SharedPreferences settings = getSharedPreferences("prefs", 0);
            boolean firstRun = settings.getBoolean("firstRun", false);
            if (!firstRun) {
                SharedPreferences.Editor editor = settings.edit();
                editor.putBoolean("firstRun", true);
                editor.apply();
                Intent i = new Intent(Default.this, IntroActivity.class);
                startActivity(i);
                finish();
            } else {
                Intent a = new Intent(Default.this, Splashscreen.class);
                startActivity(a);
                finish();
            }
        } catch (Exception e) {
            android.util.Log.e("Default", "Error in onCreate", e);
            try {
                Intent fallback = new Intent(Default.this, LoginActivity.class);
                startActivity(fallback);
                finish();
            } catch (Exception ex) {
                android.util.Log.e("Default", "Critical error - cannot start LoginActivity", ex);
                System.exit(1);
            }
        }


    }

}
