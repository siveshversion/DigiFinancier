package com.cognitionthirst.mask.digifinancier;

import android.app.Application;
import com.google.firebase.FirebaseApp;

public class DigiFinancierApplication extends Application {
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        // Initialize Firebase
        FirebaseApp.initializeApp(this);
    }
}