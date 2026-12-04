package pe.edu.udh.estudiopomodoro.controller;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.*;
import java.util.*;
import pe.edu.udh.estudiopomodoro.R;
import pe.edu.udh.estudiopomodoro.model.*;
import pe.edu.udh.estudiopomodoro.view.TareaAdapter;

public class TareasActivity extends BaseActivity {
    private TareaAdapter adapter;
    private Spinner filtro;
    private List<Ambito> ambitos=new ArrayList<>();
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);preparar(R.layout.activity_tareas,true);filtro=findViewById(R.id.spFiltroAmbito);
        RecyclerView lista=findViewById(R.id.rvTareas);lista.setLayoutManager(new LinearLayoutManager(this));adapter=new TareaAdapter(this::opciones);lista.setAdapter(adapter);
        findViewById(R.id.btnAmbitos).setOnClickListener(v->abrir(AmbitosActivity.class));
        findViewById(R.id.btnNuevaTarea).setOnClickListener(v->abrir(FormularioTareaActivity.class));
        findViewById(R.id.btnRecargar).setOnClickListener(v->cargar());
    }
    @Override protected void onResume(){super.onResume();long seleccionado=filtro.getSelectedItemPosition()>0&&filtro.getSelectedItemPosition()<=ambitos.size()?ambitos.get(filtro.getSelectedItemPosition()-1).id:0;
        ejecutar(()->repositorio.ambitos(),lista->{ambitos=lista;List<String> opciones=new ArrayList<>();opciones.add(getString(R.string.todos_ambitos));for(Ambito a:lista)opciones.add(a.nombre);
            ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,opciones);a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);filtro.setAdapter(a);
            for(int i=0;i<lista.size();i++)if(lista.get(i).id==seleccionado)filtro.setSelection(i+1);cargar();});
    }
    private void cargar(){long ambito=filtro.getSelectedItemPosition()>0&&filtro.getSelectedItemPosition()<=ambitos.size()?ambitos.get(filtro.getSelectedItemPosition()-1).id:0;
        ejecutar(()->repositorio.tareas(ambito),lista->{int estado=((Spinner)findViewById(R.id.spEstadoTarea)).getSelectedItemPosition();
            List<TareaDetalle> visibles=new ArrayList<>();for(TareaDetalle d:lista)if(estado==0||(estado==2)==d.tarea.completada)visibles.add(d);
            adapter.setDatos(visibles);TextView t=findViewById(R.id.tvEstado);t.setText(R.string.vacio_tareas);t.setVisibility(visibles.isEmpty()?View.VISIBLE:View.GONE);});
    }
    private void opciones(TareaDetalle d){new AlertDialog.Builder(this).setTitle(d.tarea.titulo).setItems(new String[]{getString(R.string.editar),getString(d.tarea.completada?R.string.reabrir_tarea:R.string.completar_tarea),getString(R.string.eliminar)},(dialog,p)->{
        if(p==0)abrirConId(FormularioTareaActivity.class,d.tarea.id);
        else if(p==1)new AlertDialog.Builder(this).setMessage(d.tarea.completada?R.string.confirmar_reabrir_tarea:R.string.confirmar_completar_tarea)
                .setNegativeButton(R.string.no,null).setPositiveButton(R.string.si,(x,y)->ejecutar(()->{repositorio.cambiarTarea(d.tarea.id);return true;},ok->cargar())).show();
        else new AlertDialog.Builder(this).setMessage(R.string.confirmar_tarea).setNegativeButton(R.string.no,null)
                .setPositiveButton(R.string.eliminar,(x,y)->ejecutar(()->{repositorio.eliminarTarea(d.tarea.id);return true;},ok->cargar())).show();
    }).show();}
}
