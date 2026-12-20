package com.app.tentealgonovo;

import android.content.Context;
import android.util.Log;

public class DatabaseManager {
    private static TarefasDatabase tarefasDatabase;

    public static TarefasDatabase getDatabase(Context context) {
        if (tarefasDatabase == null) {
            Log.d("TarefasDatabase", "CRIANDO UMA NOVA INSTÂNCIA DE DB");
            tarefasDatabase = new TarefasDatabase(context.getApplicationContext());
        }
        return tarefasDatabase;
    }
}