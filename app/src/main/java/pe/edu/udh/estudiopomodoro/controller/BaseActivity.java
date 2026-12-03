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
        setContentView(layout);repositorio=Repositorio.getInstance(this);
        setSupportActionBar((Toolbar)findViewById(R.id.toolbar));
        if(getSupportActionBar()!=null)getSupportActionBar().setDisplayHomeAsUpEnabled(volver);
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
    protected void abrir(Class<?> pantalla){startActivity(new Intent(this,pantalla));}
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
        if(getClass()!=destino)startActivity(new Intent(this,destino).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));
        return true;
    }
}
