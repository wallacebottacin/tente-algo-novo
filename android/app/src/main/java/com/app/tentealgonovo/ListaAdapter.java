package com.app.tentealgonovo;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ListaAdapter extends RecyclerView.Adapter<ListaAdapter.ViewHolder> {
    private List<Tarefas> tarefasList;
    public ListaAdapter(List<Tarefas> tarefasList) {
        this.tarefasList = tarefasList;
    }
    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView textView1;
        public ViewHolder(View itemView) {
            super(itemView);
            textView1 = itemView.findViewById(R.id.textView1);
        }
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Context context = parent.getContext();
        LayoutInflater inflater = LayoutInflater.from(context);
        View itemView = inflater.inflate(
                R.layout.recycler_view_item,
                parent,
                false
        );
        return new ViewHolder(itemView);
    }


    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Tarefas tarefa = tarefasList.get(position);
        holder.textView1.setText(tarefa.tarefa);
    }

    @Override
    public int getItemCount() {
        return tarefasList.size();
    }

}