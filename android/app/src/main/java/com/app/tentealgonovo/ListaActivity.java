package com.app.tentealgonovo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ListaActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private ListaAdapter listaAdapter;
    private List<Tarefas> tarefaList;
    private TarefasDatabase tarefasDatabase;
    private Button btnVoltar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(ListaActivity.this));

        tarefaList = getTarefasFromDatabase();

        listaAdapter = new ListaAdapter(tarefaList);
        recyclerView.setAdapter(listaAdapter);

        btnVoltar = findViewById(R.id.btnVoltar);
        btnVoltar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // volta para a tela anterior sem empilhar telas
            }
        });


    }

    private List<Tarefas> getTarefasFromDatabase() {
        tarefasDatabase = DatabaseManager.getDatabase(this);
        return tarefasDatabase.getTarefasFromDB();
    }
}
