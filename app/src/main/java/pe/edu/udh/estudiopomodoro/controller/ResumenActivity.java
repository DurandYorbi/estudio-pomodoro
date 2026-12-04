package pe.edu.udh.estudiopomodoro.controller;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import pe.edu.udh.estudiopomodoro.R;
import pe.edu.udh.estudiopomodoro.model.*;
import pe.edu.udh.estudiopomodoro.model.negocio.*;
import pe.edu.udh.estudiopomodoro.view.GraficoSemanalView;

public class ResumenActivity extends BaseActivity {
    private String semana;
    private Spinner filtro;
    private List<Ambito> ambitos=new ArrayList<>();
    private ReporteSemanal reporte;
    private String exportacion;
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);preparar(R.layout.activity_resumen,true);semana=b==null?Fechas.semanaActual():b.getString("semana",Fechas.semanaActual());
        if(b!=null)exportacion=b.getString("csv");filtro=findViewById(R.id.spFiltroAmbito);
        findViewById(R.id.btnSemanaAnterior).setOnClickListener(v->mover(-1));findViewById(R.id.btnSemanaSiguiente).setOnClickListener(v->mover(1));
        findViewById(R.id.btnElegirSemana).setOnClickListener(v->{LocalDate d=LocalDate.parse(semana);new DatePickerDialog(this,(p,y,m,dia)->{semana=Fechas.lunes(LocalDate.of(y,m+1,dia)).toString();cargar();},d.getYear(),d.getMonthValue()-1,d.getDayOfMonth()).show();});
        findViewById(R.id.btnHistorial).setOnClickListener(v->abrir(SesionesActivity.class));
        findViewById(R.id.btnRecargar).setOnClickListener(v->cargar());
        findViewById(R.id.btnAjustarMetas).setOnClickListener(v->startActivity(new Intent(this,MetasActivity.class).putExtra("semana",semana)));
        findViewById(R.id.btnExportar).setOnClickListener(v->{if(reporte==null)return;exportacion=ExportadorCsv.crear(reporte);
            Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("text/csv").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE,"Reporte_Pomodoro_"+semana+".csv");startActivityForResult(i,201);});
    }
    @Override protected void onResume(){super.onResume();long elegido=filtro.getSelectedItemPosition()>0&&filtro.getSelectedItemPosition()<=ambitos.size()?ambitos.get(filtro.getSelectedItemPosition()-1).id:0;
        ejecutar(()->repositorio.ambitos(),datos->{ambitos=datos;List<String> nombres=new ArrayList<>();nombres.add(getString(R.string.todos_ambitos));for(Ambito a:datos)nombres.add(a.nombre);
            ArrayAdapter<String>a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,nombres);a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);filtro.setAdapter(a);
            for(int n=0;n<datos.size();n++)if(datos.get(n).id==elegido)filtro.setSelection(n+1);cargar();});
    }
    private void mover(int n){semana=LocalDate.parse(semana).plusWeeks(n).toString();cargar();}
    private void cargar(){
        texto(R.id.tvSemana,Fechas.rango(semana));long ambito=filtro.getSelectedItemPosition()>0&&filtro.getSelectedItemPosition()<=ambitos.size()?ambitos.get(filtro.getSelectedItemPosition()-1).id:0;String elegida=semana;
        ejecutar(()->repositorio.reporte(elegida,ambito),r->{reporte=r;
            texto(R.id.tvTotales,getString(R.string.reporte_totales,minutos(r.efectivoMs),r.completadas,r.canceladas));
            ((GraficoSemanalView)findViewById(R.id.graficoSemanal)).setDatos(r.diarioMs);
            StringBuilder a=new StringBuilder(),t=new StringBuilder();
            for(ReporteSemanal.FilaAmbito f:r.ambitos){a.append(getString(R.string.reporte_ambito,f.nombre,minutos(f.efectivoMs))).append("\n");
                a.append(f.metaMin==0?getString(R.string.sin_meta):getString(R.string.cumplimiento,f.metaMin,String.format(Locale.getDefault(),"%.1f",f.porcentaje()))).append("\n\n");}
            for(ReporteSemanal.FilaTarea f:r.tareas)t.append(getString(R.string.reporte_tarea,f.nombre,f.ambito,minutos(f.efectivoMs))).append("\n\n");
            texto(R.id.tvResumenAmbitos,a.length()==0?getString(R.string.vacio_ambitos):a.toString());texto(R.id.tvResumenTareas,t.length()==0?getString(R.string.vacio_tareas):t.toString());
            texto(R.id.tvEstado,r.efectivoMs==0?getString(R.string.reporte_vacio):getString(R.string.criterio_reporte));
            findViewById(R.id.btnAjustarMetas).setEnabled(!LocalDate.parse(elegida).isBefore(LocalDate.parse(Fechas.semanaActual())));
        });
    }
    @Override protected void onActivityResult(int peticion,int resultado,Intent datos){super.onActivityResult(peticion,resultado,datos);
        if(peticion==201&&resultado==RESULT_OK&&datos!=null&&datos.getData()!=null&&exportacion!=null){Uri uri=datos.getData();String contenido=exportacion;
            ejecutar(()->{try(OutputStream o=getContentResolver().openOutputStream(uri,"wt")){if(o==null)throw new java.io.IOException();o.write(contenido.getBytes(StandardCharsets.UTF_8));}return true;},ok->mensaje(R.string.exportado));}
    }
    @Override protected void onSaveInstanceState(Bundle b){b.putString("semana",semana);b.putString("csv",exportacion);super.onSaveInstanceState(b);}
}
