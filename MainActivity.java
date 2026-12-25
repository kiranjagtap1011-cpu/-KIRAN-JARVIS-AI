package com.kiran.jarvis;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private TextView status;
    private TextToSpeech tts;
    private SpeechRecognizer recognizer;
    private static final int REQ_AUDIO = 41;
    private static final int REQ_SPEECH = 42;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(28, 40, 28, 40);
        layout.setBackgroundColor(0xFF07111F);

        TextView title = new TextView(this);
        title.setText("KIRAN JARVIS AI");
        title.setTextSize(27);
        title.setTextColor(0xFF55C8FF);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        status = new TextView(this);
        status.setText("नमस्ते! Speak / बोलो");
        status.setTextSize(18);
        status.setTextColor(0xFFFFFFFF);
        status.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.setMargins(0, 30, 0, 30);
        layout.addView(status, sp);

        Button speak = new Button(this);
        speak.setText("🎙 Speak to JARVIS");
        layout.addView(speak, new LinearLayout.LayoutParams(-1, -2));
        speak.setOnClickListener(v -> listen());

        Button help = new Button(this);
        help.setText("Commands / कमांड");
        layout.addView(help, new LinearLayout.LayoutParams(-1, -2));
        help.setOnClickListener(v -> say("Try: open settings, open browser, call 9876543210, message 9876543210."));
        setContentView(layout);

        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) tts.setLanguage(new Locale("hi", "IN"));
        });
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_AUDIO);
    }

    private void listen() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            say("Speech recognition is not available. Please enable Google voice typing.");
            return;
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_AUDIO);
            return;
        }
        recognizer = SpeechRecognizer.createSpeechRecognizer(this);
        recognizer.setRecognitionListener(new android.speech.RecognitionListener() {
            public void onReadyForSpeech(Bundle b) { status.setText("Listening... / सुन रहा हूँ"); }
            public void onBeginningOfSpeech() {}
            public void onRmsChanged(float r) {}
            public void onBufferReceived(byte[] b) {}
            public void onEndOfSpeech() {}
            public void onError(int e) { status.setText("Try again / फिर कोशिश करें"); recognizer.destroy(); }
            public void onResults(Bundle b) {
                ArrayList<String> list = b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (list != null && !list.isEmpty()) handle(list.get(0));
                recognizer.destroy();
            }
            public void onPartialResults(Bundle b) {}
            public void onEvent(int t, Bundle b) {}
        });
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN");
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN");
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak Hindi or English");
        recognizer.startListening(i);
    }

    private void handle(String raw) {
        String s = raw.toLowerCase(Locale.ROOT).trim();
        status.setText("You said: " + raw);
        if (s.contains("open settings") || s.contains("सेटिंग")) {
            startActivity(new Intent(android.provider.Settings.ACTION_SETTINGS));
            say("Opening settings");
        } else if (s.contains("open browser") || s.contains("ब्राउज़र")) {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"));
            startActivity(i);
            say("Opening browser");
        } else if (s.startsWith("call ") || s.startsWith("कॉल ")) {
            String number = s.replaceFirst("^(call|कॉल)\\s*", "").replaceAll("[^0-9+]", "");
            if (number.length() >= 5) {
                startActivity(new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null)));
                say("Dialer opened. Please confirm the call.");
            } else say("Please say the phone number again.");
        } else if (s.startsWith("message ") || s.startsWith("sms ")) {
            String number = s.replaceFirst("^(message|sms)\\s*", "").replaceAll("[^0-9+]", "");
            if (number.length() >= 5) {
                Intent i = new Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", number, null));
                startActivity(i);
                say("Message app opened. Type your message and send it.");
            } else say("Please say message followed by the phone number.");
        } else {
            say("I heard you. Try open settings, open browser, call followed by number, or message followed by number.");
        }
    }

    private void say(String text) {
        status.setText(text);
        if (tts != null) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis");
    }

    @Override protected void onDestroy() {
        if (recognizer != null) recognizer.destroy();
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}
