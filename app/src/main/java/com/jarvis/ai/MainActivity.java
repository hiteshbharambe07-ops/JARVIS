
package com.jarvis.ai;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.widget.*;
import android.view.View;
import java.util.Locale;
import java.util.ArrayList;

public class MainActivity extends Activity {

    TextToSpeech tts;
    EditText input;
    TextView answer;
    Button askButton, micButton, speakButton;
    String language = "mr";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(25, 40, 25, 25);
        layout.setBackgroundColor(0xFF101020);

        TextView title = new TextView(this);
        title.setText("J.A.R.V.I.S");
        title.setTextSize(32);
        title.setTextColor(0xFF00E5FF);
        title.setGravity(17);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Your Personal AI Assistant");
        subtitle.setTextColor(0xFFFFFFFF);
        subtitle.setGravity(17);
        layout.addView(subtitle);

        input = new EditText(this);
        input.setHint("JARVIS la kahi vichar...");
        input.setTextColor(0xFFFFFFFF);
        input.setHintTextColor(0xFFAAAAAA);
        layout.addView(input);

        askButton = new Button(this);
        askButton.setText("ASK JARVIS");
        layout.addView(askButton);

        micButton = new Button(this);
        micButton.setText("🎙️ Speak");
        layout.addView(micButton);

        speakButton = new Button(this);
        speakButton.setText("🔊 Speak Answer");
        layout.addView(speakButton);

        answer = new TextView(this);
        answer.setText("Namaskar! Mi JARVIS aahe.");
        answer.setTextSize(18);
        answer.setTextColor(0xFFFFFFFF);
        answer.setPadding(10, 30, 10, 30);
        layout.addView(answer);

        setContentView(layout);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("mr", "IN"));
            }
        });

        askButton.setOnClickListener(v -> {
            String question = input.getText().toString().trim();
            if (!question.isEmpty()) {
                answer.setText("Tu vicharle: " + question);
            }
        });

        speakButton.setOnClickListener(v -> {
            String text = answer.getText().toString();
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis");
        });

        micButton.setOnClickListener(v -> startListening());
    }

    private void startListening() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "mr-IN");
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "JARVIS la bola");

        try {
            startActivityForResult(intent, 100);
        } catch (Exception e) {
            answer.setText("Voice recognition available nahi.");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            ArrayList<String> results =
                data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);

            if (results != null && !results.isEmpty()) {
                input.setText(results.get(0));
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
