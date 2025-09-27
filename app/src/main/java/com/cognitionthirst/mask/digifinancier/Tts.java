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

        if (sdk < android.os.Build.VERSION_CODES.HONEYCOMB) {
            android.text.ClipboardManager clipboard = (android.text.ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            CharSequence clipText = clipboard.getText();
            pasteText = clipText != null ? clipText.toString() : "";
            text.setText(pasteText);

        } else {

            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard.hasPrimaryClip() == true) {
                ClipData.Item item = clipboard.getPrimaryClip().getItemAt(0);
                CharSequence itemText = item.getText();
                pasteText = itemText != null ? itemText.toString() : "";
                text.setText(pasteText);

            } else {

                Toast.makeText(getApplicationContext(), "Type/Copy the Text & Enjoy Hearing", Toast.LENGTH_SHORT).show();

            }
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
                    tts.speak(toSpeak, TextToSpeech.QUEUE_FLUSH, null);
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