package com.app.tentealgonovo;

import android.content.ContentValues;
import android.content.Context;
import android.content.res.AssetManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class TarefasDatabase extends SQLiteOpenHelper {
    private static final String DB_NAME = "tarefas.sqlite";
    private static final int DB_VERSION = 1;
    private static final String DB_TABLE = "Tarefas";
    private static final String COL_ID = "id";
    private static final String COL_TAREFA = "tarefa";
    private boolean isDatabaseCreated;
    private Context context;

    public TarefasDatabase(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.context = context;
        isDatabaseCreated = false;
    }

    public void insertDataFromCSV(SQLiteDatabase database) {
        Log.d("TarefasDatabase", "Inserindo dados do CSV");
        AssetManager assetManager = context.getAssets();
        try {
            InputStream inputStream = assetManager.open("listaDeTarefas.csv");
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));

            String line;
            while ((line = reader.readLine()) != null) {
                // Cada linha é uma atividade inteira (o texto pode conter vírgulas)
                String tarefa = line.replace("\uFEFF", "").trim();
                if (tarefa.isEmpty()) continue;

                ContentValues values = new ContentValues();
                values.put(COL_TAREFA, tarefa);

                database.insert(DB_TABLE, null, values);
            }

            reader.close();
            inputStream.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        Log.d("TarefasDatabase", "MÉTODO ONCREATE DA DB DISPARADO");

        // Create the table
        String query = "CREATE TABLE " + DB_TABLE + " ( " +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TAREFA + " TEXT)";
        sqLiteDatabase.execSQL(query);

        // Insert data from CSV
        insertDataFromCSV(sqLiteDatabase);
    }



    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {

    }
    /*
    CRUD
     */

    /*
    CREATE
     */

    public long createTarefasInDB(Tarefas c){
        SQLiteDatabase database = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TAREFA,c.tarefa);
        long id = database.insert(DB_TABLE,null,values);
        database.close();
        return id;
    }

    /*
    RETURN
     */

    public ArrayList<Tarefas> getTarefasFromDB(){
        ArrayList<Tarefas> tarefas = new ArrayList<>();

        SQLiteDatabase database = getReadableDatabase();
        Cursor cursor = database.query(DB_TABLE,null,null,null,
                null,null,null);

        if(cursor.moveToFirst()){
            do{
                long id = cursor.getLong((cursor.getColumnIndexOrThrow(COL_ID)));
                String tarefa = cursor.getString(cursor.getColumnIndexOrThrow(COL_TAREFA));
                tarefas.add(new Tarefas(id, tarefa));
            }while (cursor.moveToNext());
        }
        cursor.close();

        return tarefas;
    }

    /*
    UPDATE
     */

    public int updateTarefaInDB(Tarefas c){
        SQLiteDatabase database = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TAREFA, c.tarefa);
        String id = String.valueOf(c.id);
        int count = database.update(DB_TABLE,values,COL_ID + "=?", new String[]{id});
        database.close();
        return count;
    }

    /*
    DELETE
     */

    public int removeTarefaFromDB(Tarefas c){
        SQLiteDatabase database = getWritableDatabase();
        String id = String.valueOf(c.id);
        int count = database.delete(DB_TABLE,COL_ID + "=?", new String[]{id});
        database.close();
        return count;
    }

}
