package org.dukard.caronealert4.fragmentos;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import org.dukard.caronealert4.BaseSwipListAdapter;
import org.dukard.caronealert4.MainActivity;
import org.dukard.caronealert4.R;
import org.dukard.caronealert4.SwipeMenu;
import org.dukard.caronealert4.SwipeMenuCreator;
import org.dukard.caronealert4.SwipeMenuItem;
import org.dukard.caronealert4.SwipeMenuListView;
import org.dukard.caronealert4.db_adapter1;
import org.dukard.caronealert4.db_adapter2;
import org.dukard.caronealert4.db_adapter3;
import org.dukard.caronealert4.mensajero;
import org.dukard.caronealert4.menuactivity;
import org.dukard.caronealert4.nano_service;
import org.ksoap2.SoapEnvelope;
import org.ksoap2.serialization.SoapObject;
import org.ksoap2.serialization.SoapPrimitive;
import org.ksoap2.serialization.SoapSerializationEnvelope;
import org.ksoap2.transport.HttpTransportSE;

import java.util.ArrayList;
import java.util.List;


public class Menu01Fragment extends Fragment implements View.OnClickListener {

    private menuactivity parentActivity;
    private View parentView;
    db_adapter1 base;
    db_adapter2 base2;
    db_adapter3 base3;
    String cad_base,cad_base2;
    public String cad_base3;
    public String filtro_tipoenc,id_db,email_cliente,tel_cliente,id_talarmas,id_enc,inv_ord;f
    String[] datos;
    private List<String> alertalista;
    private SwipeMenuListView mListView;
    private AppAdapter mAdapter;
    ScrollView sc;
    LinearLayout cont,detalle;
    ImageButton bregresar,bgrupo,bllamada,bemail,bconclusion;
    boolean actualizar;
    LinearLayout.LayoutParams lp1;
    public TextView txt_conclusion;
    String[] pedazo1,user;


    public View onCreateView(@NonNull LayoutInflater inflater,ViewGroup container, Bundle savedInstanceState) {
        int i;

        try {
            parentActivity = (menuactivity) getActivity();
            parentView = inflater.inflate(R.layout.menu01, container, false);
            base=new db_adapter1(getActivity());
            base2 = new db_adapter2(getActivity());
            base3 = new db_adapter3(getActivity());

            cad_base=base.select_data1().trim();
            cad_base=cad_base.substring(0,(cad_base.length()-1));
            pedazo1=cad_base.split("\\+");
            filtro_tipoenc="todas";
            user=pedazo1[2].split("\\%\\&");

            if (filtro_tipoenc.compareTo("todas") == 0)
                cad_base2 = base2.select_data2("marca,agencia,tipoenc,id desc");
            else if (filtro_tipoenc.compareTo("venta") == 0)
                cad_base2 = base2.select_data3("marca,agencia,tipoenc,id desc", "venta");
            else if (filtro_tipoenc.compareTo("postventa") == 0)
                cad_base2 = base2.select_data3("marca,agencia,tipoenc,id desc", "postventa");

            if (!(cad_base2.compareTo("") == 0)) {
                //mensajero.message(getActivity(),cad_base2,false);
                datos = cad_base2.split("\\|");
                if (datos.length > 0) {
                    alertalista = new ArrayList<String>();

                    for (i = 0; i < datos.length; i++) {
                        alertalista.add(datos[i]);
                    }

                    mListView = (SwipeMenuListView) parentView.findViewById(R.id.listView);
                    mAdapter = new AppAdapter();
                    mListView.setAdapter(mAdapter);
                    sc = (ScrollView) parentView.findViewById(R.id.sc);
                    cont = (LinearLayout) parentView.findViewById(R.id.cont);
                    detalle = (LinearLayout) parentView.findViewById(R.id.detalle);
                    bregresar = (ImageButton) parentView.findViewById(R.id.bregresar);
                    bregresar.setBackgroundResource(R.drawable.leftarrow);
                    bregresar.setOnClickListener(this);
                }

                /*****    step 1. create a MenuCreator      ***/
                SwipeMenuCreator creator = new SwipeMenuCreator() {

                    @Override
                    public void create(SwipeMenu menu) {
                        SwipeMenuItem deleteItem = new SwipeMenuItem(parentActivity.mContext);
                        // set item background
                        ////deleteItem.setBackground(new ColorDrawable(Color.rgb(0xF9,0x3F, 0x25)));
                        deleteItem.setBackground(R.drawable.border66);
                        // set item width
                        deleteItem.setWidth(dp2px(70));
                        // set a icon
                        deleteItem.setIcon(R.drawable.borrar);
                        // set item title
                        deleteItem.setTitle("Quitar");
                        // set item title fontsize
                        deleteItem.setTitleSize(18);
                        // set item title font color
                        deleteItem.setTitleColor(Color.WHITE);
                        // add to menu   index 1
                        menu.addMenuItem(deleteItem);
                        // create "open" item
                        SwipeMenuItem openItem = new SwipeMenuItem(parentActivity.mContext);
                        // set item background
                        ///////////openItem.setBackground(new ColorDrawable(Color.rgb(0xC9, 0xC9,0xCE)));
                        openItem.setBackground(R.drawable.border66);
                        // set item width
                        openItem.setWidth(dp2px(70));
                        // set a icon
                        openItem.setIcon(R.drawable.open);
                        // set item title
                        openItem.setTitle("Abrir");
                        // set item title fontsize
                        openItem.setTitleSize(18);
                        // set item title font color
                        openItem.setTitleColor(Color.WHITE);
                        // add to menu   index 0
                        menu.addMenuItem(openItem);
                        // create "delete" item
                    }
                };

                // set creator
                mListView.setMenuCreator(creator);


                /***** step 2. listener item click event   ****/
                mListView.setOnMenuItemClickListener(new SwipeMenuListView.OnMenuItemClickListener() {
                    @Override
                    public boolean onMenuItemClick(int position, SwipeMenu menu, int index) {
                        String item = alertalista.get(position);
                        switch (index) {
                            case 0: delete_alerta(item); break;
                            case 1: open_alerta(item); break;
                        }
                        return false;
                    }
                });

                // set SwipeListener
                mListView.setOnSwipeListener(new SwipeMenuListView.OnSwipeListener() {

                    @Override
                    public void onSwipeStart(int position) {
                        // swipe start
                    }

                    @Override
                    public void onSwipeEnd(int position) {
                        // swipe end
                    }
                });

                // set MenuStateChangeListener
                mListView.setOnMenuStateChangeListener(new SwipeMenuListView.OnMenuStateChangeListener() {
                    @Override
                    public void onMenuOpen(int position) {
                    }

                    @Override
                    public void onMenuClose(int position) {
                    }
                });

                // other setting
                // listView.setCloseInterpolator(new BounceInterpolator());

                // test item long click
                mListView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {

                    @Override
                    public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                        Toast.makeText(parentActivity.mContext, position + " long click", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                });
            }
        }
        catch (Exception e) {
            mensajero.message(getActivity(), e.toString(), true);
        }

        return parentView;
    }




