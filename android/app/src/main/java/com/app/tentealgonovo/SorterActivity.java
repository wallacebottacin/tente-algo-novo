package com.app.tentealgonovo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Random;

public class SorterActivity extends AppCompatActivity {

    private Button btnMostrarTarefa;
    private TextView txtTarefa;
    private TarefasDatabase tarefasDatabase;
    private Button btnVoltar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sorter);

        // Referências do botão e do TextView
        btnMostrarTarefa = findViewById(R.id.btnSortear);
        txtTarefa = findViewById(R.id.txtTarefa);

        // Obtain the database instance using DatabaseManager
        tarefasDatabase = DatabaseManager.getDatabase(this);

        // Configurar o clique do botão
        btnMostrarTarefa.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarTarefaAleatoria();
            }
        });

        btnVoltar = findViewById(R.id.btnVoltar);
        btnVoltar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // volta para a tela anterior sem empilhar telas
            }
        });

    }

    private void mostrarTarefaAleatoria() {
        // Obter todas as tarefas do banco de dados
        ArrayList<Tarefas> tarefas = tarefasDatabase.getTarefasFromDB();

        if (!tarefas.isEmpty()) {
            // Gerar um índice aleatório para selecionar uma tarefa
            Random random = new Random();
            int randomIndex = random.nextInt(tarefas.size());

            // Obter a tarefa aleatória
            Tarefas tarefaAleatoria = tarefas.get(randomIndex);

            // Exibir a tarefa no TextView
            txtTarefa.setText(tarefaAleatoria.tarefa);
        } else {
            // Caso não haja tarefas no banco de dados
            txtTarefa.setText("Não há tarefas disponíveis");
        }
    }

}