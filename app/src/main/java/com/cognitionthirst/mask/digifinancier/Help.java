package com.cognitionthirst.mask.digifinancier;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;


import java.util.ArrayList;
import java.util.Arrays;

public class Help extends AppCompatActivity {

    private ListView mainListView;
    private ArrayAdapter<String> listAdapter;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);


        mainListView = (ListView) findViewById(R.id.mainListView);



        // Creates a List of digiassistant services.
        String[] planets = new String[]{"", "How to use this app","Watch Video Demo"};
        ArrayList<String> planetList = new ArrayList<String>();
        planetList.addAll(Arrays.asList(planets));

        // Create ArrayAdapter using this list.
        listAdapter = new ArrayAdapter<String>(this, R.layout.simplerow, planetList);

        // Add more values. If you passed a String[] instead of a List<String>
        // into the ArrayAdapter constructor, you must not add more items.
        // Otherwise an exception will occur.


        // Set the ArrayAdapter as the ListView's adapter.
        mainListView.setAdapter(listAdapter);


        mainListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {

            public void onItemClick(AdapterView<?> parent, View view,
                                    int position, long id) {
                switch (position) {
                    case 1:
                        Intent newActivity0 = new Intent(Help.this, Hwtu.class);
                        startActivity(newActivity0);
                        break;
                    case 2:
                        Intent youtubeIntent = getOpenYouTubeIntent(Help.this);
                        startActivity(youtubeIntent);
                        break;

                }
            }
        });

    }


    public static Intent getOpenYouTubeIntent(Context context) {

        try {
            context.getPackageManager()
                    .getPackageInfo("com.google.android.youtube", 0); //Checks if YT is even installed.
            return new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://youtu.be/cUnDORBsxLE")); //Trys to make intent with YT's URI
        } catch (Exception e) {
            return new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://youtu.be/cUnDORBsxLE")); //catches and opens a url to the desired page
        }
    }


}