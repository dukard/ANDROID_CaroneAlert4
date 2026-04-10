package org.dukard.caronealert4;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class db_adapter3 {

    sqlite3 base;
    private Context context;

    public db_adapter3(Context context){
        this.context=context;
        base=new sqlite3(context);
    }

    public long insertar3(String id_talarmas,String idenc,String invord,String conclusion){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        ContentValues cv=new ContentValues();
        cv.put("id_talarmas",id_talarmas);
        cv.put("idenc",idenc);
        cv.put("invord",invord);
        cv.put("conclusion",conclusion);
        long id=db.insert(base.table_name, null, cv);
        return id;  ///id negativo es malo
    }

    public String max_id3(){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        String[] columnas={"id"};
        Cursor cur=db.query(base.table_name, columnas, null,null, null, null, null);

        StringBuffer buff=new StringBuffer();
        cur.moveToLast();
        buff.append(cur.getInt(0));

        return buff.toString();
    }

    public String select_data3(){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        String[] columnas={"id","id_talarmas","idenc","invord","conclusion"};
        Cursor cur=db.query(base.table_name, columnas, null,null, null, null, null);

        StringBuffer buff=new StringBuffer();
        while(cur.moveToNext()){
            buff.append(cur.getInt(0) + "+" + cur.getString(1) +  "+" + cur.getString(2) + "+" + cur.getString(3) +  "+" + cur.getString(4) + "|");
        }

        return buff.toString();
    }

    public String search_data3(int id){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        String[] columnas={"id","id_talarmas","idenc","invord","conclusion"};
        String[] argumentos={String.valueOf(id)};
        Cursor cur=db.query(base.table_name, columnas, "id=?",argumentos, null, null, null);

        if(cur.getCount()==0) return "Sin Datos";
        StringBuffer buff=new StringBuffer();

        while(cur.moveToNext()){
            buff.append(cur.getInt(0) + "+" + cur.getString(1) +  "+" + cur.getString(2) + "+" + cur.getString(3) +  "+" + cur.getString(4));
        }

        return buff.toString();
    }

    public String search_id_talarmas(String id_talarmas){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        String[] columnas={"id","id_talarmas","idenc","invord","conclusion"};
        String[] argumentos={String.valueOf(id_talarmas)};
        Cursor cur=db.query(base.table_name, columnas, "id_talarmas=?",argumentos, null, null, null);

        if(cur.getCount()==0) return "Sin Datos";
        StringBuffer buff=new StringBuffer();

        while(cur.moveToNext()){
            buff.append(cur.getInt(0) + "+" + cur.getString(1) +  "+" + cur.getString(2) + "+" + cur.getString(3) +  "+" + cur.getString(4));
        }

        return buff.toString();
    }

    public int update_row3(String id,String id_talarmas,String idenc,String invord,String conclusion){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        ContentValues cv=new ContentValues();
        cv.put("id_talarmas",id_talarmas);
        cv.put("idenc",idenc);
        cv.put("invord",invord);
        cv.put("conclusion",conclusion);
        String[] argumentos={String.valueOf(id)};
        int count=db.update(base.table_name,cv ,"id=?" , argumentos);
        return count;  ///count n˙mero de filas afectadas
    }

    public int update_conclusion(String id_talarmas,String conclusion){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        ContentValues cv=new ContentValues();
        cv.put("conclusion",conclusion);
        String[] argumentos={String.valueOf(id_talarmas)};
        int count=db.update(base.table_name,cv ,"id_talarmas=?" , argumentos);
        return count;  ///count n˙mero de filas afectadas
    }

    public int delete_row3(int id){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        String[] argumentos={String.valueOf(id)};
        int count=db.delete(base.table_name, "id=?", argumentos);
        return count;  ///count n˙mero de filas afectadas
    }

    static class sqlite3 extends SQLiteOpenHelper {

        static final String database_name="seguimiento.db";
        static final String table_name="tdatos3";
        static final int database_version=1;
        private Context context;


        sqlite3(Context context){
            super(context,database_name,null,database_version);
            this.context=context;
            //mensajero.message(context, "constructor");
        }


        @Override
        public void onCreate(SQLiteDatabase db) {
            String query1="create table " + table_name + "(id integer primary key autoincrement,id_talarmas varchar(6),idenc varchar(6),invord varchar(6),conclusion varchar(500))";
            try {
                db.execSQL(query1);
                //mensajero.message(context, "Creando Tablas.",true);
            } catch (SQLException e) {
                mensajero.message(context, e.toString(),true);
            }
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            String query="drop table if exists " + table_name;

            try {
                db.execSQL(query);
                //mensajero.message(context, "Eliminando tablas.",true);
                onCreate(db);
            } catch (SQLException e) {
                mensajero.message(context, e.toString(),true);
            }
        }

    }//end sqlite class





}
