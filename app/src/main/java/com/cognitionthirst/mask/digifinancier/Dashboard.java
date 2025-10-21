package com.cognitionthirst.mask.digifinancier;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import com.txusballesteros.bubbles.BubbleLayout;
import com.txusballesteros.bubbles.BubblesManager;
import java.util.Arrays;

public class Dashboard extends AppCompatActivity {
    private BubblesManager bubblesManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        ListView listView = findViewById(R.id.mainListView);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.simplerow, 
            Arrays.asList("", "Text To Speech", "Start Floating TTS"));
        listView.setAdapter(adapter);
        
        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (position == 1) startActivity(new Intent(this, Tts.class));
            else if (position == 2) addNewBubble();
        });
    }

    private void addNewBubble() {
        if (bubblesManager == null) {
            bubblesManager = new BubblesManager.Builder(this)
                .setTrashLayout(R.layout.bubble_trash_layout)
                .setInitializationCallback(this::addNewBubble)
                .build();
            bubblesManager.initialize();
        }
        
        BubbleLayout bubble = (BubbleLayout) LayoutInflater.from(this).inflate(R.layout.bubble_layout, null, false);
        bubble.setOnBubbleClickListener(b -> startActivity(new Intent(this, Tts.class)));
        bubble.setShouldStickToWall(true);
        bubblesManager.addBubble(bubble, 60, 20);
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
