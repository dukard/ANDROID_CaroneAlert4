package org.dukard.caronealert4.fragmentos;


import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ScrollView;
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
import org.dukard.caronealert4.db_adapter2;
import org.dukard.caronealert4.mensajero;
import org.dukard.caronealert4.menuactivity;

import java.util.ArrayList;
import java.util.List;

public class Menu02Fragment  extends Fragment {

    private menuactivity parentActivity;
    private View parentView;
    db_adapter2 base2;
    String cad_base2;
    String[] datos;
    private List<String> alertalista;
    private AppAdapter mAdapter;
    private SwipeMenuListView mListView;
    LinearLayout.LayoutParams lp1;
    ScrollView sc;
    LinearLayout cont;


    public View onCreateView(@NonNull LayoutInflater inflater,ViewGroup container, Bundle savedInstanceState) {

        int i;

        try {
            parentActivity = (menuactivity) getActivity();
            parentView = inflater.inflate(R.layout.menu02, container, false);
            base2=new db_adapter2(getActivity());
            cad_base2=base2.select_data4();

            if(!(cad_base2.compareTo("")==0)) {
                datos=cad_base2.split("\\|");
                if(datos.length>0) {
                    alertalista = new ArrayList<String>();

                    for(i=0;i<datos.length;i++) {
                        alertalista.add(datos[i]);
                    }

                    mListView = (SwipeMenuListView) parentView.findViewById(R.id.listView);
                    mAdapter = new AppAdapter();
                    mListView.setAdapter((ListAdapter) mAdapter);
                    sc=(ScrollView) parentView.findViewById(R.id.sc);
                    cont=(LinearLayout) parentView.findViewById(R.id.cont);
                }


                /*****    step 1. create a MenuCreator      ***/
                SwipeMenuCreator creator = new SwipeMenuCreator() {

                    @Override
                    public void create(SwipeMenu menu) {
                        SwipeMenuItem recycleItem = new SwipeMenuItem(getActivity());
                        // set item background
                        ////deleteItem.setBackground(new ColorDrawable(Color.rgb(0xF9,0x3F, 0x25)));
                        recycleItem.setBackground(R.drawable.border66);
                        // set item width
                        recycleItem.setWidth(dp2px(70));
                        // set a icon
                        recycleItem.setIcon(R.drawable.recycle);
                        // set item title
                        recycleItem.setTitle("Reciclar");
                        // set item title fontsize
                        recycleItem.setTitleSize(18);
                        // set item title font color
                        recycleItem.setTitleColor(Color.WHITE);
                        // add to menu   index 1
                        menu.addMenuItem(recycleItem);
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
                            case 0: recycle_alerta(item); break;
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
                    public boolean onItemLongClick(AdapterView<?> parent, View view,int position, long id) {
                        Toast.makeText(getActivity(), position + " long click", Toast.LENGTH_SHORT).show();
                        return false;
                    }
                });
            }  //end cad_base2
        }
        catch (Exception e) {
            mensajero.message(getActivity(), e.toString(), true);
        }

        return parentView;
    }

    private void recycle_alerta(String item) {

        try {
            String[] pedazos2=item.split("\\!");
            base2.update_borrado(pedazos2[0],"No");
            reiniciar();

        } catch (Exception e) {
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
            if (convertView == null) {
                convertView = View.inflate(getActivity(),R.layout.item_list_app, null);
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
            else if(pedazos1[2].compareTo("MERECEDES BENZ")==0) holder.logo.setImageDrawable(getResources().getDrawable(R.drawable.mercedes));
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







}
