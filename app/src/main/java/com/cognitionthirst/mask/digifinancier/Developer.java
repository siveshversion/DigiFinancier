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

    FloatingActionMenu materialDesignFAM;
    FloatingActionButton floatingActionButton1, floatingActionButton2, floatingActionButton3, floatingActionButton4,floatingActionButton6;
    CircleMenu circleMenu;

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





        materialDesignFAM = (FloatingActionMenu) findViewById(R.id.social_floating_menu);
        floatingActionButton1 = (FloatingActionButton) findViewById(R.id.floating_facebook);
        floatingActionButton2 = (FloatingActionButton) findViewById(R.id.floating_blogger);
        floatingActionButton3 = (FloatingActionButton) findViewById(R.id.floating_wordpress);
        floatingActionButton4 = (FloatingActionButton) findViewById(R.id.floating_google_plus);
        floatingActionButton6 = (FloatingActionButton) findViewById(R.id.floating_youtube);

        floatingActionButton1.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                //TODO something when floating action menu first item clicked
                Intent facebookIntent = getOpenFacebookIntent(Developer.this);
                startActivity(facebookIntent);

            }
        });



        floatingActionButton2.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                //TODO something when floating action menu first item clicked
                Intent bloggerIntent = getOpenBloggerIntent(Developer.this);
                startActivity(bloggerIntent);

            }
        });

        floatingActionButton3.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                //TODO something when floating action menu first item clicked
                Intent wordpressIntent = getOpenWordpressIntent(Developer.this);
                startActivity(wordpressIntent);

            }
        });



        floatingActionButton4.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                //TODO something when floating action menu first item clicked
                Intent googleplusIntent = getOpenGPlusIntent(Developer.this);
                startActivity(googleplusIntent);
            }
        });

        floatingActionButton6.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                //TODO something when floating action menu third item clicked
                Intent youtubeIntent = getOpenYouTubeIntent(Developer.this);
                startActivity(youtubeIntent);
            }
        });
    }




    public static Intent getOpenCognitionthirstIntent(Context context) {

        try {
            context.getPackageManager()
                    .getPackageInfo("com.facebook.katana", 0); //Checks if FB is even installed.
            return new Intent(Intent.ACTION_VIEW,
                    Uri.parse("fb://page/1648940191987104")); //Trys to make intent with FB's URI
        } catch (Exception e) {
            return new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.facebook.com/cognitionthirst")); //catches and opens a url to the desired page
        }
    }


    public static Intent getOpenPicspectacleIntent(Context context) {

        try {
            context.getPackageManager()
                    .getPackageInfo("com.facebook.katana", 0); //Checks if FB is even installed.
            return new Intent(Intent.ACTION_VIEW,
                    Uri.parse("fb://page/1692693627679508")); //Trys to make intent with FB's URI
        } catch (Exception e) {
            return new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.facebook.com/picspectacle")); //catches and opens a url to the desired page
        }
    }

    public static Intent getOpenGodsciIntent(Context context) {

        try {
            context.getPackageManager()
                    .getPackageInfo("com.facebook.katana", 0); //Checks if FB is even installed.
            return new Intent(Intent.ACTION_VIEW,
                    Uri.parse("fb://page/459908840806904")); //Trys to make intent with FB's URI
        } catch (Exception e) {
            return new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.facebook.com/godsci")); //catches and opens a url to the desired page
        }
    }









    public static Intent getOpenFacebookIntent(Context context) {

        try {
            context.getPackageManager()
                    .getPackageInfo("com.facebook.katana", 0); //Checks if FB is even installed.
            return new Intent(Intent.ACTION_VIEW,
                    Uri.parse("fb://people/100003727527911")); //Trys to make intent with FB's URI
        } catch (Exception e) {
            return new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.facebook.com/siveshversion")); //catches and opens a url to the desired page
        }
    }


    public static Intent getOpenBloggerIntent(Context context) {

        try {
            context.getPackageManager()
                    .getPackageInfo("com.blogger.in", 0); //Checks if FB is even installed.
            return new Intent(Intent.ACTION_VIEW,
                    Uri.parse("http://cyberefest.blogspot.com")); //Trys to make intent with FB's URI
        } catch (Exception e) {
            return new Intent(Intent.ACTION_VIEW,
                    Uri.parse("http://cyberefest.blogspot.com/")); //catches and opens a url to the desired page
        }
    }



    public static Intent getOpenWordpressIntent(Context context) {

        try {
            context.getPackageManager()
                    .getPackageInfo("com.wordpress.in", 0); //Checks if FB is even installed.
            return new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://cognitionthirst.wordpress.com/")); //Trys to make intent with FB's URI
        } catch (Exception e) {
            return new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://cognitionthirst.wordpress.com/")); //catches and opens a url to the desired page
        }
    }





    public static Intent getOpenGPlusIntent(Context context) {

        try {
            context.getPackageManager()
                    .getPackageInfo("com.google.android.apps.plus", 0); //Checks if G+ is even installed.
            return new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://plus.google.com/u/0/+SiveshVersionDJ")); //Trys to make intent with G+'s URI
        } catch (Exception e) {
            return new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://plus.google.com/u/0/+SiveshVersionDJ")); //catches and opens a url to the desired page
        }
    }


    public static Intent getOpenYouTubeIntent(Context context) {

        try {
            context.getPackageManager()
                    .getPackageInfo("com.google.android.youtube", 0); //Checks if YT is even installed.
            return new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.youtube.com/channel/UCj7lvExb5WfWpR0WhoE3N_g")); //Trys to make intent with YT's URI
        } catch (Exception e) {
            return new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.youtube.com/channel/UCj7lvExb5WfWpR0WhoE3N_g")); //catches and opens a url to the desired page
        }
    }




}
