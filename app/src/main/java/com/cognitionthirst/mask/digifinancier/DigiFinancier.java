package com.cognitionthirst.mask.digifinancier;

import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.remoteconfig.FirebaseRemoteConfig;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class DigiFinancier extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
    private FirebaseRemoteConfig remoteConfig;
    private TextView messageView;
    private DrawerLayout drawer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_digi_financier);
            setupToolbar();
            setupDrawer();
            setupViews();
            loadRemoteConfig();
        } catch (Exception e) {
            android.util.Log.e("DigiFinancier", "Error in onCreate", e);
            Toast.makeText(this, "App loading error", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }
    }

    private void setupToolbar() {
        setSupportActionBar(findViewById(R.id.toolbar));
    }

    private void setupDrawer() {
        drawer = findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawer, findViewById(R.id.toolbar), 
            R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();
        
        ((NavigationView) findViewById(R.id.nav_view)).setNavigationItemSelectedListener(this);
        
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            public void handleOnBackPressed() {
                if (drawer.isDrawerOpen(GravityCompat.START)) drawer.closeDrawer(GravityCompat.START);
                else finish();
            }
        });
    }

    private void setupViews() {
        TextView date = findViewById(R.id.date);
        date.setText(new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Calendar.getInstance().getTime()));
        
        findViewById(R.id.btnExpenseTracker).setOnClickListener(v -> {
            startActivity(new Intent(DigiFinancier.this, ExpenseTracker.class));
        });
        
        TypeWriter tw = findViewById(R.id.about_app);
        tw.setText("");
        tw.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
        tw.setCharacterDelay(150);
        tw.animateText("Finance your Time Instead of Money. \n Coz Time is Precious You Know. \n So Invest It Wisely! ");
        
        messageView = findViewById(R.id.message);
    }

    private void loadRemoteConfig() {
        remoteConfig = FirebaseRemoteConfig.getInstance();
        remoteConfig.fetchAndActivate().addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) {
                android.util.Log.d("DigiFinancier", "RemoteConfig success: " + task.getResult());
            }
            messageView.setText(remoteConfig.getString("message"));
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.digi_financier, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            startActivity(new Intent(this, Setting.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        int id = item.getItemId();
        Intent intent = null;
        
        if (id == R.id.nav_digitant) intent = new Intent(this, Dashboard.class);
        else if (id == R.id.utilities) intent = new Intent(this, Utilities.class);
        else if (id == R.id.help) intent = new Intent(this, Help.class);
        else if (id == R.id.nav_developer) intent = new Intent(this, Developer.class);
        else if (id == R.id.nav_share) {
            intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.cognitionthirst.mask.digifinancier"));
        } else if (id == R.id.nav_send) {
            intent = Intent.createChooser(new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:Siveshversion@gmail.com")), "Send feedback");
        }
        
        if (intent != null) startActivity(intent);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }
}
