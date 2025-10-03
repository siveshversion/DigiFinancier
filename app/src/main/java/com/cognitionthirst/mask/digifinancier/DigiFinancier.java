package com.cognitionthirst.mask.digifinancier;

import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import androidx.annotation.NonNull;
import com.google.android.material.navigation.NavigationView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.activity.OnBackPressedCallback;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;


import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;



import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.TimeZone;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

public class DigiFinancier extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    FirebaseRemoteConfig mFirebaseRemoteConfig;

    private ActivityResultLauncher<Intent> overlayPermissionLauncher;




    TextView textview;

     private static final int CODE_DRAW_OVER_OTHER_APP_PERMISSION = 2084;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_digi_financier);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Register activity result launcher for overlay permission
        overlayPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    // After returning from settings, check permission
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        if (!Settings.canDrawOverlays(DigiFinancier.this)) {
                            Toast.makeText(DigiFinancier.this, "Overlay permission not granted", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        // Handle back press with OnBackPressedDispatcher
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                } else {
                    finish();
                }
            }
        });


        //Check if the application has draw over other apps permission or not?
        //This permission is by default available for API<23. But for API > 23
        //you have to ask for the permission in runtime.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {

            //If the draw over permission is not available open the settings screen
            //to grant the permission.
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            overlayPermissionLauncher.launch(intent);
        }


        TextView date = findViewById(R.id.date);

        Calendar cal = Calendar.getInstance(TimeZone.getDefault());



        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        date.setText(sdf.format(cal.getTime()));







        findViewById(R.id.btnExpenseTracker).setOnClickListener(v -> {
            startActivity(new Intent(DigiFinancier.this, ExpenseTracker.class));
        });

        final TypeWriter tw = (TypeWriter) findViewById(R.id.about_app);
        tw.setText("");
        tw.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
        tw.setCharacterDelay(150);
        tw.animateText("Finance your Time Instead of Money. \n Coz Time is Precious You Know. \n So Invest It Wisely! ");




        textview= (TextView) findViewById(R.id.message);

        mFirebaseRemoteConfig = FirebaseRemoteConfig.getInstance();


        // Use fetchAndActivate which fetches and activates in one call (avoids deprecated separate fetch/activate)
        mFirebaseRemoteConfig.fetchAndActivate()
                .addOnCompleteListener(this, new OnCompleteListener<Boolean>() {
                    @Override
                    public void onComplete(@NonNull Task<Boolean> task) {
                        if (task.isSuccessful()) {
                            // fetchAndActivate succeeded; activated indicates whether the fetched configs were activated
                            boolean activated = task.getResult();
                            android.util.Log.d("DigiFinancier", "RemoteConfig fetchAndActivate success, activated=" + activated);
                        } else {
                            android.util.Log.w("DigiFinancier", "RemoteConfig fetchAndActivate failed", task.getException());
                        }
                        displayWelcomeMessage();
                    }
                });




        
        } catch (Exception e) {
            android.util.Log.e("DigiFinancier", "Error in onCreate", e);
            Toast.makeText(this, "App loading error", Toast.LENGTH_SHORT).show();
            // Fallback to login
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }
    }

    private void displayWelcomeMessage() {

        textview.setText(mFirebaseRemoteConfig.getString("message"));
    }




    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.digi_financier, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_settings) {




            Intent cinemaIntent = new Intent(this, Setting.class);
            startActivity(cinemaIntent);


            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @SuppressWarnings("StatementWithEmptyBody")


    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        // Handle navigation view item clicks here.
        int id = item.getItemId();


        if (id == R.id.nav_digitant) {
            Intent cinemaIntent = new Intent(this, Dashboard.class);
            startActivity(cinemaIntent);
        }

        else if (id == R.id.utilities) {
            Intent cinemaIntent = new Intent(this,Utilities.class);
            startActivity(cinemaIntent);
        }
        else if (id == R.id.help) {
            Intent cinemaIntent = new Intent(this,Help.class);
            startActivity(cinemaIntent);
        }
        else if (id == R.id.nav_developer) {
            Intent cinemaIntent = new Intent(this, Developer.class);
            startActivity(cinemaIntent);
        } else if (id == R.id.nav_share) {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse("https://play.google.com/store/apps/details?id=com.cognitionthirst.mask.digifinancier"));
            startActivity(intent);

        } else if (id == R.id.nav_send) {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto: Siveshversion@gmail.com"));
            startActivity(Intent.createChooser(emailIntent, "Send feedback"));
        }

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }






}