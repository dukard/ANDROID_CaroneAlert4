package org.dukard.caronealert4;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class db_adapter2 {

    sqlite2 base;
    private Context context;

    public db_adapter2(Context context){
        this.context=context;
        base=new sqlite2(context);
    }

    public String select_distinct2(){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        Cursor cur=db.rawQuery("select DISTINCT idenc from tdatos2",null);

        StringBuffer buff=new StringBuffer();
        while(cur.moveToNext()){
            buff.append(cur.getInt(0) + ",");
        }

        return buff.toString();
    }

	/*public String select_distinct2(){
		SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
		Cursor cur=db.rawQuery("select DISTINCT idenc from tdatos2",null);

		StringBuffer buff=new StringBuffer();
		while(cur.moveToNext()){
			buff.append(cur.getInt(0) + ",");
		}

		return buff.toString();
	}*/

    public long insertar2(String id_Talarmas,String marca,String agencia,String tipoenc,String idenc,String invord,String tbl_cliente,String tbl_encuesta,String fecha,String hora,String leido,String borrado){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        ContentValues cv=new ContentValues();
        cv.put("id_Talarmas",id_Talarmas);
        cv.put("marca",marca);
        cv.put("agencia",agencia);
        cv.put("tipoenc",tipoenc);
        cv.put("idenc",idenc);
        cv.put("invord",invord);
        cv.put("tbl_cliente",tbl_cliente);
        cv.put("tbl_encuesta",tbl_encuesta);
        cv.put("fecha",fecha);
        cv.put("hora",hora);
        cv.put("leido",leido);
        cv.put("borrado",borrado);
        long id=db.insert(base.table_name, null, cv);
        return id;  ///id negativo es malo
    }

    public String max_id2(){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        String[] columnas={"id"};
        Cursor cur=db.query(base.table_name, columnas, null,null, null, null, null);

        StringBuffer buff=new StringBuffer();
        cur.moveToLast();
        buff.append(cur.getInt(0));

        return buff.toString();
    }

    public String select_data2(String orden){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        String[] columnas={"id","id_Talarmas","marca","agencia","tipoenc","idenc","invord","tbl_cliente","tbl_encuesta","fecha","hora","leido","borrado"};
        String[] argumentos={"No"};
        Cursor cur=db.query(base.table_name, columnas, "borrado=?",argumentos, null, null,orden);

        StringBuffer buff=new StringBuffer();
        while(cur.moveToNext()){
            buff.append(cur.getInt(0) + "!" + cur.getString(1) + "!" + cur.getString(2) + "!" + cur.getString(3) + "!" + cur.getString(4) + "!" + cur.getString(5) + "!" + cur.getString(6) + "!" + cur.getString(7) + "!" + cur.getString(8) + "!" + cur.getString(9) + "!" + cur.getString(10) + "!" + cur.getString(11) +  "!" + cur.getString(12) + "|");
        }

        return buff.toString();
    }

    public String select_data3(String orden,String tipo_enc){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        String[] columnas={"id","id_Talarmas","marca","agencia","tipoenc","idenc","invord","tbl_cliente","tbl_encuesta","fecha","hora","leido","borrado"};
        String[] argumentos={"No",tipo_enc};
        Cursor cur=db.query(base.table_name, columnas, "borrado=? and tipoenc=?",argumentos, null, null,orden);

        StringBuffer buff=new StringBuffer();
        while(cur.moveToNext()){
            buff.append(cur.getInt(0) + "!" + cur.getString(1) + "!" + cur.getString(2) + "!" + cur.getString(3) + "!" + cur.getString(4) + "!" + cur.getString(5) + "!" + cur.getString(6) + "!" + cur.getString(7) + "!" + cur.getString(8) + "!" + cur.getString(9) + "!" + cur.getString(10) + "!" + cur.getString(11) +  "!" + cur.getString(12) + "|");
        }

        return buff.toString();
    }

    public String select_data4(){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        String[] columnas={"id","id_Talarmas","marca","agencia","tipoenc","idenc","invord","tbl_cliente","tbl_encuesta","fecha","hora","leido","borrado"};
        String[] argumentos={"Si"};
        Cursor cur=db.query(base.table_name, columnas,"borrado=?",argumentos, null, null,null);

        StringBuffer buff=new StringBuffer();
        while(cur.moveToNext()){
            buff.append(cur.getInt(0) + "!" + cur.getString(1) + "!" + cur.getString(2) + "!" + cur.getString(3) + "!" + cur.getString(4) + "!" + cur.getString(5) + "!" + cur.getString(6) + "!" + cur.getString(7) + "!" + cur.getString(8) + "!" + cur.getString(9) + "!" + cur.getString(10) + "!" + cur.getString(11) +  "!" + cur.getString(12) + "|");
        }

        return buff.toString();
    }

	/*public String select_data2(String orden){
		SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
		String[] columnas={"id","id_Talarmas","marca","agencia","tipoenc","idenc","invord","tbl_cliente","tbl_encuesta","fecha","hora","leido","borrado"};
		Cursor cur=db.query(base.table_name, columnas, null,null, null, null,orden);

		StringBuffer buff=new StringBuffer();
		while(cur.moveToNext()){
			buff.append(cur.getInt(0) + "!" + cur.getString(1) + "!" + cur.getString(2) + "!" + cur.getString(3) + "!" + cur.getString(4) + "!" + cur.getString(5) + "!" + cur.getString(6) + "!" + cur.getString(7) + "!" + cur.getString(8) + "!" + cur.getString(9) + "!" + cur.getString(10) + "!" + cur.getString(11) +  "!" + cur.getString(12) + "|");
		}

		return buff.toString();
	}*/

    public String search_data2(int id){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        String[] columnas={"id","id_Talarmas","marca","agencia","tipoenc","idenc","invord","tbl_cliente","tbl_encuesta","fecha","hora","leido","borrado"};
        String[] argumentos={String.valueOf(id)};
        Cursor cur=db.query(base.table_name, columnas, "id=?",argumentos, null, null, null);

        if(cur.getCount()==0) return "Sin Datos";
        StringBuffer buff=new StringBuffer();

        while(cur.moveToNext()){
            buff.append(cur.getInt(0) + "!" + cur.getString(1) + "!" + cur.getString(2) + "!" + cur.getString(3) + "!" + cur.getString(4) + "!" + cur.getString(5) + "!" + cur.getString(6) + "!" + cur.getString(7) + "!" + cur.getString(8) + "!" + cur.getString(9) + "!" + cur.getString(10) + "!" + cur.getString(11) + "!" + cur.getString(12));
        }

        return buff.toString();
    }

    public String search_data3(int id){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        String[] columnas={"id","id_Talarmas","marca","agencia","tipoenc","idenc","invord","tbl_cliente","tbl_encuesta","fecha","hora","leido","borrado"};
        String[] argumentos={String.valueOf(id)};
        Cursor cur=db.query(base.table_name, columnas, "id=?",argumentos, null, null, null);

        if(cur.getCount()==0) return "Sin Datos";
        StringBuffer buff=new StringBuffer();

        while(cur.moveToNext()){
            buff.append(cur.getString(1) + "!" + cur.getString(2) + "!" + cur.getString(3) + "!" + cur.getString(4) + "!" + cur.getString(5) + "!" + cur.getString(6));
        }

        return buff.toString();
    }

    public int update_row2(String id_Talarmas,String marca,String agencia,String id,String tipoenc,String idenc,String invord,String tbl_cliente,String tbl_encuesta,String fecha,String hora,String leido,String borrado){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        ContentValues cv=new ContentValues();
        cv.put("id_Talarmas",id_Talarmas);
        cv.put("marca",marca);
        cv.put("agencia",agencia);
        cv.put("tipoenc",tipoenc);
        cv.put("idenc",idenc);
        cv.put("invord",invord);
        cv.put("tbl_cliente",tbl_cliente);
        cv.put("tbl_encuesta",tbl_encuesta);
        cv.put("fecha",fecha);
        cv.put("hora",hora);
        cv.put("leido",leido);
        cv.put("borrado",borrado);
        String[] argumentos={String.valueOf(id)};
        int count=db.update(base.table_name,cv ,"id=?" , argumentos);
        return count;  ///count n˙mero de filas afectadas
    }

    public int update_leido(String id,String estado){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        ContentValues cv=new ContentValues();
        cv.put("leido",estado);
        String[] argumentos={String.valueOf(id)};
        int count=db.update(base.table_name,cv ,"id=?" , argumentos);
        return count;  ///count n˙mero de filas afectadas
    }

    public int update_borrado(String id,String estado){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        ContentValues cv=new ContentValues();
        cv.put("borrado",estado);
        String[] argumentos={String.valueOf(id)};
        int count=db.update(base.table_name,cv ,"id=?" , argumentos);
        return count;  ///count n˙mero de filas afectadas
    }

    public int delete_row2(int id){
        SQLiteDatabase db=base.getWritableDatabase(); //this call oncreate in sqlite class
        String[] argumentos={String.valueOf(id)};
        int count=db.delete(base.table_name, "id=?", argumentos);
        return count;  ///count n˙mero de filas afectadas
    }

    static class sqlite2 extends SQLiteOpenHelper {

        static final String database_name="encuesta.db";
        static final String table_name="tdatos2";
        static final int database_version=1;
        private Context context;


        sqlite2(Context context){
            super(context,database_name,null,database_version);
            this.context=context;
            //mensajero.message(context, "constructor");
        }


        @Override
        public void onCreate(SQLiteDatabase db) {
            String query2="create table " + table_name + "(id integer primary key autoincrement,id_Talarmas varchar(10) UNIQUE,marca varchar(50),agencia varchar(50),tipoenc varchar(15),idenc varchar(15),invord varchar(30),tbl_cliente varchar(1024),tbl_encuesta varchar(2048),fecha varchar(15),hora varchar(5),leido varchar(2),borrado varchar(2))";
            try {
                db.execSQL(query2);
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
