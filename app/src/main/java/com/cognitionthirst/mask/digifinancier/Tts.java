package com.cognitionthirst.mask.digifinancier;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class Tts extends AppCompatActivity {
    EditText text;
    Button btn, stop;
    TextToSpeech tts;
    int sdk = android.os.Build.VERSION.SDK_INT;
    String pasteText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tts);

        text = (EditText) findViewById(R.id.text);
        btn = (Button) findViewById(R.id.btn);
        stop = (Button) findViewById(R.id.stop);

        // Use modern ClipboardManager API (minSdk >= 23) to read clipboard text if available
        try {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null && clipboard.hasPrimaryClip()) {
                ClipData.Item item = clipboard.getPrimaryClip().getItemAt(0);
                CharSequence itemText = item != null ? item.getText() : null;
                pasteText = itemText != null ? itemText.toString() : "";
                text.setText(pasteText);
            } else {
                Toast.makeText(getApplicationContext(), "Type/Copy the Text & Enjoy Hearing", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            // If clipboard access fails, ignore and continue
            android.util.Log.w("Tts", "Clipboard read failed", e);
        }




        tts=new TextToSpeech(Tts.this,new TextToSpeech.OnInitListener() {
            @Override
            public void onInit(int status) {
                if(status!=TextToSpeech.ERROR) {
                    tts.setLanguage(Locale.US);
                }
            }
        });

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CharSequence textContent = text.getText();
                String toSpeak = textContent != null ? textContent.toString() : "";
                if (!toSpeak.isEmpty()) {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
                        // New non-deprecated overload
                        tts.speak(toSpeak, TextToSpeech.QUEUE_FLUSH, null, "tts_utterance");
                    } else {
                        tts.speak(toSpeak, TextToSpeech.QUEUE_FLUSH, null);
                    }
                }
            }
        });

        stop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
             if(tts!=null)
             {
                 tts.stop();
             }
            }
        });

    }
}