package com.app.tentealgonovo;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.content.Intent;
import android.os.Handler;


public class ConfirmationActivity extends AppCompatActivity {

    // Duração da splash screen em milisegundos
    private static final long SPLASH_SCREEN_DURATION = 2000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirmation);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                finish(); // a tela de inclusão já foi fechada, então volta ao menu
            }
        }, SPLASH_SCREEN_DURATION);
    }

}