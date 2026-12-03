package pe.edu.udh.estudiopomodoro.controller;

import android.os.Bundle;
import android.view.View;
import pe.edu.udh.estudiopomodoro.R;
import pe.edu.udh.estudiopomodoro.model.SesionDetalle;
import pe.edu.udh.estudiopomodoro.model.negocio.Fechas;

public class MainActivity extends BaseActivity {
    private long activa;
    @Override protected void onCreate(Bundle estado) {
        super.onCreate(estado);preparar(R.layout.activity_main,false);
        findViewById(R.id.btnRegistrarAmbito).setOnClickListener(v->abrir(AmbitosActivity.class));
        findViewById(R.id.btnTareas).setOnClickListener(v->abrir(TareasActivity.class));
        findViewById(R.id.btnPlanificarSesion).setOnClickListener(v->abrir(PlanificarSesionActivity.class));
        findViewById(R.id.btnVerSesiones).setOnClickListener(v->abrir(SesionesActivity.class));
        findViewById(R.id.btnMetas).setOnClickListener(v->abrir(MetasActivity.class));
        findViewById(R.id.btnResumen).setOnClickListener(v->abrir(ResumenActivity.class));
        findViewById(R.id.btnConfiguracion).setOnClickListener(v->abrir(ConfiguracionActivity.class));
        findViewById(R.id.btnContinuar).setOnClickListener(v->abrirConId(TemporizadorActivity.class,activa));
    }
    @Override protected void onResume() {
        super.onResume();
        ejecutar(()->repositorio.ocupada(),d->{
            activa=d==null?0:d.sesion.id;
            findViewById(R.id.btnContinuar).setVisibility(d==null?View.GONE:View.VISIBLE);
            texto(R.id.tvResumenInicio,d==null?getString(R.string.inicio_sin_activa):getString(R.string.inicio_activa,d.tituloTarea,d.sesion.estado));
        });
    }
}
