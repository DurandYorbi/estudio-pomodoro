package pe.edu.udh.estudiopomodoro.controller;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.*;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import java.util.Locale;
import pe.edu.udh.estudiopomodoro.R;
import pe.edu.udh.estudiopomodoro.model.*;
import pe.edu.udh.estudiopomodoro.model.negocio.*;
import pe.edu.udh.estudiopomodoro.service.TemporizadorService;

public class TemporizadorActivity extends BaseActivity {
    private long id;
    private Sesion sesion;
    private boolean visible;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable refrescar=new Runnable(){@Override public void run(){if(!visible)return;if(!trabajando)cargar();handler.postDelayed(this,1000);}};
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);preparar(R.layout.activity_temporizador,true);id=getIntent().getLongExtra("id",0);
        findViewById(R.id.btnAccionTimer).setOnClickListener(v->{if(sesion==null)return;
            String accion=LogicaTemporizador.corriendo(sesion)?"pausar":sesion.estado.equals("Completada")?"descansar":"iniciar";accion(accion);});
        findViewById(R.id.btnCancelarTimer).setOnClickListener(v->new AlertDialog.Builder(this).setTitle(R.string.cancelar_sesion).setMessage(R.string.confirmar_cancelar)
                .setNegativeButton(R.string.no,null).setPositiveButton(R.string.si,(d,w)->accion("cancelar")).show());
    }
    @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);id=intent.getLongExtra("id",0);sesion=null;if(visible)cargar();}
    @Override protected void onResume(){super.onResume();visible=true;handler.post(refrescar);}
    @Override protected void onPause(){visible=false;handler.removeCallbacks(refrescar);super.onPause();}
    private void cargar(){ejecutar(()->repositorio.detalle(id),this::mostrar);}
    private void accion(String accion){
        ejecutar(()->repositorio.accionTemporizador(id,accion),d->{mostrar(d);
            if(ReglasEstudio.ocupada(d.sesion)){
                if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED
                        &&!getPreferences(MODE_PRIVATE).getBoolean("notificaciones_solicitadas",false)){
                    getPreferences(MODE_PRIVATE).edit().putBoolean("notificaciones_solicitadas",true).apply();requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},101);
                }
                try{ContextCompat.startForegroundService(this,new Intent(this,TemporizadorService.class).putExtra("id",id));}
                catch(RuntimeException e){ejecutar(()->repositorio.accionTemporizador(id,"pausar"),this::mostrar);mensaje(R.string.error_servicio);}
            }else stopService(new Intent(this,TemporizadorService.class));
        });
    }
    private void mostrar(SesionDetalle d){
        sesion=d.sesion;texto(R.id.tvTareaTimer,d.tituloTarea);texto(R.id.tvFaseTimer,getString(R.string.fase_estado,sesion.fase,sesion.estado.equals("Completada")?sesion.estadoDescanso:sesion.estado));
        long ms=LogicaTemporizador.restanteVisible(sesion,SystemClock.elapsedRealtime()),seg=(ms+999)/1000;
        ((pe.edu.udh.estudiopomodoro.view.AnilloTemporizador)findViewById(R.id.anilloTimer)).mostrar(ms,(sesion.fase.equals("Estudio")?sesion.trabajoMin:sesion.fase.equals("Descanso largo")?sesion.largoMin:sesion.cortoMin)*60000L);
        texto(R.id.tvTiempo,String.format(Locale.ROOT,"%02d:%02d",seg/60,seg%60));texto(R.id.tvEfectivoTimer,getString(R.string.minutos_efectivos,minutos(sesion.efectivoMs)));
        boolean disponible=sesion.estado.equals("Planificada")||sesion.estado.equals("En curso")||sesion.estado.equals("Pausada")||
                (sesion.estado.equals("Completada")&&(sesion.estadoDescanso.equals("Pendiente")||sesion.estadoDescanso.equals("Pausado")||sesion.estadoDescanso.equals("En curso")));
        Button boton=findViewById(R.id.btnAccionTimer);boton.setEnabled(disponible);
        boton.setText(LogicaTemporizador.corriendo(sesion)?R.string.pausar:sesion.estado.equals("Completada")?R.string.iniciar_descanso:R.string.iniciar_reanudar);
        findViewById(R.id.btnCancelarTimer).setEnabled(disponible);
        texto(R.id.tvAyudaTimer,disponible?getString(sesion.estado.equals("Completada")?R.string.descanso_pendiente:R.string.timer_ayuda):getString(R.string.timer_terminado));
    }
}
