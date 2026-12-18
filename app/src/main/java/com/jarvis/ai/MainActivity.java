package com.jarvis.ai;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.*;
import java.util.Locale;
import java.util.ArrayList;

public class MainActivity extends Activity {

    TextToSpeech tts;
    EditText input;
    TextView answer;
    LinearLayout layout;

    int purple = Color.rgb(150, 70, 255);
    int white = Color.WHITE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(25, 35, 25, 25);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);

        GradientDrawable bg = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{
                Color.rgb(10, 5, 25),
                Color.rgb(35, 10, 65),
                Color.BLACK
            }
        );
        layout.setBackground(bg);

        TextView title = new TextView(this);
        title.setText("J.A.R.V.I.S");
        title.setTextSize(34);
        title.setTextColor(purple);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("YOUR PERSONAL AI ASSISTANT");
        subtitle.setTextSize(12);
        subtitle.setTextColor(white);
        subtitle.setGravity(Gravity.CENTER);
        layout.addView(subtitle);

        TextView orb = new TextView(this);
        orb.setText("◉");
        orb.setTextSize(95);
        orb.setTextColor(purple);
        orb.setGravity(Gravity.CENTER);
        orb.setPadding(0, 35, 0, 35);
        layout.addView(orb);

        input = new EditText(this);
        input.setHint("Ask JARVIS anything...");
        input.setTextColor(white);
        input.setHintTextColor(Color.LTGRAY);
        input.setSingleLine(true);
        layout.addView(input);

        Button ask = makeButton("ASK JARVIS");
        layout.addView(ask);

        Button mic = makeButton("🎙 SPEAK");
        layout.addView(mic);

        Button speak = makeButton("🔊 SPEAK ANSWER");
        layout.addView(speak);

        answer = new TextView(this);
        answer.setText("Namaskar! Mi JARVIS aahe.");
        answer.setTextSize(18);
        answer.setTextColor(white);
        answer.setGravity(Gravity.CENTER);
        answer.setPadding(10, 35, 10, 20);
        layout.addView(answer);

        setContentView(layout);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("mr", "IN"));
            }
        });

        ask.setOnClickListener(v -> {
            String q = input.getText().toString().trim();
            if (!q.isEmpty()) {
                answer.setText("Tu vicharle: " + q);
            }
        });

        mic.setOnClickListener(v -> startListening());

        speak.setOnClickListener(v -> {
            if (tts != null) {
                tts.speak(
                    answer.getText().toString(),
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "jarvis"
                );
            }
        });
    }

    private Button makeButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(white);
        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(purple)
        );

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                -1, -2
            );
        params.setMargins(0, 15, 0, 5);
        button.setLayoutParams(params);

        return button;
    }

    private void startListening() {
        Intent intent = new Intent(
            RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE,
            "mr-IN"
        );

        try {
            startActivityForResult(intent, 100);
        } catch (Exception e) {
            answer.setText("Voice recognition available nahi.");
        }
    }

    @Override
    protected void onActivityResult(
        int requestCode,
        int resultCode,
        Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 &&
            resultCode == RESULT_OK &&
            data != null) {

            ArrayList<String> results =
                data.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS
                );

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
