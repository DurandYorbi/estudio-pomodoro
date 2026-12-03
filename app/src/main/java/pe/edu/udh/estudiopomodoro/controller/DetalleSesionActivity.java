package pe.edu.udh.estudiopomodoro.controller;

import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import pe.edu.udh.estudiopomodoro.R;
import pe.edu.udh.estudiopomodoro.model.SesionDetalle;
import pe.edu.udh.estudiopomodoro.model.negocio.*;

public class DetalleSesionActivity extends BaseActivity {
    private long id;
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);preparar(R.layout.activity_detalle_sesion,true);id=getIntent().getLongExtra("id",0);
        findViewById(R.id.btnTimer).setOnClickListener(v->abrirConId(TemporizadorActivity.class,id));
        findViewById(R.id.btnEditarSesion).setOnClickListener(v->abrirConId(PlanificarSesionActivity.class,id));
        findViewById(R.id.btnEliminarSesion).setOnClickListener(v->new AlertDialog.Builder(this).setTitle(R.string.eliminar).setMessage(R.string.confirmar_sesion)
                .setNegativeButton(R.string.no,null).setPositiveButton(R.string.eliminar,(d,w)->ejecutar(()->{repositorio.eliminarSesion(id);return true;},ok->{mensaje(R.string.eliminado);finish();})).show());
        findViewById(R.id.btnVolverDetalle).setOnClickListener(v->finish());
    }
    @Override protected void onResume(){super.onResume();ejecutar(()->repositorio.detalle(id),this::mostrar);}
    private void mostrar(SesionDetalle d){
        texto(R.id.tvDetalleTarea,d.tituloTarea);texto(R.id.tvDetalleAmbito,d.nombreAmbito);texto(R.id.tvDetalleDescripcion,d.descripcionTarea);
        texto(R.id.tvDetalleFecha,Fechas.fecha(d.sesion.inicioProgramado));texto(R.id.tvDetalleHora,Fechas.hora(d.sesion.inicioProgramado));
        texto(R.id.tvDetalleDuracion,getString(R.string.duracion_minutos,d.sesion.trabajoMin));texto(R.id.tvDetalleEstado,d.sesion.estado);
        texto(R.id.tvDetalleEfectivo,getString(R.string.minutos_efectivos,minutos(d.sesion.efectivoMs)));
        texto(R.id.tvDetalleDescanso,getString(R.string.detalle_descansos,d.sesion.cortoMin,d.sesion.largoMin,d.sesion.cadaLargo,d.sesion.estadoDescanso));
        findViewById(R.id.btnEditarSesion).setEnabled(d.sesion.estado.equals("Planificada"));
        findViewById(R.id.btnEliminarSesion).setEnabled(!ReglasEstudio.ocupada(d.sesion));
    }
}
