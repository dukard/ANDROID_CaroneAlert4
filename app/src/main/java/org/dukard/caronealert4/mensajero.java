package org.dukard.caronealert4;

import android.content.Context;
import android.widget.Toast;

public class mensajero {

    public static void message(Context context,String message,boolean duracion){
        if(duracion) Toast.makeText(context, message, Toast.LENGTH_LONG).show();
        else Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

}

