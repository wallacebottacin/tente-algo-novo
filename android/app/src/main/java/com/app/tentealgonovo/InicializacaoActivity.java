package com.app.tentealgonovo;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

public class InicializacaoActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 2000; // Tempo de duração da tela de inicialização em milissegundos

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inicializacao);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // Após o tempo de duração da tela de inicialização, inicie a MainActivity
                Intent intent = new Intent(InicializacaoActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        }, SPLASH_DURATION);
    }
}
