package pe.edu.udh.estudiopomodoro.controller;

import android.os.Bundle;
import android.widget.*;
import java.util.*;
import pe.edu.udh.estudiopomodoro.R;
import pe.edu.udh.estudiopomodoro.model.*;

public class FormularioTareaActivity extends BaseActivity {
    private EditText titulo,descripcion;
    private Spinner ambito;
    private List<Ambito> lista=new ArrayList<>();
    private long id;
    private boolean primeraEntrada=true;
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);preparar(R.layout.activity_formulario_tarea,true);id=getIntent().getLongExtra("id",0);
        titulo=findViewById(R.id.etTituloTarea);descripcion=findViewById(R.id.etDescripcionTarea);ambito=findViewById(R.id.spAmbito);
        findViewById(R.id.btnGuardarTarea).setOnClickListener(v->guardar());findViewById(R.id.btnVolverTarea).setOnClickListener(v->finish());
        cargarOpciones(b);
    }
    @Override protected void onResume(){
        super.onResume();if(primeraEntrada){primeraEntrada=false;return;}
        Bundle b=new Bundle();int p=ambito.getSelectedItemPosition();
        if(p>0&&p<=lista.size())b.putLong("ambito",lista.get(p-1).id);
        cargarOpciones(b);
    }
    private void cargarOpciones(Bundle b){
        ejecutar(()->repositorio.activos(),datos->{lista=datos;List<String> nombres=new ArrayList<>();nombres.add(getString(R.string.seleccionar_ambito));for(Ambito a:datos)nombres.add(a.nombre);
            ArrayAdapter<String>a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,nombres);a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);ambito.setAdapter(a);
            if(datos.isEmpty())texto(R.id.tvEstado,getString(R.string.sin_ambitos_activos));
            if(b!=null)seleccionar(b.getLong("ambito",0));
            else if(id!=0)ejecutar(()->repositorio.tarea(id),t->{titulo.setText(t.titulo);descripcion.setText(t.descripcion);seleccionar(t.ambitoId);});
        });
    }
    private void seleccionar(long elegido){for(int i=0;i<lista.size();i++)if(lista.get(i).id==elegido)ambito.setSelection(i+1);}
    @Override protected void onSaveInstanceState(Bundle b){int p=ambito.getSelectedItemPosition();if(p>0&&p<=lista.size())b.putLong("ambito",lista.get(p-1).id);super.onSaveInstanceState(b);}
    private void guardar(){if(vacio(titulo))return;int p=ambito.getSelectedItemPosition();if(p<=0||p>lista.size()){mensaje(R.string.regla_ambito);return;}
        Tarea t=new Tarea();t.id=id;t.ambitoId=lista.get(p-1).id;t.titulo=titulo.getText().toString();t.descripcion=descripcion.getText().toString();
        ejecutar(()->repositorio.guardarTarea(t),ok->{mensaje(R.string.guardado);finish();});
    }
}
