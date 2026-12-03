package pe.edu.udh.estudiopomodoro.controller;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import pe.edu.udh.estudiopomodoro.R;
import pe.edu.udh.estudiopomodoro.model.Configuracion;

public class ConfiguracionActivity extends BaseActivity {
    private EditText trabajo,corto,largo,ciclos;
    private CheckBox sonido,vibracion;
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);preparar(R.layout.activity_configuracion,true);
        trabajo=findViewById(R.id.etTrabajo);corto=findViewById(R.id.etCorto);largo=findViewById(R.id.etLargo);ciclos=findViewById(R.id.etCiclos);
        sonido=findViewById(R.id.cbSonido);vibracion=findViewById(R.id.cbVibracion);
        findViewById(R.id.btnGuardarConfiguracion).setOnClickListener(v->guardar());
        findViewById(R.id.btnEjemplos).setOnClickListener(v->new AlertDialog.Builder(this).setTitle(R.string.datos_ejemplo).setMessage(R.string.confirmar_ejemplos)
                .setNegativeButton(R.string.no,null).setPositiveButton(R.string.cargar_ejemplos,(d,w)->ejecutar(()->{repositorio.cargarEjemplos();return true;},ok->mensaje(R.string.ejemplos_cargados))).show());
        if(b==null)ejecutar(()->repositorio.configuracion(),c->{trabajo.setText(String.valueOf(c.trabajoMin));corto.setText(String.valueOf(c.cortoMin));largo.setText(String.valueOf(c.largoMin));ciclos.setText(String.valueOf(c.cadaLargo));sonido.setChecked(c.sonido);vibracion.setChecked(c.vibracion);});
    }
    private void guardar(){
        Configuracion c=new Configuracion();c.trabajoMin=numero(trabajo);c.cortoMin=numero(corto);c.largoMin=numero(largo);c.cadaLargo=numero(ciclos);c.sonido=sonido.isChecked();c.vibracion=vibracion.isChecked();
        ejecutar(()->{repositorio.guardarConfiguracion(c);return true;},ok->mensaje(R.string.config_guardada));
    }
}
