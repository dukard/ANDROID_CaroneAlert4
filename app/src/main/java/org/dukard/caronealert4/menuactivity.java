package org.dukard.caronealert4;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.PowerManager;
import android.widget.Toast;

import com.google.android.material.navigation.NavigationView;

import androidx.core.app.NotificationCompat;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapPrimitive;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import com.google.gson.Gson;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;


public class menuactivity extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;
    db_adapter1 base;
    db_adapter2 base2;
    db_adapter4 base4;
    String cad_base,cad_base4,Err,STR,ids_enc;
    public menuactivity mContext;
    Context contexto;
    public String[] pedazo1,pedazo10,user10,user;
    public String filtro_tipoenc,id_db,email_cliente,tel_cliente,id_talarmas,id_enc,inv_ord;
    public boolean permiso_asincrono;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.l_menuactivity);

        try{
            Toolbar toolbar = findViewById(R.id.toolbar);
            setSupportActionBar(toolbar);

            DrawerLayout drawer = findViewById(R.id.drawer_layout);
            NavigationView navigationView = findViewById(R.id.nav_view);
            // Passing each menu ID as a set of Ids because each
            // menu should be considered as top level destinations.
            mAppBarConfiguration = new AppBarConfiguration.Builder(
                    R.id.nav_alertas,R.id.nav_papelera)
                    .setDrawerLayout(drawer)
                    .build();
            NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
            NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
            NavigationUI.setupWithNavController(navigationView, navController);
            navigationView.setItemIconTintList(null);

            //navigationView.setNavigationItemSelectedListener(this);
            //navigationView.setCheckedItem(R.id.nav_alertas);

            /*******
            navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
                @Override
                public boolean onNavigationItemSelected(MenuItem menuItem) {
                    int id = menuItem.getItemId();
                    if(id == R.id.nav_venta) {
                        loadFragment(new Menu01Fragment());
                    } else if(id == R.id.nav_alertas) {
                        loadFragment(new Menu02Fragment());
                    }
                    //////////////////////drawer.closeDrawer(GravityCompat.START);
                    return true;
                }
            });
            ******/



            base=new db_adapter1(this);
            base2=new db_adapter2(this);
            base4=new db_adapter4(this);
            cad_base=base.select_data1().trim();
            cad_base4=base4.select_data4();
            mContext=this;
            contexto = getApplicationContext();
            cad_base=cad_base.substring(0,(cad_base.length()-1));
            pedazo1=cad_base.split("\\+");
            filtro_tipoenc="todas";
            user=pedazo1[2].split("\\%\\&");

            if(user[9].compareTo("Si")==0) {
                Toast.makeText(this, "Usuario No Autorizado...", Toast.LENGTH_LONG).show();
                finish();
                Runtime.getRuntime().exit(0);
            }

            if(user[3].compareTo("todas")==0) {

            }
            else {

            }

            cad_base=base.select_data1().trim();

            if(!(cad_base.compareTo("")==0)){

                ids_enc=base2.select_distinct2().trim();

                if(ids_enc.trim().compareTo("")==0) ids_enc="";
                else ids_enc=ids_enc.substring(0, (ids_enc.length()-1));

                cad_base=cad_base.substring(0,(cad_base.length()-1));
                pedazo10=cad_base.split("\\+");
                user10=pedazo10[2].split("\\%\\&");

                if(hayono()) new android_to_ws025("android_alertas",user10[3],user10[4],ids_enc).execute();
                else {
                    //mensajero.message(this,"No se pudo sincronizar 2...",true);
                    //reiniciar();
                }

            }

        }
        catch (Exception e) {
            Toast.makeText(this, e.toString(), Toast.LENGTH_LONG).show();
        }
    }

    /*
    public void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.nav_host_fragment, fragment);
        transaction.commit();
    }
    */
    /*****
    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {

    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        //Toast.makeText(this, item.toString(), Toast.LENGTH_LONG).show();
        return false;
    }
    ****/

    private class android_to_ws025 extends AsyncTask<String, Object, Object > {

        String METHOD_NAME="";
        String SOAP_ACTION="http://DSorrow.com/";
        final String NAMESPACE="http://DSorrow.com/";
        final String URL="http://prospectos.carone.com.mx:8880/ws2/WebService.asmx";
        String tipoenc,agencias,ids_enc;

        public android_to_ws025(String metodo,String tipoenc,String agencias,String ids_enc) {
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
                mensajero.message(mContext,e.toString(),true);
                //base4.update_row4(1, "no", "", "");
                this.cancel(true);
                reiniciar();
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

                    PowerManager pm = (PowerManager) mContext.getSystemService(Context.POWER_SERVICE);
                    @SuppressLint("InvalidWakeLockTag") PowerManager.WakeLock wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "TAG");
                    wl.acquire();

                    noticia2=new NotificationCompat.Builder(mContext);
                    noticia2.setAutoCancel(true);
                    noticia2.setContentTitle("Nuevas Alertas");
                    noticia2.setContentText("Hay " + json2.Encuesta.size() + " Nuevas Alarmas en las Encuestas de Salida.");
                    noticia2.setSmallIcon(R.drawable.ic_launcher);
                    noticia2.setPriority(Notification.PRIORITY_HIGH);
                    noticia2.setTicker("Hay Nuevas Alertas...");

                    Intent inbox = new Intent(mContext,MainActivity.class);
                    inbox.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    PendingIntent pendiente=PendingIntent.getActivity(mContext,0,inbox,PendingIntent.FLAG_UPDATE_CURRENT);
                    noticia2.setContentIntent(pendiente);

                    noti2=noticia2.build();
                    notimanager2=(NotificationManager) mContext.getApplicationContext().getSystemService(mContext.NOTIFICATION_SERVICE);
                    notimanager2.notify(1818,noti2);

                    mContext.getApplicationContext().startService(new Intent(mContext.getApplicationContext(),nano_service.class));

                    wl.release();
                }
                super.onPostExecute(result);
            }
            catch (Exception e) {
                mensajero.message(mContext.getApplicationContext(),e.toString(),true);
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

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        Toast.makeText(this, "click en el notifiction", Toast.LENGTH_LONG).show();
    }


    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }
}
