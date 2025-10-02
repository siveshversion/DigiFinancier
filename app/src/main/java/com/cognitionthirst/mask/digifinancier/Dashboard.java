package com.cognitionthirst.mask.digifinancier;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import com.txusballesteros.bubbles.BubbleLayout;
import com.txusballesteros.bubbles.BubblesManager;
import com.txusballesteros.bubbles.OnInitializedCallback;

import java.util.ArrayList;
import java.util.Arrays;


public class Dashboard extends AppCompatActivity {

    private BubblesManager bubblesManager;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);


        ListView mainListView = findViewById(R.id.mainListView);


        // Creates a List of digiassistant services.
        String[] planets = new String[] {"", "Text To Speech"};
        ArrayList<String> planetList = new ArrayList<>(Arrays.asList(planets));

        // Create ArrayAdapter using this list.
        ArrayAdapter<String> listAdapter = new ArrayAdapter<>(this, R.layout.simplerow, planetList);

        // Add more values. If you passed a String[] instead of a List<String>
        // into the ArrayAdapter constructor, you must not add more items.
        // Otherwise an exception will occur.
       listAdapter.add( "Start Floating TTS" );


        // Set the ArrayAdapter as the ListView's adapter.
        mainListView.setAdapter( listAdapter );


        mainListView.setOnItemClickListener((parent, view, position, id) -> {
            switch(position) {
                case 1:
                    Intent newActivity0 = new Intent(Dashboard.this, Tts.class);
                    startActivity(newActivity0);
                    break;
                case 2:
                    addNewBubble();
                    break;
            }
        });

    }












    private void addNewBubble() {
        if (bubblesManager == null) {
            initializeBubblesManager();
        }
        BubbleLayout bubbleView = (BubbleLayout) LayoutInflater.from(Dashboard.this).inflate(R.layout.bubble_layout, null, false);
        bubbleView.setOnBubbleRemoveListener(bubble -> { });
        bubbleView.setOnBubbleClickListener(bubble -> startActivity(new Intent(Dashboard.this, Tts.class)));

        bubbleView.setShouldStickToWall(true);
        bubblesManager.addBubble(bubbleView, 60, 20);

    }

    private void initializeBubblesManager() {
        bubblesManager = new BubblesManager.Builder(this)
                .setTrashLayout(R.layout.bubble_trash_layout)
                .setInitializationCallback(this::addNewBubble)
                .build();
        bubblesManager.initialize();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (bubblesManager != null) {
            bubblesManager.recycle();
            bubblesManager = null;
        }
    }
}
