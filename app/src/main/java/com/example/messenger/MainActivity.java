package com.example.messenger;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnEmail = findViewById(R.id.btnEmail);
        Button btnSms = findViewById(R.id.btnSms);

        btnEmail.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, EmailActivity.class))
        );

        btnSms.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SmsActivity.class))
        );
    }
}