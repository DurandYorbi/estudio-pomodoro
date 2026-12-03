package pe.edu.udh.estudiopomodoro.controller;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.*;
import java.time.*;
import java.util.*;
import pe.edu.udh.estudiopomodoro.R;
import pe.edu.udh.estudiopomodoro.model.*;
import pe.edu.udh.estudiopomodoro.model.negocio.*;

public class PlanificarSesionActivity extends BaseActivity {
    private Spinner tarea;
    private EditText fecha,hora;
    private CheckBox descanso;
    private List<TareaDetalle> lista=new ArrayList<>();
    private long id;
    private boolean primeraEntrada=true;
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);preparar(R.layout.activity_planificar_sesion,true);id=getIntent().getLongExtra("id",0);
        tarea=findViewById(R.id.spTarea);fecha=findViewById(R.id.etFecha);hora=findViewById(R.id.etHora);descanso=findViewById(R.id.cbDescanso);
        long inicial=System.currentTimeMillis()+300000;fecha.setText(Fechas.fecha(inicial));hora.setText(Fechas.hora(inicial));
        fecha.setOnClickListener(v->{LocalDate d=LocalDate.now();try{d=Instant.ofEpochMilli(Fechas.combinar(fecha.getText().toString(),"00:00")).atZone(ZoneId.systemDefault()).toLocalDate();}catch(Exception e){}
            new DatePickerDialog(this,(picker,y,m,dia)->fecha.setText(String.format(Locale.ROOT,"%02d/%02d/%04d",dia,m+1,y)),d.getYear(),d.getMonthValue()-1,d.getDayOfMonth()).show();});
        hora.setOnClickListener(v->{LocalTime h=LocalTime.now();new TimePickerDialog(this,(picker,hh,mm)->hora.setText(String.format(Locale.ROOT,"%02d:%02d",hh,mm)),h.getHour(),h.getMinute(),true).show();});
        findViewById(R.id.btnGuardarSesion).setOnClickListener(v->guardar());findViewById(R.id.btnVolverSesion).setOnClickListener(v->finish());
        cargarOpciones(b);
    }
    @Override protected void onResume(){
        super.onResume();if(primeraEntrada){primeraEntrada=false;return;}
        Bundle b=new Bundle();int p=tarea.getSelectedItemPosition();
        if(p>0&&p<=lista.size())b.putLong("tarea",lista.get(p-1).tarea.id);
        cargarOpciones(b);
    }
    private void cargarOpciones(Bundle b){
        ejecutar(()->repositorio.tareasPendientes(),datos->{lista=datos;List<String> nombres=new ArrayList<>();nombres.add(getString(R.string.seleccionar_tarea));for(TareaDetalle t:datos)nombres.add(t.tarea.titulo+" · "+t.nombreAmbito);
            ArrayAdapter<String>a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,nombres);a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);tarea.setAdapter(a);
            if(datos.isEmpty())texto(R.id.tvEstado,getString(R.string.sin_tareas));
            if(b!=null)seleccionar(b.getLong("tarea",0));
            if(id!=0)ejecutar(()->repositorio.detalle(id),d->{
                if(!d.sesion.estado.equals("Planificada")){mensaje(R.string.regla_solo_planificada);finish();return;}
                texto(R.id.tvConfiguracionSesion,getString(R.string.config_copiada,d.sesion.trabajoMin,d.sesion.cortoMin,d.sesion.largoMin,d.sesion.cadaLargo));
                if(b==null){seleccionar(d.sesion.tareaId);fecha.setText(Fechas.fecha(d.sesion.inicioProgramado));hora.setText(Fechas.hora(d.sesion.inicioProgramado));descanso.setChecked(d.sesion.usarDescanso);}
            });else ejecutar(()->repositorio.configuracion(),c->texto(R.id.tvConfiguracionSesion,getString(R.string.config_copiada,c.trabajoMin,c.cortoMin,c.largoMin,c.cadaLargo)));
        });
    }
    private void seleccionar(long elegido){for(int i=0;i<lista.size();i++)if(lista.get(i).tarea.id==elegido)tarea.setSelection(i+1);}
    @Override protected void onSaveInstanceState(Bundle b){int p=tarea.getSelectedItemPosition();if(p>0&&p<=lista.size())b.putLong("tarea",lista.get(p-1).tarea.id);super.onSaveInstanceState(b);}
    private void guardar(){int p=tarea.getSelectedItemPosition();if(p<=0||p>lista.size()){mensaje(R.string.regla_tarea);return;}
        long tareaId=lista.get(p-1).tarea.id;long inicio;
        try{inicio=Fechas.combinar(fecha.getText().toString(),hora.getText().toString());}catch(ReglaException e){mostrarError(e);return;}
        ejecutar(()->repositorio.guardarSesion(id,tareaId,inicio,descanso.isChecked()),ok->{mensaje(R.string.guardado);finish();});
    }
}
