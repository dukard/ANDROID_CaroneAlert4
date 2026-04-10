package org.dukard.caronealert4;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.AsyncTask;
import android.os.Handler;
import android.os.IBinder;
import android.os.PowerManager;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.google.gson.Gson;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapPrimitive;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import java.util.Timer;
import java.util.TimerTask;

public class scan_service extends Service {


    public Timer timer;
    public TimerTask timerTask;
    //we are going to use a handler to be able to run in our TimerTask
    public final Handler handler = new Handler();
    public MediaPlayer player;
    String Err,STR,ids_enc,tipoenc,agencias;
    db_adapter2 base2;
    db_adapter4 base4;
    eltipo1 json1;
    Gson gson1;
    NotificationCompat.Builder noticia;
    Notification noti;
    NotificationManager notimanager;

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent,int flags,int startId) {
        this.tipoenc = intent.getStringExtra("tipoenc");
        this.agencias = intent.getStringExtra("agencias");
        starttimertask();
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        stoptimertask();
    }

    public void stoptimertask() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    public void starttimertask() {
        if (timer == null) {
            try {
                startTimer();
                player=MediaPlayer.create(getApplicationContext(), R.raw.mariobrosgameover);
                player.setLooping(false);
                base2=new db_adapter2(getApplicationContext());
                base4=new db_adapter4(getApplicationContext());
            }
            catch (Exception e) {
                mensajero.message(getApplicationContext(),e.toString(),true);
            }
        }
    }

    public void startTimer() {
        timer = new Timer();
        initializeTimerTask();
        //function,delay,interval
        timer.schedule(timerTask, 2000, 15000);
    }

    public void initializeTimerTask() {

        timerTask = new TimerTask() {

            public void run() {

                handler.post(new Runnable() {

                    public void run() {


                        PowerManager pm = (PowerManager) getApplicationContext().getSystemService(Context.POWER_SERVICE);
                        PowerManager.WakeLock wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "TAG");
                        // acquire the lock
                        wl.acquire();

                        ids_enc=base2.select_distinct2().trim();

                        if(ids_enc.trim().compareTo("")==0) ids_enc="";
                        else ids_enc=ids_enc.substring(0, (ids_enc.length()-1));

                        //mensajero.message(getApplicationContext(),cad_base2,false);
                        new android_to_ws02("android_alertas",tipoenc,agencias,ids_enc).execute();


                        // release the lock
                        wl.release();



                    }  ///end run
                });  //end handler
            }  // end run
        };   //end task
    }

    private class android_to_ws02 extends AsyncTask<String, Object, Object > {

        String METHOD_NAME="";
        String SOAP_ACTION="http://DSorrow.com/";
        final String NAMESPACE="http://DSorrow.com/";
        final String URL="http://prospectos.carone.com.mx:8880/ws2/WebService.asmx";
        String tipoenc,agencias,ids_enc;

        public android_to_ws02(String metodo,String tipoenc,String agencias,String ids_enc) {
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
                mensajero.message(getApplicationContext(),e.toString(),true);
                this.cancel(true);
            }

            return resultado;
        }

        @Override
        protected void onPostExecute(Object result) {
            try {
                //mensajero.message(getApplicationContext(),result.toString(),false);

                int z;
                String[] aux=new String[5];

				/*player.start();

			    Calendar cal = Calendar.getInstance();
        		aux[0]=Integer.toString(cal.get(Calendar.DAY_OF_MONTH));
        		aux[1]=Integer.toString((cal.get(Calendar.MONTH)+1));
        		aux[2]=Integer.toString(cal.get(Calendar.YEAR));
        		aux[3]=Integer.toString(cal.get(Calendar.HOUR_OF_DAY));
        		aux[4]=Integer.toString(cal.get(Calendar.MINUTE));

        		for(z=0;z<aux.length;z++){
        			if(aux[z].length()==1) aux[z]= "0" + aux[z];
        		}

        		String vfecha=aux[0] + "/" + aux[1] + "/" + aux[2];
        		String vhora=aux[3] + ":" + aux[4];

            	if(base4.insertar4("scan_service", vfecha, vhora)<0){
					//
				}
				else {
					//
				}*/

                ///////////////////////////////////////////////////////////////////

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
                    gson1=new Gson();
                    json1=gson1.fromJson(result.toString(),eltipo1.class);

                    for(i=0;i<json1.Encuesta.size();i++){
                        if(base2.insertar2(json1.Encuesta.get(i).id,json1.Encuesta.get(i).marca,json1.Encuesta.get(i).agencia,json1.Encuesta.get(i).tipoenc,json1.Encuesta.get(i).idenc,json1.Encuesta.get(i).invord,json1.Encuesta.get(i).tbl_cliente,json1.Encuesta.get(i).tbl_encuesta,json1.Encuesta.get(i).fecha,json1.Encuesta.get(i).hora,"No","No")<0){
                            return;
                        }
                        else{
                            //si grabo
                        }
                    }
                    noticia=new NotificationCompat.Builder(getApplicationContext());
                    noticia.setAutoCancel(true);
                    noticia.setContentTitle("Nuevas Alertas");
                    noticia.setContentText("Hay " + json1.Encuesta.size() + " Nuevas Alarmas\nen las Encuestas de Salida.");
                    noticia.setSmallIcon(R.drawable.ic_launcher);
                    noticia.setPriority(Notification.PRIORITY_HIGH);
                    noticia.setTicker("Hay Nuevas Alertas...");

                    Intent inbox = new Intent(getApplicationContext(),MainActivity.class);
                    inbox.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    PendingIntent pendiente=PendingIntent.getActivity(getApplicationContext(),0,inbox,PendingIntent.FLAG_UPDATE_CURRENT);
                    noticia.setContentIntent(pendiente);

                    noti=noticia.build();
                    notimanager=(NotificationManager) getApplicationContext().getSystemService(NOTIFICATION_SERVICE);
                    notimanager.notify(1212,noti);
                    ////////////////////////player2.start();
                    startService(new Intent(getApplicationContext(),nano_service.class));
                }
                super.onPostExecute(result);
            }
            catch (Exception e) {
                mensajero.message(getApplicationContext(),e.toString(),true);
                this.cancel(true);
            }
        }

    }











}
