package org.dukard.caronealert4;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class db_adapter1 {


    sqlite1 base;
    private Context context;

    public db_adapter1(Context context){
        this.context=context;
        base=new sqlite1(context);
    }

    public long insertar1(String tipo,String datos){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        ContentValues cv=new ContentValues();
        cv.put("tipo",tipo);
        cv.put("datos",datos);
        long id=db.insert(base.table_name, null, cv);
        return id;  ///id negativo es malo
    }

    public String max_id1(){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        String[] columnas={"id"};
        Cursor cur=db.query(base.table_name, columnas, null,null, null, null, null);

        StringBuffer buff=new StringBuffer();
        cur.moveToLast();
        buff.append(cur.getInt(0));

        return buff.toString();
    }

    public String select_data1(){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        String[] columnas={"id","tipo","datos"};
        Cursor cur=db.query(base.table_name, columnas, null,null, null, null, null);

        StringBuffer buff=new StringBuffer();
        while(cur.moveToNext()){
            buff.append(cur.getInt(0) + "+" + cur.getString(1) +  "+" + cur.getString(2) + "|");
        }

        return buff.toString();
    }

    public String search_data1(int id){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        String[] columnas={"id","tipo","datos"};
        String[] argumentos={String.valueOf(id)};
        Cursor cur=db.query(base.table_name, columnas, "id=?",argumentos, null, null, null);

        if(cur.getCount()==0) return "Sin Datos";
        StringBuffer buff=new StringBuffer();

        while(cur.moveToNext()){
            buff.append(cur.getInt(0) + "+" + cur.getString(1) +  "+" + cur.getString(2));
        }

        return buff.toString();
    }

    public int update_row1(int id,String tipo,String datos){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        ContentValues cv=new ContentValues();
        cv.put("tipo",tipo);  //nombre columna como llave, y el valor
        cv.put("datos",datos);  //nombre columna como llave, y el valor
        String[] argumentos={String.valueOf(id)};
        int count=db.update(base.table_name,cv ,"id=?" , argumentos);
        return count;  ///count n˙mero de filas afectadas
    }

    public int update_user(int id,String datos){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        ContentValues cv=new ContentValues();
        cv.put("datos",datos);  //nombre columna como llave, y el valor
        String[] argumentos={String.valueOf(id)};
        int count=db.update(base.table_name,cv ,"id=?" , argumentos);
        return count;  ///count n˙mero de filas afectadas
    }

    public int delete_row1(int id){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        String[] argumentos={String.valueOf(id)};
        int count=db.delete(base.table_name, "id=?", argumentos);
        return count;  ///count n˙mero de filas afectadas
    }

    static class sqlite1 extends SQLiteOpenHelper {

        static final String database_name="login.db";
        static final String table_name="tdatos1";
        static final int database_version=1;
        private Context context;


        sqlite1(Context context){
            super(context,database_name,null,database_version);
            this.context=context;
            //mensajero.message(context, "constructor");
        }


        @Override
        public void onCreate(SQLiteDatabase db) {
            String query1="create table " + table_name + "(id integer primary key autoincrement,tipo varchar(50),datos varchar(500))";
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
