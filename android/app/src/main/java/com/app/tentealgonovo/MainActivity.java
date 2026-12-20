package com.app.tentealgonovo;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;


public class MainActivity extends AppCompatActivity {

    private ImageButton btnSortear;
    private ImageButton btnLista;
    private ImageButton btnInserir;
    private TarefasDatabase tarefasDatabase;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Obter a instância do banco de dados usando DatabaseManager
        tarefasDatabase = DatabaseManager.getDatabase(this);

        //Ligação dos botões
        btnSortear = findViewById(R.id.btnSortear);
        btnLista = findViewById(R.id.btnLista);
        btnInserir = findViewById(R.id.btnInserir);

        btnSortear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, SorterActivity.class);
                startActivity(intent);
            }
        });

        btnLista.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ListaActivity.class);
                startActivity(intent);
            }
        });

        btnInserir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, InserirActivity.class);
                startActivity(intent);
            }
        });

    }

}