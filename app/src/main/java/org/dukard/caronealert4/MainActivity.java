package org.dukard.caronealert4;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;


import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingService;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapPrimitive;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import static com.google.firebase.messaging.FirebaseMessaging.*;

public class MainActivity extends AppCompatActivity {

    db_adapter1 base;
    db_adapter4 base4;
    android_to_ws01 task1;
    String cad_base,cad_base4,STR,Err;
    LinearLayout.LayoutParams lp1;
    Process process,process2;
    static String servidor="8.8.8.8";
    static String servidor3="8.8.4.4";
    //static String servidor="www.carone.com.mx";
    //static String servidor3="carone.com.mx";
    public String[] pedazo1,user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //setContentView(R.layout.activity_main);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
        //this.deleteDatabase("login.db");
        //this.deleteDatabase("encuesta.db");
        //this.deleteDatabase("seguimiento.db");
        //this.deleteDatabase("bitacora.db");
        base=new db_adapter1(this);
        base4=new db_adapter4(this);
        cad_base=base.select_data1().trim();
        cad_base4=base4.select_data4();

        if(cad_base4.compareTo("")==0) {
            base4.insertar4("no", "", "");
            base4.insertar4("no", "", "");
        }
        else {
            base4.update_row4(1, "no", "", "");
            base4.update_row4(2, "no", "", "");
        }

