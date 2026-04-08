package com.example.provaac1;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BancoHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME ="meubanco.db";
    private static final int DATABASE_VERSION = 2;

    private static final String TABLE_NAME ="Tarefas";
    private static final String COLUMN_ID ="id";
    private static final String COLUMN_TITULO ="titulo";
    private static final String COLUMN_DISCIPLINA ="disciplina";
    private static final String COLUMN_ENTREGA ="data_entrega";
    private static final String COLUMN_PRIORIDADE ="prioridade";
    private static final String COLUMN_DESCRICAO ="descricao";
    private static final String COLUMN_CONCLUIDA ="concluida";

    public BancoHelper(Context context){
        super (context,DATABASE_NAME,null,DATABASE_VERSION);
    }

    @Override
    public void onCreate (SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_TITULO + " TEXT,"
                + COLUMN_DISCIPLINA +" TEXT,"
                + COLUMN_ENTREGA + " TEXT,"
                + COLUMN_PRIORIDADE + " TEXT,"
                + COLUMN_DESCRICAO + " TEXT,"
                + COLUMN_CONCLUIDA + " TEXT)";
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade (SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public long inserirTarefa (String titulo, String disciplina, String data_entrega, String prioridade, String descricao, String concluida){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITULO,titulo);
        values.put(COLUMN_DISCIPLINA,disciplina);
        values.put(COLUMN_ENTREGA,data_entrega);
        values.put(COLUMN_PRIORIDADE,prioridade);
        values.put(COLUMN_DESCRICAO,descricao);
        values.put(COLUMN_CONCLUIDA,concluida);
        return db.insert(TABLE_NAME,null,values);
    }

    public Cursor listarTarefas (){
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME,null);
    }

    public int atualizarTarefa (int id, String titulo, String disciplina, String data_entrega, String prioridade, String descricao, String concluida){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITULO,titulo);
        values.put(COLUMN_DISCIPLINA,disciplina);
        values.put(COLUMN_ENTREGA,data_entrega);
        values.put(COLUMN_PRIORIDADE,prioridade);
        values.put(COLUMN_DESCRICAO,descricao);
        values.put(COLUMN_CONCLUIDA,concluida);
        return db.update(TABLE_NAME,values,COLUMN_ID + "=?",new String[]{String.valueOf(id)});
    }

    public int excluirTarefa (int id){
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_NAME, COLUMN_ID + "=?", new  String[]{String.valueOf(id)});
    }

}
