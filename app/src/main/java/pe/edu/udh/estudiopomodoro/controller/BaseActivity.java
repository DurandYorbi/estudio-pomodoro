package pe.edu.udh.estudiopomodoro.controller;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.util.*;
import java.util.concurrent.Callable;
import pe.edu.udh.estudiopomodoro.R;
import pe.edu.udh.estudiopomodoro.model.*;
import pe.edu.udh.estudiopomodoro.model.negocio.*;

public abstract class BaseActivity extends AppCompatActivity {
    protected Repositorio repositorio;
    protected boolean trabajando;
    private final Map<View,Boolean> habilitados = new HashMap<>();
    protected interface Respuesta<T> { void recibir(T valor); }
    protected void preparar(int layout,boolean volver) {
        android.widget.LinearLayout marco=new android.widget.LinearLayout(this);
        marco.setOrientation(android.widget.LinearLayout.VERTICAL);
        View contenido=getLayoutInflater().inflate(layout,marco,false);
        marco.addView(contenido,new android.widget.LinearLayout.LayoutParams(-1,0,1));
        setContentView(marco);repositorio=Repositorio.getInstance(this);
        boolean principal=getClass()==MainActivity.class||getClass()==TareasActivity.class||getClass()==ResumenActivity.class||getClass()==ConfiguracionActivity.class;
        if(principal||getClass()==TemporizadorActivity.class){
            com.google.android.material.bottomnavigation.BottomNavigationView nav=(com.google.android.material.bottomnavigation.BottomNavigationView)getLayoutInflater().inflate(R.layout.navegacion,marco,false);
            marco.addView(nav);
            int elegido=getClass()==TareasActivity.class?R.id.nav_tareas:getClass()==ResumenActivity.class?R.id.nav_reporte:getClass()==ConfiguracionActivity.class?R.id.nav_ajustes:R.id.nav_inicio;
            nav.setSelectedItemId(elegido);
            nav.setOnItemSelectedListener(item->{Class<?> destino=item.getItemId()==R.id.nav_tareas?TareasActivity.class:item.getItemId()==R.id.nav_reporte?ResumenActivity.class:item.getItemId()==R.id.nav_ajustes?ConfiguracionActivity.class:MainActivity.class;abrir(destino);return true;});
        }
        setSupportActionBar((Toolbar)findViewById(R.id.toolbar));
        if(getSupportActionBar()!=null)getSupportActionBar().setDisplayHomeAsUpEnabled(volver&&!principal);
    }
    protected <T> void ejecutar(Callable<T> trabajo,Respuesta<T> respuesta) {
        if(trabajando)return;
        ocupado(true);
        repositorio.io.execute(() -> {
            try {
                T valor=trabajo.call();
                runOnUiThread(() -> {
                    if(isFinishing()||isDestroyed())return;
                    ocupado(false);respuesta.recibir(valor);
                });
            } catch(Exception e) {
                runOnUiThread(() -> {
                    if(isFinishing()||isDestroyed())return;
                    ocupado(false);mostrarError(e);
                });
            }
        });
    }
    private void botones(View v) {
        if(v instanceof Button){habilitados.put(v,v.isEnabled());v.setEnabled(false);}
        if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)botones(((ViewGroup)v).getChildAt(i));
    }
    private void ocupado(boolean valor) {
        trabajando=valor;
        View p=findViewById(R.id.progreso);if(p!=null)p.setVisibility(valor?View.VISIBLE:View.GONE);
        if(valor){habilitados.clear();botones(findViewById(android.R.id.content));}
        else {for(Map.Entry<View,Boolean> e:habilitados.entrySet())e.getKey().setEnabled(e.getValue());habilitados.clear();}
    }
    protected void mostrarError(Exception e) {
        int mensaje=R.string.error_bd;
        if(e instanceof ReglaException) {
            int id=getResources().getIdentifier("regla_"+((ReglaException)e).codigo,"string",getPackageName());
            if(id!=0)mensaje=id;
        } else Log.e("EstudioPomodoro","Operacion fallida",e);
        Toast.makeText(this,mensaje,Toast.LENGTH_LONG).show();
        TextView estado=findViewById(R.id.tvEstado);
        if(estado!=null){estado.setVisibility(View.VISIBLE);estado.setText(mensaje);}
    }
    protected void mensaje(int id){Toast.makeText(this,id,Toast.LENGTH_SHORT).show();}
    protected void abrir(Class<?> pantalla){
        if(getClass()==pantalla)return;
        boolean principal=pantalla==MainActivity.class||pantalla==TareasActivity.class||pantalla==ResumenActivity.class||pantalla==ConfiguracionActivity.class;
        if(principal&&getClass()!=MainActivity.class){
            startActivity(new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP).putExtra("destino",pantalla.getSimpleName()));
        }else startActivity(new Intent(this,pantalla));
    }
    protected void abrirConId(Class<?> pantalla,long id){startActivity(new Intent(this,pantalla).putExtra("id",id));}
    protected boolean vacio(EditText e) {
        if(!e.getText().toString().trim().isEmpty())return false;
        e.setError(getString(R.string.error_vacio));e.requestFocus();return true;
    }
    protected int numero(EditText campo) {
        try{return Integer.parseInt(campo.getText().toString().trim());}catch(NumberFormatException e){return -1;}
    }
    protected String minutos(long ms){return String.format(Locale.getDefault(),"%.2f",ms/60000.0);}
    protected void texto(int id,String valor){((TextView)findViewById(id)).setText(valor);}
    @Override public boolean onCreateOptionsMenu(Menu menu){getMenuInflater().inflate(R.menu.menu_principal,menu);return true;}
    @Override public boolean onOptionsItemSelected(MenuItem item) {
        int id=item.getItemId();
        if(id==android.R.id.home){finish();return true;}
        Class<?> destino;
        if(id==R.id.menuInicio)destino=MainActivity.class;
        else if(id==R.id.menuAmbito)destino=AmbitosActivity.class;
        else if(id==R.id.menuTareas)destino=TareasActivity.class;
        else if(id==R.id.menuPlanificar)destino=PlanificarSesionActivity.class;
        else if(id==R.id.menuSesiones)destino=SesionesActivity.class;
        else if(id==R.id.menuMetas)destino=MetasActivity.class;
        else if(id==R.id.menuResumen)destino=ResumenActivity.class;
        else if(id==R.id.menuConfiguracion)destino=ConfiguracionActivity.class;
        else return super.onOptionsItemSelected(item);
        abrir(destino);
        return true;
    }
}