        try {
            if(cad_base.compareTo("")==0){ //no hay nada
                //setResultado1("152%&Antonio%&Balat Hanun%&venta%&FORD-VASCONCELOS%&caronesite@gmail.com%&8119773631%&x%&x%&No%&android%&");
                final EditText log = new EditText(this);
                final EditText pass = new EditText(this);
                pass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                LinearLayout caja1=new LinearLayout(this);
                lp1=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.MATCH_PARENT);
                caja1.setLayoutParams(lp1);
                caja1.setOrientation(LinearLayout.VERTICAL);
                log.setBackgroundResource(R.drawable.border1);
                pass.setBackgroundResource(R.drawable.border1);
                log.setTextSize(30);
                pass.setTextSize(30);
                log.setTextColor(Color.parseColor("#007eca"));
                pass.setTextColor(Color.parseColor("#007eca"));
                log.setPadding(5, 0, 5, 0);
                pass.setPadding(5, 0, 5, 0);
                log.setHint("Login");
                pass.setHint("Password");
                lp1=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.MATCH_PARENT);
                lp1.setMargins(20, 20, 20, 20);
                log.setLayoutParams(lp1);
                pass.setLayoutParams(lp1);
                log.setFilters(new InputFilter[]{new InputFilter.LengthFilter(15)});
                pass.setFilters(new InputFilter[]{new InputFilter.LengthFilter(15)});
                caja1.addView(log);
                caja1.addView(pass);
                AlertDialog.Builder box1= new AlertDialog.Builder(this);
                //AlertDialog.Builder box1= new AlertDialog.Builder(this,AlertDialog.THEME_HOLO_LIGHT);
                //AlertDialog.Builder box1= new AlertDialog.Builder(this,R.style.Theme_Transparent1);
                box1.setTitle("Use Su Cuenta Para Loguearse...");
                //box2.setMessage("");
                box1.setIcon(R.drawable.user);
                box1.setView(caja1);
                box1.setPositiveButton("Enviar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String login="",password="";
                        login =log.getText().toString();
                        password=pass.getText().toString();
                        if((login.compareTo("")==0)||(password.compareTo("")==0)){ //
                            Toast.makeText(getApplicationContext(), "Login o Password En Blanco", Toast.LENGTH_LONG).show();
                            finish();
                        }
                        else{
                            if(hayono()) {
                                task1 = new android_to_ws01(MainActivity.this,"alert_login",login,password);
                                task1.execute();
                            }
                            else {
                                Toast.makeText(getApplicationContext(), "No se pudo sincronizar 1...", Toast.LENGTH_LONG).show();
                            }
                        }
                    }
                });
                box1.setNegativeButton("Cancelar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        finish();
                    }
                });
                box1.show();
            }
            else{  //si hay datos
                Intent intento=new  Intent(getApplicationContext(),menuactivity.class);
                startActivity(intento);
                finish();
            }
        }
        catch (Exception e) {
            Toast.makeText(this, e.toString(), Toast.LENGTH_LONG).show();
        }
    }

    public void setResultado1(String resultado) {
        try{
            if(resultado.indexOf("Error:") >= 0){
                mensajero.message(this, "Error: " + resultado,true);
                finish();
            }
            else if(resultado.indexOf("Error") >= 0){
                mensajero.message(this, "Error: " + resultado,true);
                finish();
            }
            else if(resultado.compareTo("")==0){
                mensajero.message(this, "Error: Sin Datos\n",true);
                finish();
            }
            else{
                if(base.insertar1("user_dat", resultado)<0){
                    mensajero.message(this, "Error insertar user_dat",true);
                    return;
                }
                else {

                    obtener_token();

                }
            }
        }
        catch (Exception e) {
            Toast.makeText(this, e.toString(), Toast.LENGTH_LONG).show();
            //reiniciar();
        }
    }


    public void obtener_token() {

        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(new OnCompleteListener<String>(){

            @Override
            public void onComplete(@NonNull Task<String> task) {
                if(!task.isSuccessful()){
                    mensajero.message(getApplicationContext(),"Falló en Adquirir token",true);
                    return;
                }
                mensajero.message(getApplicationContext(),task.getResult().toString(),true);

                base=new db_adapter1(getApplicationContext());
                cad_base=base.select_data1().trim();
                cad_base=cad_base.substring(0,(cad_base.length()-1));
                pedazo1=cad_base.split("\\+");
                user=pedazo1[2].split("\\%\\&");

                if(hayono()) new android_to_ws030("update_token",user[7],user[8],task.getResult().toString()).execute();
                else {
                    //mensajero.message(mContext,"No se pudo sincronizar device...",true);
                    //reiniciar();
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                mensajero.message(getApplicationContext(),e.toString(),true);
            }
        });

    }



    private class android_to_ws030 extends AsyncTask<String, Object, Object > {

        String METHOD_NAME="";
        String SOAP_ACTION="http://DSorrow.com/";
        final String NAMESPACE="http://DSorrow.com/";
        final String URL="http://prospectos.carone.com.mx:8880/ws2/WebService.asmx";
        String login,password,id_device;

        public android_to_ws030(String metodo,String login,String password,String id_device) {
            this.METHOD_NAME=metodo;
            this.SOAP_ACTION += metodo;
            this.login=login;
            this.password=password;
            this.id_device=id_device;
        }

        @Override
        protected String doInBackground(String... params) {
            String resultado="";

            try {
                SoapObject request = new SoapObject(NAMESPACE, METHOD_NAME);
                request.addProperty("login", login);
                request.addProperty("password", password);
                request.addProperty("tokendevice", id_device);
                SoapSerializationEnvelope sobre = new SoapSerializationEnvelope(SoapEnvelope.VER11);
                sobre.dotNet = true;
                sobre.setOutputSoapObject(request);
                HttpTransportSE transporte;
                transporte = new HttpTransportSE(URL);
                transporte.call(SOAP_ACTION, sobre);
                SoapPrimitive r = (SoapPrimitive) sobre.getResponse();
                resultado = r.toString();
            }
            catch (Exception e) {
                mensajero.message(getApplicationContext(),e.toString(),true);
                //base4.update_row4(1, "no", "", "");
                this.cancel(true);
                //reiniciar();
            }

            return resultado;
        }

        @Override
        protected void onPostExecute(Object result) {
            try {

                if(result.toString().indexOf("Error:") >= 0){
                    return;
                }
                else if(result.toString().indexOf("Error") >= 0){
                    return;
                }
                else if(result.toString().compareTo("")==0){
                    return;
                }
                else{
                    reiniciar();
                }
                super.onPostExecute(result);
            }
            catch (Exception e) {
                mensajero.message(getApplicationContext(),e.toString(),true);
                this.cancel(true);
                //reiniciar();
            }
        }

    }







    private boolean hayono(){
        ConnectivityManager cm =(ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        if (netInfo != null && netInfo.isConnectedOrConnecting()&&netInfo.isAvailable()&&netInfo.isConnected()){
            try {
                process = Runtime.getRuntime().exec("/system/bin/ping -c 1 " + servidor);
                int mPingResult = process.waitFor();
                if(mPingResult == 0){
                    BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                    int i,l;
                    char[] buffer = new char[4096];
                    StringBuffer output = new StringBuffer();
                    while ((i = reader.read(buffer)) > 0)
                        output.append(buffer, 0, i);
                    reader.close();
                    STR = output.toString();
                    l=STR.indexOf("received,");
                    if(l>0){
                        l=Integer.parseInt((STR.substring((l-3),l)).trim());
                        if(l>0){
                            return true;
                        }
                        else{
                            if(hayono2()) return true;
                            return false;
                        }
                    }
                    else{
                        return false;
                    }
                }else{
                    return false;
                }
            }
            catch (IOException erro)
            {
                reiniciar();
                return false;
            }
            catch (Exception e) {
                //reiniciar();
                return false;
            }
        }
        else{
            Err="Network no v·lido";
            return false;
        }
    }

    private boolean hayono2(){
        ConnectivityManager cm =(ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        if (netInfo != null && netInfo.isConnectedOrConnecting()){
            try {
                process2 = Runtime.getRuntime().exec("/system/bin/ping -c 1 " + servidor3);
                BufferedReader reader = new BufferedReader(new InputStreamReader(process2.getInputStream()));
                int i,l;
                char[] buffer = new char[4096];
                StringBuffer output = new StringBuffer();
                while ((i = reader.read(buffer)) > 0)
                    output.append(buffer, 0, i);
                reader.close();
                STR = output.toString();
                l=STR.indexOf("received,");
                if(l>0){
                    l=Integer.parseInt((STR.substring((l-3),l)).trim());
                    if(l>0){
                        return true;
                    }
                    else{
                        return false;
                    }
                }
                else{
                    return false;
                }
            }
            catch (IOException e) {
                Err=e.toString();
                //reiniciar();
                return false;
            }
            catch (Exception e) {
                //reiniciar();
                return false;
            }
        }
        else{
            Err="Network no v·lido";
            return false;
        }
    }


    public void error_conexion1(String err){
        if(task1!=null) task1.cancel(true);
        mensajero.message(this,err,true);
    }

    private void reiniciar() {
        Intent intento = new Intent(this, MainActivity.class);
        intento.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        this.startActivity(intento);
        if (this instanceof Activity) {
            ((Activity) this).finish();
        }

        //stopService(new Intent(this,scan_service.class));
        //alarmManager.cancel(alarmIntent2);

        Runtime.getRuntime().exit(0);
    }













}
