package pe.edu.udh.estudiopomodoro.service;

import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.os.*;
import androidx.core.app.NotificationCompat;
import java.util.Locale;
import pe.edu.udh.estudiopomodoro.R;
import pe.edu.udh.estudiopomodoro.controller.TemporizadorActivity;
import pe.edu.udh.estudiopomodoro.model.*;
import pe.edu.udh.estudiopomodoro.model.negocio.*;

public class TemporizadorService extends Service {
    private Repositorio repositorio;
    private long id;
    private boolean destruido,pendiente,cierreNormal;
    private PowerManager.WakeLock bloqueo;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Runnable tic=new Runnable(){@Override public void run(){actualizar();}};
    @Override public void onCreate(){
        super.onCreate();repositorio=Repositorio.getInstance(this);
        NotificationManager nm=getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("temporizador",getString(R.string.canal_timer),NotificationManager.IMPORTANCE_LOW));
        bloqueo=((PowerManager)getSystemService(POWER_SERVICE)).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"EstudioPomodoro:sesion");
        bloqueo.setReferenceCounted(false);
    }
    @Override public int onStartCommand(Intent intent,int flags,int startId){
        if(intent!=null)id=intent.getLongExtra("id",id);
        Notification n=notificacion(getString(R.string.cargando),false);
        if(Build.VERSION.SDK_INT>=34)startForeground(21,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);else startForeground(21,n);
        if(intent!=null&&"alternar".equals(intent.getAction())){
            repositorio.io.execute(()->{try{SesionDetalle d=repositorio.detalle(id);
                String accion=LogicaTemporizador.corriendo(d.sesion)?"pausar":d.sesion.estado.equals("Completada")?"descansar":"iniciar";
                repositorio.accionTemporizador(id,accion);
            }catch(Exception e){android.util.Log.e("EstudioPomodoro","Accion de notificacion",e);}});
        }
        handler.removeCallbacks(tic);handler.post(tic);return START_NOT_STICKY;
    }
    private PendingIntent abrir(){Intent i=new Intent(this,TemporizadorActivity.class).putExtra("id",id).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return PendingIntent.getActivity(this,(int)id,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
    private Notification notificacion(String texto,boolean corriendo){
        Intent accion=new Intent(this,TemporizadorService.class).setAction("alternar").putExtra("id",id);
        return new NotificationCompat.Builder(this,"temporizador").setSmallIcon(R.drawable.ic_pomodoro).setContentTitle(getString(R.string.app_name))
                .setContentText(texto).setContentIntent(abrir()).setOngoing(true).setOnlyAlertOnce(true)
                .addAction(0,getString(corriendo?R.string.pausar:R.string.iniciar_reanudar),PendingIntent.getService(this,(int)id,accion,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE)).build();
    }
    private void actualizar(){
        if(destruido||pendiente)return;pendiente=true;
        repositorio.io.execute(()->{
            try{SesionDetalle antes=repositorio.detalle(id);SesionDetalle d=repositorio.tick(id);Configuracion c=repositorio.configuracion();
                boolean finalTrabajo=antes.sesion.estado.equals("En curso")&&d.sesion.estado.equals("Completada");
                boolean finalDescanso=antes.sesion.estadoDescanso.equals("En curso")&&d.sesion.estadoDescanso.equals("Finalizado");
                handler.post(()->{
                    pendiente=false;if(destruido)return;
                    if(finalTrabajo||finalDescanso)avisar(d,c,finalTrabajo);
                    if(!ReglasEstudio.ocupada(d.sesion)){cierreNormal=true;stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();return;}
                    boolean corriendo=LogicaTemporizador.corriendo(d.sesion);
                    if(corriendo&&!bloqueo.isHeld())bloqueo.acquire(6*60*60*1000L);else if(!corriendo&&bloqueo.isHeld())bloqueo.release();
                    long segundos=(d.sesion.restanteMs+999)/1000;
                    String estado=d.sesion.estado.equals("Completada")?d.sesion.estadoDescanso:d.sesion.estado;
                    String contenido=d.tituloTarea+" · "+d.sesion.fase+" · "+String.format(Locale.ROOT,"%02d:%02d",segundos/60,segundos%60)+" · "+estado;
                    getSystemService(NotificationManager.class).notify(21,notificacion(contenido,corriendo));handler.postDelayed(tic,1000);
                });
            }catch(Exception e){android.util.Log.e("EstudioPomodoro","Temporizador detenido",e);handler.post(()->{pendiente=false;stopSelf();});}
        });
    }
    private void avisar(SesionDetalle d,Configuracion c,boolean trabajo){
        String canal="avisos_"+(c.sonido?"s":"m")+(c.vibracion?"v":"n");NotificationManager nm=getSystemService(NotificationManager.class);
        NotificationChannel ch=new NotificationChannel(canal,getString(R.string.canal_avisos),NotificationManager.IMPORTANCE_HIGH);
        ch.enableVibration(c.vibracion);if(!c.sonido)ch.setSound(null,null);nm.createNotificationChannel(ch);
        Notification aviso=new NotificationCompat.Builder(this,canal).setSmallIcon(R.drawable.ic_pomodoro).setContentTitle(getString(trabajo?R.string.aviso_trabajo:R.string.aviso_descanso))
                .setContentText(d.tituloTarea).setContentIntent(abrir()).setAutoCancel(true).build();
        nm.notify(22,aviso);
    }
    @Override public void onDestroy(){
        destruido=true;handler.removeCallbacks(tic);if(bloqueo!=null&&bloqueo.isHeld())bloqueo.release();
        long actual=id;if(!cierreNormal)repositorio.io.execute(()->{try{SesionDetalle d=repositorio.detalle(actual);if(LogicaTemporizador.corriendo(d.sesion))repositorio.accionTemporizador(actual,"pausar");}catch(Exception e){android.util.Log.e("EstudioPomodoro","Cierre del servicio",e);}});
        super.onDestroy();
    }
    @Override public IBinder onBind(Intent intent){return null;}
}