    private void open_alerta(String item) {
        int i;
        String id_sqlite,leido;
        TableLayout tb;
        TableRow rw;
        TextView txt;
        View espacio,line;
        LinearLayout lavista;
        String[] mitad;
        EditText et;

        try {
            mListView.setVisibility(View.GONE);
            detalle.setVisibility(View.VISIBLE);
            cont.removeAllViews();
            String[] pedazos2=item.split("\\!");
            String tipoencuesta=pedazos2[4];
            id_db=pedazos2[0];
            id_sqlite=pedazos2[0];
            id_talarmas=pedazos2[1];
            id_enc=pedazos2[5];
            inv_ord=pedazos2[6];
            leido=pedazos2[11];

            if(leido.compareTo("No")==0) getActivity().stopService(new Intent(getActivity(), nano_service.class));

            actualizar=false;
            String[] pedazos3=pedazos2[7].split("\\%\\&");
            String[] pedazos4=pedazos2[8].split("\\%\\&");
            email_cliente="";
            tel_cliente="";
            /////////////////  lista de correos y tel. del cliente
            if((pedazos2[2].compareTo("VOLKSWAGEN")==0)||(pedazos2[2].compareTo("SEAT")==0)) {

                if(tipoencuesta.compareTo("venta")==0) {
                    mitad=pedazos3[13].split("\\+");
                    if(mitad.length>1) email_cliente=mitad[1];
                    mitad=pedazos3[15].split("\\+");
                    if(mitad.length>1) tel_cliente=mitad[1];
                }
                else {
                    mitad=pedazos3[3].split("\\+");
                    if(mitad.length>1) email_cliente=mitad[1];
                    mitad=pedazos3[5].split("\\+");
                    if(mitad.length>1) tel_cliente=mitad[1];
                }

            }
            else if((pedazos2[2].compareTo("KIA")==0)||(pedazos2[2].compareTo("FORD")==0)||(pedazos2[2].compareTo("CHRYSLER")==0)||(pedazos2[2].compareTo("FIAT")==0)||(pedazos2[2].compareTo("MITSUBISHI")==0)||(pedazos2[2].compareTo("NISSAN")==0)||(pedazos2[2].compareTo("MG")==0)) {

                if(tipoencuesta.compareTo("venta")==0) {
                    mitad=pedazos3[12].split("\\+");
                    if(mitad.length>1) email_cliente=mitad[1];
                    mitad=pedazos3[13].split("\\+");
                    if(mitad.length>1) tel_cliente=mitad[1];
                }
                else {
                    mitad=pedazos3[4].split("\\+");
                    if(mitad.length>1) email_cliente=mitad[1];
                    mitad=pedazos3[5].split("\\+");
                    if(mitad.length>1) tel_cliente=mitad[1];
                }

            }
            else if(pedazos2[2].compareTo("CHEVROLET")==0) {

                if(pedazos2[3].compareTo("UNIVERSIDAD")==0) {
                    if(tipoencuesta.compareTo("venta")==0) {
                        mitad=pedazos3[13].split("\\+");
                        if(mitad.length>1) email_cliente=mitad[1];
                        mitad=pedazos3[15].split("\\+");
                        if(mitad.length>1) tel_cliente=mitad[1];
                    }
                    else {
                        mitad=pedazos3[3].split("\\+");
                        if(mitad.length>1) email_cliente=mitad[1];
                        mitad=pedazos3[5].split("\\+");
                        if(mitad.length>1) tel_cliente=mitad[1];
                    }
                }
                else {
                    if(tipoencuesta.compareTo("venta")==0) {
                        mitad=pedazos3[12].split("\\+");
                        if(mitad.length>1) email_cliente=mitad[1];
                        mitad=pedazos3[13].split("\\+");
                        if(mitad.length>1) tel_cliente=mitad[1];
                    }
                    else {
                        mitad=pedazos3[4].split("\\+");
                        if(mitad.length>1) email_cliente=mitad[1];
                        mitad=pedazos3[5].split("\\+");
                        if(mitad.length>1) tel_cliente=mitad[1];
                    }
                }

            }
            else if(pedazos2[2].compareTo("MERCEDES BENZ")==0) {
                //
            }
            /////////////////////////////  end lista de correos y tel del cliente

            if(!(pedazos2[2].compareTo("MERCEDES BENZ")==0)) {
                tb=new TableLayout(getActivity());
                lp1=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f);
                tb.setLayoutParams(lp1);
                tb.setPadding(1, 1, 1, 1);
                tb.setColumnShrinkable(1,true);

                txt=new TextView(getActivity());
                txt.setText("DATOS DEL CLIENTE:");
                txt.setTextAppearance(getActivity(), R.style.estilo5);
                txt.setBackgroundColor(Color.parseColor("#0C7FA8"));
                tb.addView(txt);

                for(i=0;i<pedazos3.length;i++){
                    pedazos2=pedazos3[i].split("\\+");
                    rw=new TableRow(getActivity());
                    lp1=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.MATCH_PARENT, 1.0f);
                    rw.setLayoutParams(lp1);
                    //////rw.setBackgroundColor(Color.parseColor("#990099"));
                    txt=new TextView(getActivity());
                    txt.setTextAppearance(getActivity(), R.style.estilo5);
                    ////txt.setBackgroundColor(Color.parseColor("#00FF00"));
                    if(pedazos2.length>0) txt.setText(pedazos2[0]);
                    //txt.setGravity(Gravity.RIGHT);
                    ///txt.setPadding(0, 0, 10, 0);
                    lavista = new LinearLayout(getActivity());
                    lavista.setLayoutParams(new TableRow.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.MATCH_PARENT));
                    lavista.setBackgroundColor(Color.parseColor("#990099"));
                    lavista.setGravity(Gravity.RIGHT);
                    lavista.addView(txt);
                    rw.addView(lavista);
                    txt=new TextView(getActivity());
                    txt.setTextAppearance(getActivity(), R.style.estilo6);
                    //////txt.setBackgroundColor(Color.parseColor("#669999"));
                    if(pedazos2.length>1) txt.setText(pedazos2[1]);
                    lavista = new LinearLayout(getActivity());
                    lavista.setLayoutParams(new TableRow.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.MATCH_PARENT));
                    lavista.setBackgroundColor(Color.parseColor("#669999"));
                    lavista.setGravity(Gravity.LEFT);
                    lavista.setPadding(20, 0, 0, 0);
                    lavista.addView(txt);
                    rw.addView(lavista);
                    tb.addView(rw);
                }

                cont.addView(tb);

                lp1=new LinearLayout.LayoutParams(20,80);
                espacio=new View(getActivity());
                espacio.setLayoutParams(lp1);
                cont.addView(espacio);
            }

            tb=new TableLayout(getActivity());
            lp1=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT);
            tb.setLayoutParams(lp1);
            tb.setPadding(1, 1, 1, 1);
            tb.setColumnShrinkable(0,true);

            txt=new TextView(getActivity());
            txt.setText("ENCUESTA:");
            txt.setTextAppearance(getActivity(), R.style.estilo5);
            txt.setBackgroundColor(Color.parseColor("#0C7FA8"));
            tb.addView(txt);

            for(i=0;i<pedazos4.length;i++){
                pedazos2=pedazos4[i].split("\\+");
                rw=new TableRow(getActivity());
                lp1=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT);
                rw.setLayoutParams(lp1);
                txt=new TextView(getActivity());
                txt.setTextAppearance(getActivity(), R.style.estilo6a);
                /////txt.setPadding(0,5,0,5);
                /////txt.setBackgroundColor(Color.parseColor(pedazos2[0]));
                txt.setText(pedazos2[1]);
                lavista = new LinearLayout(getActivity());
                lavista.setLayoutParams(new TableRow.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.MATCH_PARENT));
                lavista.setBackgroundColor(Color.parseColor(pedazos2[0]));
                lavista.setGravity(Gravity.LEFT);
                lavista.addView(txt);
                rw.addView(lavista);
                rw.addView(respuesta(pedazos2[2],pedazos2[3]));
                tb.addView(rw);
                line = new View(getActivity());
                line.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.FILL_PARENT, 2));
                line.setBackgroundColor(Color.rgb(255,255,255));
                tb.addView(line);
            }

            cont.addView(tb);

            lp1=new LinearLayout.LayoutParams(20,80);
            espacio=new View(getActivity());
            espacio.setLayoutParams(lp1);
            cont.addView(espacio);

            txt=new TextView(getActivity());
            txt.setText("AcciÛn o Medidas Tomadas:");
            txt.setTextAppearance(getActivity(), R.style.estilo5);
            txt.setBackgroundColor(Color.parseColor("#0C7FA8"));
            cont.addView(txt);
            txt_conclusion=new TextView(getActivity());
            txt_conclusion.setId(2000);
            txt_conclusion.setTextAppearance(getActivity(), R.style.estilo6);
            txt_conclusion.setBackgroundColor(Color.parseColor("#AA7e0784"));
            cont.addView(txt_conclusion);
            cad_base3=base3.search_id_talarmas(id_talarmas);

            new android_to_ws09("leer_seg",id_talarmas).execute();

            if(!((cad_base3.compareTo("")==0)||(cad_base3.compareTo("Sin Datos")==0))){ //si hay dato entra
                String[] pedaceria=cad_base3.split("\\+");
                txt_conclusion.setText(pedaceria[4].replace("<br/>",System.getProperty("line.separator")));
            }

            sc.fullScroll(ScrollView.FOCUS_UP);
            sc.scrollTo(0, 0);
            if(leido.compareTo("No")==0) {
                base2.update_leido(id_sqlite,"Si");
                actualizar=true;
            }
        }
        catch (Exception e) {
            Toast.makeText(getActivity(), e.toString(), Toast.LENGTH_LONG).show();
        }
    }

    private LinearLayout respuesta(String resp,String tipo_resp) {
        LinearLayout vista;
        ImageView image;
        TextView txt;
        int numero=0;
        boolean texto;

        texto=false;


        if(resp.compareTo("")==0) {
            vista = new LinearLayout(getActivity());
            vista.setLayoutParams(new TableRow.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.MATCH_PARENT));
            vista.setBackgroundColor(Color.parseColor("#669999"));
            vista.setGravity(Gravity.CENTER);
            return vista;
        }


        if(tipo_resp.compareTo("5b")==0){
            if(resp.compareTo("Nada Satisfecho")==0) numero=R.drawable.face5;
            else if(resp.compareTo("Poco Satisfecho")==0) numero=R.drawable.face4;
            else if(resp.compareTo("Satisfecho")==0) numero=R.drawable.face3;
            else if(resp.compareTo("Muy Satisfecho")==0) numero=R.drawable.face2;
            else if(resp.compareTo("Totalmente Satisfecho")==0) numero=R.drawable.face1;
            else numero=R.drawable.face0;
        }
        else if(tipo_resp.compareTo("5v")==0){
            if(resp.compareTo("Nada Satisfecho")==0) numero=R.drawable.face5;
            else if(resp.compareTo("Un Poco Satisfecho")==0) numero=R.drawable.face4;
            else if(resp.compareTo("Algo Satisfecho")==0) numero=R.drawable.face3;
            else if(resp.compareTo("Muy Satisfecho")==0) numero=R.drawable.face2;
            else if(resp.compareTo("Completamente Satisfecho")==0) numero=R.drawable.face1;
            else numero=R.drawable.face0;
        }
        else if(tipo_resp.compareTo("5s")==0){
            if(resp.compareTo("uno")==0) numero=R.drawable.s1;
            else if(resp.compareTo("dos")==0) numero=R.drawable.s2;
            else if(resp.compareTo("tres")==0) numero=R.drawable.s3;
            else if(resp.compareTo("cuatro")==0) numero=R.drawable.s4;
            else if(resp.compareTo("cinco")==0) numero=R.drawable.s5;
            else numero=R.drawable.s5;
        }
        else if(tipo_resp.compareTo("5t")==0){
            if(resp.compareTo("Mala")==0) numero=R.drawable.face5;
            else if(resp.compareTo("Regular")==0) numero=R.drawable.face4;
            else if(resp.compareTo("Buena")==0) numero=R.drawable.face3;
            else if(resp.compareTo("Muy Buena")==0) numero=R.drawable.face2;
            else if(resp.compareTo("Excelente")==0) numero=R.drawable.face1;
            else numero=R.drawable.face0;
        }
        else if(tipo_resp.compareTo("5w")==0){
            switch(Integer.parseInt(resp)){
                case 0: numero=R.drawable.face5; break;
                case 1: numero=R.drawable.face4; break;
                case 2: numero=R.drawable.face3; break;
                case 3: numero=R.drawable.face2; break;
                case 4: numero=R.drawable.face1; break;
                default: numero=R.drawable.face0; break;
            }
        }
        else if(tipo_resp.compareTo("3op")==0){
            if(resp.compareTo("Excede mis Expectativas")==0) numero=R.drawable.face1;
            else if(resp.compareTo("Cubre mis Expectativas")==0) numero=R.drawable.face3;
            else if(resp.compareTo("No cubre mis Expectativas")==0) numero=R.drawable.face5;
            else numero=R.drawable.face0;
        }
        else if(tipo_resp.compareTo("10b")==0){
            switch(Integer.parseInt(resp)){
                case 1: numero=R.drawable.b1; break;
                case 2: numero=R.drawable.b2; break;
                case 3: numero=R.drawable.b3; break;
                case 4: numero=R.drawable.b4; break;
                case 5: numero=R.drawable.b5; break;
                case 6: numero=R.drawable.b6; break;
                case 7: numero=R.drawable.b7; break;
                case 8: numero=R.drawable.b8; break;
                case 9: numero=R.drawable.b9; break;
                case 10: numero=R.drawable.b10; break;
                default: numero=R.drawable.b10; break;
            }
        }
        else if(tipo_resp.compareTo("11b")==0){
            switch(Integer.parseInt(resp)){
                case 0: numero=R.drawable.m0; break;
                case 1: numero=R.drawable.m1; break;
                case 2: numero=R.drawable.m2; break;
                case 3: numero=R.drawable.m3; break;
                case 4: numero=R.drawable.m4; break;
                case 5: numero=R.drawable.m5; break;
                case 6: numero=R.drawable.m6; break;
                case 7: numero=R.drawable.m7; break;
                case 8: numero=R.drawable.m8; break;
                case 9: numero=R.drawable.m9; break;
                case 10: numero=R.drawable.m10; break;
                default: numero=R.drawable.m10; break;
            }
        }
        else if(tipo_resp.compareTo("submenu1")==0){
            switch(Integer.parseInt(resp)){
                case 1: numero=R.drawable.b1; break;
                case 2: numero=R.drawable.b2; break;
                case 3: numero=R.drawable.b3; break;
                case 4: numero=R.drawable.b4; break;
                case 5: numero=R.drawable.b5; break;
                case 6: numero=R.drawable.b6; break;
                case 7: numero=R.drawable.b7; break;
                case 8: numero=R.drawable.b8; break;
                case 9: numero=R.drawable.b9; break;
                case 10: numero=R.drawable.b10; break;
                default: numero=R.drawable.b10; break;
            }
        }
        else if(tipo_resp.compareTo("y/n")==0){
            if(resp.compareTo("Si")==0) numero=R.drawable.face6;
            else numero=R.drawable.face7;
        }
        else if(tipo_resp.compareTo("y/n/na")==0){
            if(resp.compareTo("Si")==0) numero=R.drawable.face6;
            else if(resp.compareTo("No")==0) numero=R.drawable.face7;
            else numero=R.drawable.face8;
        }
        else if(tipo_resp.compareTo("sc10")==0){
            switch(Integer.parseInt(resp)){
                case 0: numero=R.drawable.n0; break;
                case 1: numero=R.drawable.n1; break;
                case 2: numero=R.drawable.n2; break;
                case 3: numero=R.drawable.n3; break;
                case 4: numero=R.drawable.n4; break;
                case 5: numero=R.drawable.n5; break;
                case 6: numero=R.drawable.n6; break;
                case 7: numero=R.drawable.n7; break;
                case 8: numero=R.drawable.n8; break;
                case 9: numero=R.drawable.n9; break;
                case 10: numero=R.drawable.n10; break;
                default: numero=R.drawable.n10; break;
            }
        }
        else if(tipo_resp.compareTo("sc5")==0){
            switch(Integer.parseInt(resp)){
                case 0: numero=R.drawable.n0; break;
                case 1: numero=R.drawable.n1; break;
                case 2: numero=R.drawable.n2; break;
                case 3: numero=R.drawable.n3; break;
                case 4: numero=R.drawable.n4; break;
                case 5: numero=R.drawable.n5; break;
                default: numero=R.drawable.n5; break;
            }
        }
        else if(tipo_resp.compareTo("5stars")==0){
            numero=R.drawable.estrella;
        }
        else if((tipo_resp.compareTo("tipopago")==0)||(tipo_resp.compareTo("4b")==0)||(tipo_resp.compareTo("entrega")==0)||(tipo_resp.compareTo("entrega2")==0)||(tipo_resp.compareTo("opinion")==0)||(tipo_resp.compareTo("terminar")==0)||(tipo_resp.compareTo("comen")==0)||(tipo_resp.compareTo("submenu1")==0)||(tipo_resp.compareTo("cb3")==0)||(tipo_resp.compareTo("tcontacto")==0)||(tipo_resp.compareTo("3ele")==0)||(tipo_resp.compareTo("4ele")==0)||(tipo_resp.compareTo("4op")==0)||(tipo_resp.compareTo("6b")==0)) texto=true;

        vista = new LinearLayout(getActivity());
        vista.setLayoutParams(new TableRow.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.MATCH_PARENT));
        vista.setBackgroundColor(Color.parseColor("#669999"));
        ////vista.setPadding(30, 0, 0, 0);
        vista.setGravity(Gravity.CENTER);

        if(texto) {
            txt=new TextView(getActivity());
            txt.setLayoutParams(new TableRow.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,LinearLayout.LayoutParams.WRAP_CONTENT));

            if((tipo_resp.compareTo("opinion")==0)||(tipo_resp.compareTo("comen")==0)||(tipo_resp.compareTo("entrega")==0)||(tipo_resp.compareTo("cb3")==0)) {
                String cad="";
                int quedo=0;

                if(resp.length()>10) {
                    cad+=resp.substring(0,10) + "\n";
                    quedo=10;
                }
                if(resp.length()>20) {
                    cad+=resp.substring(10,20) + "\n";
                    quedo=20;
                }
                if(resp.length()>30) {
                    cad+=resp.substring(20,30) + "\n";
                    quedo=30;
                }
                if(resp.length()>40) {
                    cad+=resp.substring(30,40) + "\n";
                    quedo=40;
                }
                if(resp.length()>50) {
                    cad+=resp.substring(40,50) + "\n";
                    quedo=50;
                }
                if(resp.length()>60) {
                    cad+=resp.substring(50,60) + "\n";
                    quedo=60;
                }
                if(resp.length()>70) {
                    cad+=resp.substring(60,70) + "\n";
                    quedo=70;
                }
                if(resp.length()>80) {
                    cad+=resp.substring(70,80) + "\n";
                    quedo=80;
                }
                if(resp.length()>90) {
                    cad+=resp.substring(80,90) + "\n";
                    quedo=90;
                }
                if(resp.length()>100) {
                    cad+=resp.substring(90,100) + "\n";
                    quedo=100;
                }
                if(resp.length()>110) {
                    cad+=resp.substring(100,110) + "\n";
                    quedo=110;
                }
                if(resp.length()>120) {
                    cad+=resp.substring(110,120) + "\n";
                    quedo=120;
                }
                if(resp.length()>130) {
                    cad+=resp.substring(120,130) + "\n";
                    quedo=130;
                }
                if(resp.length()>140) {
                    cad+=resp.substring(130,140) + "\n";
                    quedo=140;
                }
                if(resp.length()>150) {
                    cad+=resp.substring(140,150) + "\n";
                    quedo=150;
                }
                if(resp.length()>160) {
                    cad+=resp.substring(150,160) + "\n";
                    quedo=160;
                }
                if(resp.length()>170) {
                    cad+=resp.substring(160,170) + "\n";
                    quedo=170;
                }
                if(resp.length()>180) {
                    cad+=resp.substring(170,180) + "\n";
                    quedo=180;
                }
                if(resp.length()>190) {
                    cad+=resp.substring(180,190) + "\n";
                    quedo=190;
                }
                if(resp.length()>200) {
                    cad+=resp.substring(190,200) + "\n";
                    quedo=200;
                }

                resp=cad + resp.substring(quedo,resp.length());
                txt.setTextSize(8);
            }

            txt.setText(resp);
            txt.setTextAppearance(getActivity(), R.style.estilo6);
            vista.addView(txt);
        }
        else {

            if(tipo_resp.compareTo("5stars")==0){
                txt=new TextView(getActivity());
                txt.setLayoutParams(new TableRow.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,LinearLayout.LayoutParams.WRAP_CONTENT));
                txt.setTextSize(50);
                txt.setTextColor(Color.parseColor("#FFFFFF"));
                txt.setText(resp);
                vista.addView(txt);
            }


            image=new ImageView(getActivity());
            //lp1=new LinearLayout.LayoutParams(150,150);
            lp1=new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,LinearLayout.LayoutParams.WRAP_CONTENT);
            lp1.gravity=Gravity.CENTER;
            image.setLayoutParams(lp1);
            image.setImageDrawable(getResources().getDrawable(numero));
            vista.addView(image);
        }

        return vista;
    }

    private void delete_alerta(String item) {

        try {
            String[] pedazos2=item.split("\\!");
            base2.update_borrado(pedazos2[0],"Si");
            reiniciar();

        } catch (Exception e) {
            mensajero.message(getActivity(), e.toString(), true);
        }
    }

    private void chat_alerta(String item) {

        try {
            String[] pedazos2=item.split("\\!");
            id_db=pedazos2[0];
            ////////////////////////////parentActivity.changeFragment(new Menu03Fragment());

        } catch (Exception e) {
            mensajero.message(getActivity(), e.toString(), true);
        }
    }

    @Override
    public void onClick(View v) {

         int id;

         id = v.getId();

         if(id==R.id.bregresar){
              if(actualizar) {
                  reiniciar();
              }
              else {
                   sc.fullScroll(ScrollView.FOCUS_UP);
                   ////sc.scrollTo(0, 0);
                   mListView.setVisibility(View.VISIBLE);
                   detalle.setVisibility(View.GONE);
              }
         }
         else if(id==2000){

         }
}

    private void reiniciar() {
        Intent intento = new Intent(getActivity(), MainActivity.class);
        intento.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        this.startActivity(intento);
        if (getActivity() instanceof Activity) {
            ((Activity) getActivity()).finish();
        }

        //stopService(new Intent(this,scan_service.class));
        //alarmManager.cancel(alarmIntent2);

        Runtime.getRuntime().exit(0);
    }


    class AppAdapter extends BaseSwipListAdapter {

        @Override
        public int getCount() {
            return alertalista.size();
        }

        @Override
        public String getItem(int position) {
            return alertalista.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            try {
                if (convertView == null) {
                    convertView = View.inflate(parentActivity.mContext,R.layout.item_list_app, null);
                    new ViewHolder(convertView);
                }
                ViewHolder holder = (ViewHolder) convertView.getTag();
                String item = getItem(position);

                String[] pedazos1=item.split("\\!");
                if(pedazos1[11].compareTo("No")==0) {
                    if(pedazos1[4].compareTo("venta")==0) holder.plantilla.setBackgroundResource(R.drawable.border66);
                    else if(pedazos1[4].compareTo("postventa")==0) holder.plantilla.setBackgroundResource(R.drawable.border67);
                }
                else holder.plantilla.setBackgroundResource(R.drawable.border68);
                if(pedazos1[2].compareTo("VOLKSWAGEN")==0) holder.logo.setImageDrawable(getResources().getDrawable(R.drawable.volkswagen));
                else if(pedazos1[2].compareTo("SEAT")==0) holder.logo.setImageDrawable(getResources().getDrawable(R.drawable.seat));
                else if(pedazos1[2].compareTo("CHEVROLET")==0) holder.logo.setImageDrawable(getResources().getDrawable(R.drawable.chevrolet));
                else if(pedazos1[2].compareTo("FORD")==0) holder.logo.setImageDrawable(getResources().getDrawable(R.drawable.ford));
                else if(pedazos1[2].compareTo("KIA")==0) holder.logo.setImageDrawable(getResources().getDrawable(R.drawable.kia));
                else if(pedazos1[2].compareTo("CHRYSLER")==0) holder.logo.setImageDrawable(getResources().getDrawable(R.drawable.chrysler));
                else if(pedazos1[2].compareTo("FIAT")==0) holder.logo.setImageDrawable(getResources().getDrawable(R.drawable.fiat));
                else if(pedazos1[2].compareTo("MITSUBISHI")==0) holder.logo.setImageDrawable(getResources().getDrawable(R.drawable.mitsubishi));
                else if(pedazos1[2].compareTo("MERCEDES BENZ")==0) holder.logo.setImageDrawable(getResources().getDrawable(R.drawable.mercedes));
                else if(pedazos1[2].compareTo("NISSAN")==0) holder.logo.setImageDrawable(getResources().getDrawable(R.drawable.nissan));
                else if(pedazos1[2].compareTo("MG")==0) holder.logo.setImageDrawable(getResources().getDrawable(R.drawable.mg));
                if(pedazos1[4].compareTo("venta")==0) holder.tipoenc.setImageDrawable(getResources().getDrawable(R.drawable.venta));
                else if(pedazos1[4].compareTo("postventa")==0) holder.tipoenc.setImageDrawable(getResources().getDrawable(R.drawable.postventa));
                holder.agencia.setText(pedazos1[3]);
                holder.agencia.setTextColor(Color.parseColor("#FFFFFF"));
                holder.id_db.setText(pedazos1[0]);
                holder.id_db.setTextColor(Color.parseColor("#CCCCCC"));
                holder.id_Talarmas.setText(pedazos1[1]);
                holder.id_Talarmas.setTextColor(Color.parseColor("#CCCCCC"));
                holder.idenc.setText(pedazos1[5]);
                holder.idenc.setTextColor(Color.parseColor("#CCCCCC"));
                if(pedazos1[4].compareTo("venta")==0) {
                    holder.inventario_orden.setText("No. Inventario: ");
                    holder.invord.setText(pedazos1[6]);
                }
                else if(pedazos1[4].compareTo("postventa")==0) {
                    holder.inventario_orden.setText("No. Orden: ");
                    holder.invord.setText(pedazos1[6]);
                }
                holder.inventario_orden.setTextColor(Color.parseColor("#CCCCCC"));
                holder.invord.setTextColor(Color.parseColor("#CCCCCC"));
                holder.fecha.setText(pedazos1[9]);
                holder.fecha.setTextColor(Color.parseColor("#CCCCCC"));
                holder.hora.setText(pedazos1[10]);
                holder.hora.setTextColor(Color.parseColor("#CCCCCC"));


                /***holder.iv_icon.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                Toast.makeText(parentActivity.mContext, "iv_icon_click", Toast.LENGTH_SHORT).show();
                }
                });
                 holder.tv_name.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                Toast.makeText(parentActivity.mContext,"iv_icon_click",Toast.LENGTH_SHORT).show();
                }
                });***/

            } catch (Exception e) {
                mensajero.message(getActivity(), e.toString(), true);
            }

            return convertView;
        }

        class ViewHolder {
            LinearLayout plantilla;
            ImageView logo,tipoenc;
            TextView id_db,agencia,id_Talarmas,idenc,invord,inventario_orden,fecha,hora;

            public ViewHolder(View view) {
                plantilla = (LinearLayout) view.findViewById(R.id.plantilla);
                logo = (ImageView) view.findViewById(R.id.logo);
                tipoenc = (ImageView) view.findViewById(R.id.tipoenc);
                id_db = (TextView) view.findViewById(R.id.id_db);
                id_db.setTextSize(18);
                agencia = (TextView) view.findViewById(R.id.agencia);
                id_Talarmas = (TextView) view.findViewById(R.id.id_Talarmas);
                id_Talarmas.setTextSize(18);
                idenc = (TextView) view.findViewById(R.id.idenc);
                idenc.setTextSize(18);
                invord = (TextView) view.findViewById(R.id.invord);
                invord.setTextSize(18);
                inventario_orden = (TextView) view.findViewById(R.id.inventario_orden);
                fecha = (TextView) view.findViewById(R.id.fecha);
                fecha.setTextSize(18);
                hora = (TextView) view.findViewById(R.id.hora);
                hora.setTextSize(18);
                view.setTag(this);
            }
        }

        @Override
        public boolean getSwipEnableByPosition(int position) {
            /***if(position % 2 == 0){
             return false;
             }***/
            return true;
        }
    }

    private int dp2px(int dp) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp,getResources().getDisplayMetrics());
    }

    private class android_to_ws09 extends AsyncTask<String, Object, Object > {

        String METHOD_NAME="";
        String SOAP_ACTION="http://DSorrow.com/";
        final String NAMESPACE="http://DSorrow.com/";
        final String URL="http://prospectos.carone.com.mx:8880/ws2/WebService.asmx";
        String id_talarmas;

        public android_to_ws09(String metodo,String id_talarmas) {
            this.METHOD_NAME=metodo;
            this.SOAP_ACTION += metodo;
            this.id_talarmas=id_talarmas;
        }

        @Override
        protected String doInBackground(String... params) {
            String resultado="";

            try {
                SoapObject request = new SoapObject(NAMESPACE, METHOD_NAME);
                request.addProperty("id_talarmas", id_talarmas);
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
                Toast.makeText(getActivity(), e.toString(), Toast.LENGTH_LONG).show();
                this.cancel(true);
            }

            return resultado;
        }

        @Override
        protected void onPostExecute(Object result) {
            try {
                if(result.toString().indexOf("Error:") >= 0){
                    Toast.makeText(getActivity(), "Error Al leer conclusion", Toast.LENGTH_LONG).show();
                }
                else if(result.toString().indexOf("Error") >= 0){
                    Toast.makeText(getActivity(), "Error Al leer conclusion", Toast.LENGTH_LONG).show();
                }
                else if(result.toString().compareTo("")==0){
                    Toast.makeText(getActivity(), "Error Al leer conclusion", Toast.LENGTH_LONG).show();
                }
                else{
                    ////cad_base3=base3.search_id_talarmas(resideMenu.id_talarmas);

                    if(!((cad_base3.compareTo("")==0)||(cad_base3.compareTo("Sin Datos")==0))){ ////si hay dato entra
                        if(base3.update_conclusion(id_talarmas,result.toString())>0) {
                            txt_conclusion.setText(result.toString().replace("<br/>",System.getProperty("line.separator")));
                        }
                    }
                    else {
                        if(base3.insertar3(id_talarmas,id_enc,inv_ord,result.toString())>-1) {
                            txt_conclusion.setText(result.toString().replace("<br/>",System.getProperty("line.separator")));
                        }
                    }



                }
                super.onPostExecute(result);
            }
            catch (Exception e) {
                mensajero.message(getActivity(),e.toString(),false);
                this.cancel(true);
            }
        }
    }










}