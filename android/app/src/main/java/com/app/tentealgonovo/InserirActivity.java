package com.app.tentealgonovo;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class InserirActivity extends AppCompatActivity {

    private EditText editTextTarefa;
    private Button buttonSalvar;
    private TarefasDatabase tarefasDatabase;
    private Button btnVoltar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inserir);

        editTextTarefa = findViewById(R.id.editTextTarefa);
        buttonSalvar = findViewById(R.id.buttonSalvar);
        tarefasDatabase = DatabaseManager.getDatabase(this);

        buttonSalvar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                salvarTarefa();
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

    private void salvarTarefa() {
        String tarefa = editTextTarefa.getText().toString().trim();

        if (tarefa.isEmpty()) {
            Toast.makeText(this, "Por favor, insira uma tarefa", Toast.LENGTH_SHORT).show();
            return;
        }

        Tarefas novaTarefa = new Tarefas(tarefa);
        long id = tarefasDatabase.createTarefasInDB(novaTarefa);

        if (id != -1) {
            // Task saved successfully, start the ConfirmationActivity
            Intent intent = new Intent(InserirActivity.this, ConfirmationActivity.class);
            startActivity(intent);
            editTextTarefa.setText("");
            finish();
            Log.d("TarefasDatabase", "Inserindo nova tarefa");
        } else {
            Toast.makeText(this, "Erro ao salvar a tarefa", Toast.LENGTH_SHORT).show();
        }
    }
}