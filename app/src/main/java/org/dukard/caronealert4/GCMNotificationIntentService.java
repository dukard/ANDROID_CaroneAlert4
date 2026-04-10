package org.dukard.caronealert4;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.IntentService;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.PowerManager;

import androidx.core.app.NotificationCompat;
//import com.google.android.gms.gcm.GoogleCloudMessaging;
import com.google.gson.Gson;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapPrimitive;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class GCMNotificationIntentService extends IntentService {


	/*public static final int NOTIFICATION_ID = 1;
	private NotificationManager mNotificationManager;
	NotificationCompat.Builder builder;
	public static final String TAG = "GCMNotificationIntentService";
	static final String MESSAGE_KEY = "message";*/

    String Err,STR,ids_enc,cad_base,cad_base4;
    String[] pedazo1,user;
    db_adapter1 base;
    db_adapter2 base2;
    db_adapter4 base4;
    public static final String ACTION_ALARM = "org.dukard.caronealert4.ACTION_ALARM";
    public Context elcontext;
    eltipo2 json2;
    Gson gson2;
    NotificationCompat.Builder noticia2;
    Notification noti2;
    NotificationManager notimanager2;
    Process process,process2;
    static String servidor="8.8.8.8";
    static String servidor3="8.8.4.4";
    //static String servidor="www.carone.com.mx";
    //static String servidor3="carone.com.mx";
    private MediaPlayer player1,player2;


    public GCMNotificationIntentService() {
        super("GcmIntentService");
    }

    @Override
    protected void onHandleIntent(Intent intent) {

        try {


            PowerManager pm = (PowerManager) elcontext.getSystemService(Context.POWER_SERVICE);
            @SuppressLint("InvalidWakeLockTag") PowerManager.WakeLock wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "TAG");
            wl.acquire();

            noticia2=new NotificationCompat.Builder(elcontext.getApplicationContext());
            noticia2.setAutoCancel(true);
            noticia2.setContentTitle("Nuevas Alertas");
            noticia2.setContentText("Hay " + json2.Encuesta.size() + " Nuevas Alarmas en las Encuestas de Salida.");
            noticia2.setSmallIcon(R.drawable.ic_launcher);
            noticia2.setPriority(Notification.PRIORITY_HIGH);
            noticia2.setTicker("Hay Nuevas Alertas...");

            Intent inbox = new Intent(elcontext.getApplicationContext(),MainActivity.class);
            inbox.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            PendingIntent pendiente=PendingIntent.getActivity(elcontext.getApplicationContext(),0,inbox,PendingIntent.FLAG_UPDATE_CURRENT);
            noticia2.setContentIntent(pendiente);

            noti2=noticia2.build();
            notimanager2=(NotificationManager) elcontext.getApplicationContext().getSystemService(elcontext.NOTIFICATION_SERVICE);
            notimanager2.notify(1818,noti2);

            elcontext.getApplicationContext().startService(new Intent(elcontext.getApplicationContext(),nano_service.class));

            wl.release();


        /**Bundle extras = intent.getExtras();
        GoogleCloudMessaging gcm = GoogleCloudMessaging.getInstance(this);

        String messageType = gcm.getMessageType(intent);

        elcontext=this;


        player1=MediaPlayer.create(elcontext, R.raw.mariocoin);
        player1.setLooping(false);
        player1.start();


            PowerManager pm = (PowerManager) elcontext.getSystemService(Context.POWER_SERVICE);
            PowerManager.WakeLock wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "TAG");
            wl.acquire();


            base=new db_adapter1(elcontext);
            cad_base=base.select_data1().trim();

            if(!(cad_base.compareTo("")==0)){

                base2=new db_adapter2(elcontext);
                ids_enc=base2.select_distinct2().trim();

                if(ids_enc.trim().compareTo("")==0) ids_enc="";
                else ids_enc=ids_enc.substring(0, (ids_enc.length()-1));

                cad_base=cad_base.substring(0,(cad_base.length()-1));
                pedazo1=cad_base.split("\\+");
                user=pedazo1[2].split("\\%\\&");


                if(hayono()) new android_to_ws028("android_alertas",user[3],user[4],ids_enc).execute();
                else {
                    mensajero.message(elcontext.getApplicationContext(),"No se pudo sincronizar remote...",true);
                    //reiniciar();
                }
            }


            wl.release();**/
        }
        catch (Exception e) {
            mensajero.message(elcontext.getApplicationContext(),e.toString(),true);
            //reiniciar();
        }


        //GcmBroadcastReceiver.completeWakefulIntent(intent);



    }


    private class android_to_ws028 extends AsyncTask<String, Object, Object > {

        String METHOD_NAME="";
        String SOAP_ACTION="http://DSorrow.com/";
        final String NAMESPACE="http://DSorrow.com/";
        final String URL="http://prospectos.carone.com.mx:8880/ws2/WebService.asmx";
        String tipoenc,agencias,ids_enc;

        public android_to_ws028(String metodo,String tipoenc,String agencias,String ids_enc) {
            this.METHOD_NAME=metodo;
            this.SOAP_ACTION += metodo;
            this.tipoenc=tipoenc;
            this.agencias=agencias;
            this.ids_enc=ids_enc;
        }

        @Override
        protected String doInBackground(String... params) {
            String resultado="";

            try {
                SoapObject request = new SoapObject(NAMESPACE, METHOD_NAME);
                request.addProperty("tipoenc", tipoenc);
                request.addProperty("agencias", agencias);
                request.addProperty("ids_enc", ids_enc);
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
                mensajero.message(elcontext.getApplicationContext(),e.toString(),true);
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
                    int i;
                    gson2=new Gson();
                    json2=gson2.fromJson(result.toString(),eltipo2.class);

                    for(i=0;i<json2.Encuesta.size();i++){
                        if(base2.insertar2(json2.Encuesta.get(i).id,json2.Encuesta.get(i).marca,json2.Encuesta.get(i).agencia,json2.Encuesta.get(i).tipoenc,json2.Encuesta.get(i).idenc,json2.Encuesta.get(i).invord,json2.Encuesta.get(i).tbl_cliente,json2.Encuesta.get(i).tbl_encuesta,json2.Encuesta.get(i).fecha,json2.Encuesta.get(i).hora,"No","No")<0){
                            return;
                        }
                        else{
                            //si grabo
                        }
                    }
                    noticia2=new NotificationCompat.Builder(elcontext.getApplicationContext());
                    noticia2.setAutoCancel(true);
                    noticia2.setContentTitle("Nuevas Alertas");
                    noticia2.setContentText("Hay " + json2.Encuesta.size() + " Nuevas Alarmas en las Encuestas de Salida.");
                    noticia2.setSmallIcon(R.drawable.ic_launcher);
                    noticia2.setPriority(Notification.PRIORITY_HIGH);
                    noticia2.setTicker("Hay Nuevas Alertas...");

                    Intent inbox = new Intent(elcontext.getApplicationContext(),MainActivity.class);
                    inbox.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    PendingIntent pendiente=PendingIntent.getActivity(elcontext.getApplicationContext(),0,inbox,PendingIntent.FLAG_UPDATE_CURRENT);
                    noticia2.setContentIntent(pendiente);

                    noti2=noticia2.build();
                    notimanager2=(NotificationManager) elcontext.getApplicationContext().getSystemService(elcontext.NOTIFICATION_SERVICE);
                    notimanager2.notify(1818,noti2);

                    elcontext.getApplicationContext().startService(new Intent(elcontext.getApplicationContext(),nano_service.class));
                }
                super.onPostExecute(result);
            }
            catch (Exception e) {
                mensajero.message(elcontext.getApplicationContext(),e.toString(),true);
                this.cancel(true);
                //reiniciar();
            }
        }

    }


    private boolean hayono(){
        ConnectivityManager cm =(ConnectivityManager) elcontext.getSystemService(Context.CONNECTIVITY_SERVICE);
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

    private boolean hayono2(){
        ConnectivityManager cm =(ConnectivityManager) elcontext.getSystemService(Context.CONNECTIVITY_SERVICE);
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


    private void reiniciar() {
        Intent intento = new Intent(elcontext.getApplicationContext(), MainActivity.class);
        intento.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        elcontext.getApplicationContext().startActivity(intento);
        if (elcontext.getApplicationContext() instanceof Activity) {
            ((Activity) elcontext.getApplicationContext()).finish();
        }

        Runtime.getRuntime().exit(0);
    }





}
