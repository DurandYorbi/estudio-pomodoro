package pe.edu.udh.estudiopomodoro.controller;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.widget.SwitchCompat;
import pe.edu.udh.estudiopomodoro.R;
import pe.edu.udh.estudiopomodoro.model.Ambito;

public class RegistroAmbitoActivity extends BaseActivity {
    private EditText nombre,descripcion;
    private Spinner tipo;
    private SwitchCompat activo;
    private long id;
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);preparar(R.layout.activity_registro_ambito,true);id=getIntent().getLongExtra("id",0);
        nombre=findViewById(R.id.etNombre);descripcion=findViewById(R.id.etDescripcion);tipo=findViewById(R.id.spTipo);activo=findViewById(R.id.swActivo);
        ArrayAdapter<CharSequence> a=ArrayAdapter.createFromResource(this,R.array.tipos_ambito,android.R.layout.simple_spinner_item);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);tipo.setAdapter(a);
        findViewById(R.id.btnGuardarAmbito).setOnClickListener(v->guardar());findViewById(R.id.btnVolverAmbito).setOnClickListener(v->finish());
        if(id!=0&&b==null)ejecutar(()->repositorio.ambito(id),dato->{nombre.setText(dato.nombre);descripcion.setText(dato.descripcion);tipo.setSelection(dato.tipo.equals("Asignatura")?1:2);activo.setChecked(dato.activo);});
    }
    private void guardar(){
        if(vacio(nombre))return;
        Ambito a=new Ambito();a.id=id;a.nombre=nombre.getText().toString();a.descripcion=descripcion.getText().toString();
        a.tipo=tipo.getSelectedItemPosition()==0?"":tipo.getSelectedItem().toString();a.activo=activo.isChecked();
        ejecutar(()->repositorio.guardarAmbito(a),ok->{mensaje(R.string.guardado);finish();});
    }
}
