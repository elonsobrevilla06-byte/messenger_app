package com.example.messenger;



import android.Manifest;

import android.content.pm.PackageManager;

import android.os.Bundle;

import android.os.Handler;

import android.os.Looper;

import android.telephony.SmsManager;

import android.text.TextUtils;

import android.util.Patterns;

import android.widget.Button;

import android.widget.EditText;

import android.widget.TextView;

import android.widget.Toast;

import androidx.annotation.NonNull;

import androidx.appcompat.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import androidx.core.app.ActivityCompat;

import androidx.core.content.ContextCompat;



public class SmsActivity extends AppCompatActivity {



    private static final int SMS_PERMISSION_CODE = 101;

    private EditText etPhone, etMessage;

    // ── Loop count fields ──
    private TextView tvLoopCount;

    private int loopCount = 1;

    private static final int LOOP_MIN = 1;

    private static final int LOOP_MAX = 999;
    // ── End loop count fields ──



    @Override

    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_sms);



        etPhone   = findViewById(R.id.etPhone);

        etMessage = findViewById(R.id.etMessage);

        Button btnSend = findViewById(R.id.btnSendSms);

        Button btnBack = findViewById(R.id.btnBack);



        // ── Loop count views ──
        tvLoopCount = findViewById(R.id.tvLoopCount);

        Button btnLoopMinus = findViewById(R.id.btnLoopMinus);

        Button btnLoopPlus  = findViewById(R.id.btnLoopPlus);



        btnLoopMinus.setOnClickListener(v -> {

            if (loopCount > LOOP_MIN) {

                loopCount--;

                tvLoopCount.setText(String.valueOf(loopCount));

            }

        });



        btnLoopPlus.setOnClickListener(v -> {

            if (loopCount < LOOP_MAX) {

                loopCount++;

                tvLoopCount.setText(String.valueOf(loopCount));

            }

        });
        // ── End loop count views ──



        btnBack.setOnClickListener(v -> finish());

        btnSend.setOnClickListener(v -> validateAndConfirm());

    }



    private void validateAndConfirm() {

        String phone   = etPhone.getText().toString().trim();

        String message = etMessage.getText().toString().trim();

        if (TextUtils.isEmpty(phone)) {

            etPhone.setError("Phone number is required");

            etPhone.requestFocus();

            return;

        }

        String digitsOnly = phone.replaceAll("[\\s\\-().+]", "");

        if (!digitsOnly.matches("\\d+")) {

            etPhone.setError("Phone number must contain digits only");

            etPhone.requestFocus();

            return;

        }
        // Length check: valid phone numbers are 7–15 digits (international standard)

        if (digitsOnly.length() < 7) {

            etPhone.setError("Phone number is too short (min 7 digits)");

            etPhone.requestFocus();

            return;

        }

        if (digitsOnly.length() > 15) {

            etPhone.setError("Phone number is too long (max 15 digits)");

            etPhone.requestFocus();

            return;

        }



        // Android pattern check

        if (!Patterns.PHONE.matcher(phone).matches()) {

            etPhone.setError("Enter a valid phone number");

            etPhone.requestFocus();

            return;

        }



        // --- Philippine number check: must start with 09 or 639 ---

        if (!digitsOnly.startsWith("09") && !digitsOnly.startsWith("639")) {

            etPhone.setError("Phone number must start with 09 or 639");

            etPhone.requestFocus();

            return;

        }



        // Philippine numbers: 09xxxxxxxxx = 11 digits, 639xxxxxxxxx = 12 digits

        if (digitsOnly.startsWith("09") && digitsOnly.length() != 11) {

            etPhone.setError("Philippine number starting with 09 must be 11 digits");

            etPhone.requestFocus();

            return;

        }

        if (digitsOnly.startsWith("639") && digitsOnly.length() != 12) {

            etPhone.setError("Philippine number starting with 639 must be 12 digits");

            etPhone.requestFocus();

            return;

        }

        // --- End Philippine number check ---



        if (TextUtils.isEmpty(message)) {

            etMessage.setError("Message is required");

            etMessage.requestFocus();

            return;

        }



        if (message.length() > 160) {

            // Warn but allow — SMS will be split

            new AlertDialog.Builder(this)

                    .setTitle("Long Message")

                    .setMessage("Your message is " + message.length() + " characters. It will be sent as "

                            + (int) Math.ceil(message.length() / 160.0) + " SMS parts. Continue?")

                    .setPositiveButton("Send Anyway", (d, w) -> confirmSend(phone, message))

                    .setNegativeButton("Edit", null)

                    .show();

            return;

        }



        confirmSend(phone, message);

    }



    private void confirmSend(String phone, String message) {

        // ── Updated confirm dialog to mention loop count ──
        String loopInfo = loopCount > 1

                ? "\n\nThis message will be sent " + loopCount + " times (1 s apart)."

                : "";

        new AlertDialog.Builder(this)

                .setTitle("Confirm SMS")

                .setMessage("Send SMS to:\n\n" + phone + "\n\nMessage:\n" + message + loopInfo)

                .setPositiveButton("Send", (dialog, which) -> checkPermissionAndSend(phone, message))

                .setNegativeButton("Cancel", null)

                .show();

        // ── End updated confirm dialog ──
    }



    private void checkPermissionAndSend(String phone, String message) {

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)

                != PackageManager.PERMISSION_GRANTED) {

            // Store values temporarily for use after permission granted

            etPhone.setTag(phone);

            etMessage.setTag(message);

            ActivityCompat.requestPermissions(this,

                    new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_CODE);

        } else {

            sendSms(phone, message);

        }

    }



    private void sendSms(String phone, String message) {
        final int totalSends = loopCount;

        final Handler handler = new Handler(Looper.getMainLooper());
        for (int i = 0; i < totalSends; i++) {

            final int index = i;

            handler.postDelayed(() -> {

                try {

                    SmsManager smsManager = SmsManager.getDefault();
                    java.util.ArrayList<String> parts = smsManager.divideMessage(message);
                    smsManager.sendMultipartTextMessage(phone, null, parts, null, null);

                    if (index == totalSends - 1) {

                        String doneMsg = totalSends > 1

                                ? "✓ SMS sent " + totalSends + "× to " + phone

                                : "✓ SMS sent to " + phone;
                        Toast.makeText(SmsActivity.this, doneMsg, Toast.LENGTH_SHORT).show();
                        etPhone.setText("");
                        etMessage.setText("");
                        loopCount = 1;
                        tvLoopCount.setText("1");

                    }

                } catch (Exception e) {
                    new AlertDialog.Builder(SmsActivity.this)
                            .setTitle("SMS Failed")
                            .setMessage("Could not send SMS (attempt " + (index + 1) + " of " + totalSends
                                    + "). Make sure your device has an active SIM card.\n\nError: " + e.getMessage())
                            .setPositiveButton("OK", null)
                            .show();

                }

            }, (long) i * 1000); // 1-second interval between each send

        }

    }



    @Override

    public void onRequestPermissionsResult(int requestCode,

                                           @NonNull String[] permissions,

                                           @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == SMS_PERMISSION_CODE) {

            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                String phone   = (String) etPhone.getTag();

                String message = (String) etMessage.getTag();

                if (phone != null && message != null) {

                    sendSms(phone, message);

                }

            } else {

                new AlertDialog.Builder(this)

                        .setTitle("Permission Required")

                        .setMessage("SMS permission is required to send text messages. Please enable it in your device Settings > Apps > Messenger > Permissions.")

                        .setPositiveButton("OK", null)

                        .show();

            }

        }

    }

}