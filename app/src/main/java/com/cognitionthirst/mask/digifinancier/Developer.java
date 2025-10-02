package com.cognitionthirst.mask.digifinancier;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.OnBackPressedCallback;
import android.view.View;

import com.github.clans.fab.FloatingActionButton;
import com.github.clans.fab.FloatingActionMenu;
import com.hitomi.cmlibrary.CircleMenu;
import com.hitomi.cmlibrary.OnMenuSelectedListener;
import com.hitomi.cmlibrary.OnMenuStatusChangeListener;

public class Developer extends AppCompatActivity {

    CircleMenu circleMenu;

    public static Intent getOpenCognitionthirstIntent(Context context) {
        try {
            context.getPackageManager().getPackageInfo("com.facebook.katana", 0);
            return new Intent(Intent.ACTION_VIEW, Uri.parse("fb://page/1733124950332032"));
        } catch (Exception e) {
            return new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/cognitionthirst"));
        }
    }

    public static Intent getOpenPicspectacleIntent(Context context) {
        try {
            context.getPackageManager().getPackageInfo("com.facebook.katana", 0);
            return new Intent(Intent.ACTION_VIEW, Uri.parse("fb://page/1935916513312423"));
        } catch (Exception e) {
            return new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/picspectacle"));
        }
    }

    public static Intent getOpenGodsciIntent(Context context) {
        try {
            context.getPackageManager().getPackageInfo("com.facebook.katana", 0);
            return new Intent(Intent.ACTION_VIEW, Uri.parse("fb://page/1913538542222143"));
        } catch (Exception e) {
            return new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com/godsci"));
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_developer);

        final TypeWriter tw = (TypeWriter) findViewById(R.id.txt);
        tw.setText("");
        tw.setTypeface(Typeface.create("sans-monospace", Typeface.NORMAL));
        tw.setCharacterDelay(150);
        tw.animateText("TAP YELLOWISH ICON \n & \n STAY CONNECTED WITH US");


        circleMenu = (CircleMenu) findViewById(R.id.circle_menu);

        circleMenu.setMainMenu(Color.parseColor("#FFFC46"), R.mipmap.fbpages, R.mipmap.fbpages);
        circleMenu.addSubMenu(Color.parseColor("#FFCCD9"), R.mipmap.cognitionthirst)
                .addSubMenu(Color.parseColor("#B0FF68"), R.mipmap.picspectacle)
                .addSubMenu(Color.parseColor("#24FFF0"), R.mipmap.godsci);



        circleMenu.setOnMenuSelectedListener(new OnMenuSelectedListener() {

                                                 @Override
                                                 public void onMenuSelected(int index) {
                                                     switch (index) {
                                                         case 0:
                                                             Intent cognitionthirstIntent = getOpenCognitionthirstIntent(Developer.this);
                                                             startActivity(cognitionthirstIntent);
                                                             break;
                                                         case 1:
                                                             Intent picspectacleIntent = getOpenPicspectacleIntent(Developer.this);
                                                             startActivity(picspectacleIntent);
                                                             break;

                                                         case 2:
                                                             Intent godsciIntent = getOpenGodsciIntent(Developer.this);
                                                             startActivity(godsciIntent);
                                                             break;

                                                     }
                                                 }
                                             }



        );

        // Handle back press with OnBackPressedDispatcher
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (circleMenu.isOpened())
                    circleMenu.closeMenu();
                else
                    finish();
            }
        });

        circleMenu.setOnMenuStatusChangeListener(new OnMenuStatusChangeListener() {

                                                     @Override
                                                     public void onMenuOpened() {

                                                     }

                                                     @Override
                                                     public void onMenuClosed() {

                                                     }
                                                 }
        );

    }
}
