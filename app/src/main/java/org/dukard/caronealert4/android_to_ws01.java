package org.dukard.caronealert4;

import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapPrimitive;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import android.os.AsyncTask;

public class android_to_ws01 extends AsyncTask<String, Object, Object > {

    String METHOD_NAME="";
    String SOAP_ACTION="http://DSorrow.com/";
    final String NAMESPACE="http://DSorrow.com/";
    final String URL="http://prospectos.carone.com.mx:8880/ws2/WebService.asmx";
    private MainActivity activity;
    private String log,pas;

    public android_to_ws01(MainActivity activity,String metodo,String log,String pas) {
        this.activity = activity;
        this.METHOD_NAME=metodo;
        this.SOAP_ACTION += metodo;
        this.log=log;
        this.pas=pas;
    }

    @Override
    protected void onPreExecute() {
        //
    }

    @Override
    protected String doInBackground(String... params) {

        String resultado="";

        try {
            SoapObject request = new SoapObject(NAMESPACE, METHOD_NAME);
            request.addProperty("log", log);
            request.addProperty("pas", pas);
            SoapSerializationEnvelope sobre = new SoapSerializationEnvelope(SoapEnvelope.VER11);
            sobre.dotNet = true;
            sobre.setOutputSoapObject(request);
            HttpTransportSE transporte;
            transporte = new HttpTransportSE(URL);
            transporte.call(SOAP_ACTION, sobre);
            SoapPrimitive r = (SoapPrimitive) sobre.getResponse();
            //SoapObject r = (SoapObject) sobre.getResponse();
            resultado = r.toString();
        }
        catch (Exception e) {
            ////////e.printStackTrace();
            if(activity.task1!=null) activity.task1.cancel(true);
            activity.error_conexion1(e.toString());
        }

        return resultado;
    }

    @Override
    protected void onPostExecute(Object result) {
        activity.setResultado1(result.toString());
        super.onPostExecute(result);
    }

}
