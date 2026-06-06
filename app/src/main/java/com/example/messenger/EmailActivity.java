package com.example.messenger;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class EmailActivity extends AppCompatActivity {

    final String senderEmail    = "eloniakess@gmail.com";
    final String senderPassword = "yldg szqd iavu dpdk";
    private EditText etRecipient, etSubject, etBody;
    private TextView tvLoopCount;
    private int loopCount = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_email);

        etRecipient = findViewById(R.id.etRecipient);
        etSubject   = findViewById(R.id.etSubject);
        etBody      = findViewById(R.id.etBody);
        tvLoopCount = findViewById(R.id.tvLoopCount);

        Button btnSend      = findViewById(R.id.btnSendEmail);
        Button btnBack      = findViewById(R.id.btnBack);
        Button btnLoopMinus = findViewById(R.id.btnLoopMinus);
        Button btnLoopPlus  = findViewById(R.id.btnLoopPlus);

        btnBack.setOnClickListener(v -> finish());

        btnLoopMinus.setOnClickListener(v -> {
            if (loopCount > 1) {
                loopCount--;
                tvLoopCount.setText(String.valueOf(loopCount));
            }
        });

        btnLoopPlus.setOnClickListener(v -> {
            if (loopCount < 99) {
                loopCount++;
                tvLoopCount.setText(String.valueOf(loopCount));
            }
        });

        btnSend.setOnClickListener(v -> validateAndConfirm());
    }

    private void validateAndConfirm() {
        String to      = etRecipient.getText().toString().trim();
        String subject = etSubject.getText().toString().trim();
        String body    = etBody.getText().toString().trim();

        if (TextUtils.isEmpty(to)) {
            etRecipient.setError("Recipient email is required");
            etRecipient.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(to).matches()) {
            etRecipient.setError("Enter a valid email (e.g. name@domain.com)");
            etRecipient.requestFocus();
            return;
        }
        String domain = to.substring(to.indexOf('@') + 1);
        if (!domain.contains(".") || domain.endsWith(".") || domain.startsWith(".")) {
            etRecipient.setError("Email domain appears invalid (e.g. name@gmail.com)");
            etRecipient.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(subject)) {
            etSubject.setError("Subject is required");
            etSubject.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(body)) {
            etBody.setError("Message body is required");
            etBody.requestFocus();
            return;
        }

        String loopMsg = loopCount == 1
                ? "Send 1 email to:\n\n" + to
                : "Send " + loopCount + " emails to:\n\n" + to + "\n\n(1 second apart)";

        new AlertDialog.Builder(this)
                .setTitle("Confirm Email")
                .setMessage(loopMsg + "\n\nSubject: " + subject)
                .setPositiveButton("Send", (dialog, which) -> sendEmailLoop(to, subject, body))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void sendEmailLoop(String to, String subject, String body) {
        final int totalLoops = loopCount;
        new Thread(() -> {
            java.util.Properties props = new java.util.Properties();
            props.put("mail.smtp.auth",            "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host",            "smtp.gmail.com");
            props.put("mail.smtp.port",            "587");
            props.put("mail.smtp.ssl.protocols",   "TLSv1.2");

            try {
                javax.mail.Session session = javax.mail.Session.getInstance(props,
                        new javax.mail.Authenticator() {
                            @Override
                            protected javax.mail.PasswordAuthentication getPasswordAuthentication() {
                                return new javax.mail.PasswordAuthentication(senderEmail, senderPassword);
                            }
                        });

                for (int i = 1; i <= totalLoops; i++) {
                    javax.mail.Message message = new javax.mail.internet.MimeMessage(session);
                    message.setFrom(new javax.mail.internet.InternetAddress(senderEmail));
                    message.setRecipients(javax.mail.Message.RecipientType.TO,
                            javax.mail.internet.InternetAddress.parse(to));
                    message.setSubject(subject);
                    message.setText(body);
                    javax.mail.Transport.send(message);

                    final int sent = i;
                    runOnUiThread(() ->
                            Toast.makeText(this,
                                    "Sent " + sent + " / " + totalLoops,
                                    Toast.LENGTH_SHORT).show()
                    );

                    if (i < totalLoops) {
                        Thread.sleep(1000);
                    }
                }

                runOnUiThread(() ->
                        Toast.makeText(this,
                                totalLoops == 1
                                        ? "Email sent successfully!"
                                        : "All " + totalLoops + " emails sent!",
                                Toast.LENGTH_LONG).show()
                );

            } catch (InterruptedException e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Sending interrupted.", Toast.LENGTH_SHORT).show()
                );
            } catch (javax.mail.AuthenticationFailedException e) {
                runOnUiThread(() ->
                        new AlertDialog.Builder(this)
                                .setTitle("Authentication Failed")
                                .setMessage("Invalid email or App Password.\n\nMake sure you're using a Gmail App Password, not your regular password.")
                                .setPositiveButton("OK", null)
                                .show()
                );
            } catch (javax.mail.MessagingException e) {
                runOnUiThread(() ->
                        new AlertDialog.Builder(this)
                                .setTitle("Failed to Send Email")
                                .setMessage("Error: " + e.getMessage())
                                .setPositiveButton("OK", null)
                                .show()
                );
            }
        }).start();
    }
}