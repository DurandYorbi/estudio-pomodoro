package pe.edu.udh.estudiopomodoro.controller;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.*;
import pe.edu.udh.estudiopomodoro.R;
import pe.edu.udh.estudiopomodoro.model.Ambito;
import pe.edu.udh.estudiopomodoro.view.AmbitoAdapter;

public class AmbitosActivity extends BaseActivity {
    private AmbitoAdapter adapter;
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);preparar(R.layout.activity_ambitos,true);
        RecyclerView lista=findViewById(R.id.rvAmbitos);lista.setLayoutManager(new LinearLayoutManager(this));
        adapter=new AmbitoAdapter(this::opciones);lista.setAdapter(adapter);
        findViewById(R.id.btnNuevoAmbito).setOnClickListener(v->abrir(RegistroAmbitoActivity.class));
        findViewById(R.id.btnRecargar).setOnClickListener(v->cargar());
    }
    @Override protected void onResume(){super.onResume();cargar();}
    private void cargar(){ejecutar(()->repositorio.ambitos(),lista->{
        adapter.setDatos(lista);TextView t=findViewById(R.id.tvEstado);t.setText(R.string.vacio_ambitos);t.setVisibility(lista.isEmpty()?View.VISIBLE:View.GONE);
    });}
    private void opciones(Ambito a){new AlertDialog.Builder(this).setTitle(a.nombre).setItems(new String[]{getString(R.string.editar),getString(a.activo?R.string.archivar:R.string.reactivar),getString(R.string.eliminar)},(d,p)->{
        if(p==0)abrirConId(RegistroAmbitoActivity.class,a.id);
        else if(p==1)new AlertDialog.Builder(this).setMessage(a.activo?R.string.confirmar_archivar:R.string.confirmar_reactivar)
                .setNegativeButton(R.string.no,null).setPositiveButton(R.string.si,(x,y)->ejecutar(()->{a.activo=!a.activo;return repositorio.guardarAmbito(a);},ok->cargar())).show();
        else new AlertDialog.Builder(this).setTitle(R.string.eliminar).setMessage(R.string.confirmar_ambito)
                .setNegativeButton(R.string.no,null).setPositiveButton(R.string.eliminar,(x,y)->ejecutar(()->{repositorio.eliminarAmbito(a.id);return true;},ok->cargar())).show();
    }).show();}
}
