package pe.edu.udh.estudiopomodoro.controller;

import android.os.Bundle;
import android.view.View;
import pe.edu.udh.estudiopomodoro.R;
import pe.edu.udh.estudiopomodoro.model.*;
import pe.edu.udh.estudiopomodoro.model.negocio.ReporteSemanal;
import java.util.List;
import pe.edu.udh.estudiopomodoro.model.negocio.Fechas;

public class MainActivity extends BaseActivity {
    private long activa;
    private static class DatosInicio { SesionDetalle activa; ReporteSemanal reporte; List<TareaDetalle> tareas; }
    @Override protected void onCreate(Bundle estado) {
        super.onCreate(estado);preparar(R.layout.activity_main,false);
        findViewById(R.id.btnTareas).setOnClickListener(v->abrir(TareasActivity.class));
        findViewById(R.id.btnPlanificarSesion).setOnClickListener(v->abrir(PlanificarSesionActivity.class));
        findViewById(R.id.btnMetas).setOnClickListener(v->abrir(MetasActivity.class));
        findViewById(R.id.btnContinuar).setOnClickListener(v->abrirConId(TemporizadorActivity.class,activa));
        destinoPendiente();
    }
    @Override protected void onResume() {
        super.onResume();
        texto(R.id.tvFechaInicio,java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("EEEE, d MMMM",new java.util.Locale("es","PE"))));
        ejecutar(()->{DatosInicio d=new DatosInicio();d.activa=repositorio.ocupada();d.reporte=repositorio.reporte(Fechas.semanaActual(),0);d.tareas=repositorio.tareasPendientes();return d;},datos->{
            SesionDetalle d=datos.activa;
            activa=d==null?0:d.sesion.id;
            findViewById(R.id.btnContinuar).setVisibility(d==null?View.GONE:View.VISIBLE);
            texto(R.id.tvResumenInicio,d==null?getString(R.string.inicio_sin_activa):getString(R.string.inicio_activa,d.tituloTarea,d.sesion.estado));
            ReporteSemanal r=datos.reporte;
            int meta=0;long efectivo=0;
            for(ReporteSemanal.FilaAmbito f:r.ambitos)if(f.metaMin>0){meta+=f.metaMin;efectivo+=f.efectivoMs;}
            texto(R.id.tvAvanceInicio,meta==0?getString(R.string.sin_meta_inicio,minutos(r.efectivoMs)):getString(R.string.avance_inicio,minutos(efectivo),meta,r.completadas));
            ((android.widget.ProgressBar)findViewById(R.id.avanceInicio)).setProgress(meta==0?0:(int)Math.min(100,efectivo*100/(meta*60000L)));
            android.widget.LinearLayout lista=findViewById(R.id.listaPendientes);lista.removeAllViews();
            List<TareaDetalle> tareas=datos.tareas;
            if(tareas.isEmpty()){android.widget.TextView vacio=new android.widget.TextView(this);vacio.setText(R.string.sin_pendientes);vacio.setPadding(0,12,0,24);lista.addView(vacio);}
            for(int i=0;i<Math.min(3,tareas.size());i++){
                TareaDetalle t=tareas.get(i);
                View fila=getLayoutInflater().inflate(R.layout.item_tarea,lista,false);
                ((android.widget.TextView)fila.findViewById(R.id.tvTituloTarea)).setText(t.tarea.titulo);
                ((android.widget.TextView)fila.findViewById(R.id.tvDatosTarea)).setText(t.nombreAmbito);
                fila.setOnClickListener(v->abrirConId(FormularioTareaActivity.class,t.tarea.id));lista.addView(fila);
            }
        });
    }
    @Override protected void onNewIntent(android.content.Intent intent){super.onNewIntent(intent);setIntent(intent);destinoPendiente();}
    private void destinoPendiente(){String d=getIntent().getStringExtra("destino");getIntent().removeExtra("destino");if("TareasActivity".equals(d))abrir(TareasActivity.class);else if("ResumenActivity".equals(d))abrir(ResumenActivity.class);else if("ConfiguracionActivity".equals(d))abrir(ConfiguracionActivity.class);}
}
