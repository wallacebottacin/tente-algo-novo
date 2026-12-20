package com.app.tentealgonovo;

import android.util.Log;

public class Tarefas {
    public long id;
    public String tarefa;

    public Tarefas(long id, String tarefa) {
        this.id = id;
        this.tarefa = tarefa;
    }

    public Tarefas(String tarefa) {
        this.tarefa = tarefa;
    }

    public void print(){
        Log.v("SQLDatabase", "Tarefa[" + id + "]:" + tarefa);
    }
}
