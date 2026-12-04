package pe.edu.udh.estudiopomodoro.controller;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import java.time.LocalDate;
import java.util.*;
import pe.edu.udh.estudiopomodoro.R;
import pe.edu.udh.estudiopomodoro.model.*;
import pe.edu.udh.estudiopomodoro.model.negocio.*;

public class MetasActivity extends BaseActivity {
    private String semana;
    private LinearLayout filas;
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);preparar(R.layout.activity_metas,true);
        semana=b==null?getIntent().getStringExtra("semana"):b.getString("semana");if(semana==null)semana=Fechas.semanaActual();
        filas=findViewById(R.id.contenedorMetas);
        findViewById(R.id.btnSemanaAnterior).setOnClickListener(v->mover(-1));findViewById(R.id.btnSemanaSiguiente).setOnClickListener(v->mover(1));
        findViewById(R.id.btnElegirSemana).setOnClickListener(v->{LocalDate d=LocalDate.parse(semana);new DatePickerDialog(this,(p,y,m,dia)->{semana=Fechas.lunes(LocalDate.of(y,m+1,dia)).toString();cargar();},d.getYear(),d.getMonthValue()-1,d.getDayOfMonth()).show();});
        findViewById(R.id.btnRecargar).setOnClickListener(v->cargar());
    }
    @Override protected void onResume(){super.onResume();cargar();}
    private void mover(int n){semana=LocalDate.parse(semana).plusWeeks(n).toString();cargar();}
    private static class Datos {List<Ambito> ambitos;List<MetaSemanal> metas;ReporteSemanal reporte;}
    private void cargar(){texto(R.id.tvSemana,Fechas.rango(semana));String seleccion=semana;
        ejecutar(()->{Datos d=new Datos();d.ambitos=repositorio.ambitos();d.metas=repositorio.metas(seleccion);d.reporte=repositorio.reporte(seleccion,0);return d;},d->{
            filas.removeAllViews();boolean pasada=LocalDate.parse(seleccion).isBefore(LocalDate.parse(Fechas.semanaActual()));
            texto(R.id.tvEstado,d.ambitos.isEmpty()?getString(R.string.vacio_ambitos):pasada?getString(R.string.metas_pasadas):getString(R.string.ayuda_metas));
            for(Ambito a:d.ambitos){MetaSemanal encontrada=null;for(MetaSemanal m:d.metas)if(m.ambitoId==a.id)encontrada=m;
                final MetaSemanal meta=encontrada;long efectivo=0;for(ReporteSemanal.FilaAmbito f:d.reporte.ambitos)if(f.id==a.id)efectivo=f.efectivoMs;
                TextView t=new TextView(this);t.setTextAppearance(this,R.style.TextoNormal);t.setPadding(0,20,0,6);
                t.setText(getString(R.string.fila_meta,a.nombre,minutos(efectivo),meta==null?getString(R.string.sin_meta):getString(R.string.duracion_minutos,meta.minutos)));filas.addView(t);
                Button editar=new Button(this);editar.setText(meta==null?R.string.definir_meta:R.string.ajustar_meta);editar.setEnabled(!pasada&&a.activo);
                editar.setOnClickListener(v->editar(a,meta,seleccion));filas.addView(editar);
                if(meta!=null){Button borrar=new Button(this);borrar.setText(R.string.eliminar_meta);borrar.setEnabled(!pasada);
                    borrar.setOnClickListener(v->new AlertDialog.Builder(this).setMessage(R.string.confirmar_eliminar_meta).setNegativeButton(R.string.no,null)
                            .setPositiveButton(R.string.eliminar,(x,y)->ejecutar(()->{repositorio.eliminarMeta(meta.id);return true;},ok->cargar())).show());filas.addView(borrar);}
            }
        });
    }
    private void editar(Ambito a,MetaSemanal anterior,String semanaElegida){
        EditText minutos=new EditText(this);minutos.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);minutos.setContentDescription(getString(R.string.minutos_meta));
        minutos.setPadding(36,16,36,16);if(anterior!=null)minutos.setText(String.valueOf(anterior.minutos));
        AlertDialog d=new AlertDialog.Builder(this).setTitle(a.nombre).setMessage(getString(R.string.meta_semana,Fechas.rango(semanaElegida)))
                .setView(minutos).setNegativeButton(R.string.no,null).setPositiveButton(R.string.btn_guardar,null).create();
        d.setOnShowListener(x->d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            MetaSemanal m=new MetaSemanal();m.id=anterior==null?0:anterior.id;m.ambitoId=a.id;m.semana=semanaElegida;m.minutos=numero(minutos);
            if(m.minutos<1||m.minutos>10080){minutos.setError(getString(R.string.regla_meta));return;}
            ejecutar(()->repositorio.guardarMeta(m),ok->{d.dismiss();mensaje(R.string.guardado);cargar();});
        }));d.show();
    }
    @Override protected void onSaveInstanceState(Bundle b){b.putString("semana",semana);super.onSaveInstanceState(b);}
}
