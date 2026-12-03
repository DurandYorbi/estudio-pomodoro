package pe.edu.udh.estudiopomodoro.controller;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.recyclerview.widget.*;
import java.time.LocalDate;
import java.util.*;
import pe.edu.udh.estudiopomodoro.R;
import pe.edu.udh.estudiopomodoro.model.*;
import pe.edu.udh.estudiopomodoro.model.negocio.*;
import pe.edu.udh.estudiopomodoro.view.SesionAdapter;

public class SesionesActivity extends BaseActivity {
    private SesionAdapter adapter;
    private Spinner ambito,estado;
    private EditText buscar;
    private CheckBox filtrarSemana;
    private String semana;
    private List<Ambito> ambitos=new ArrayList<>();
    @Override protected void onCreate(Bundle b){
        super.onCreate(b);preparar(R.layout.activity_sesiones,true);semana=b==null?Fechas.semanaActual():b.getString("semana",Fechas.semanaActual());
        ambito=findViewById(R.id.spFiltroAmbito);estado=findViewById(R.id.spFiltroEstado);buscar=findViewById(R.id.etBuscar);filtrarSemana=findViewById(R.id.cbFiltrarSemana);
        ArrayAdapter<CharSequence>a=ArrayAdapter.createFromResource(this,R.array.estados_sesion,android.R.layout.simple_spinner_item);a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);estado.setAdapter(a);
        RecyclerView lista=findViewById(R.id.rvSesiones);lista.setLayoutManager(new LinearLayoutManager(this));
        adapter=new SesionAdapter(d->abrirConId(DetalleSesionActivity.class,d.sesion.id),d->abrirConId(TemporizadorActivity.class,d.sesion.id));lista.setAdapter(adapter);
        findViewById(R.id.btnMostrarFiltros).setOnClickListener(v->{View panel=findViewById(R.id.panelFiltros);panel.setVisibility(panel.getVisibility()==View.GONE?View.VISIBLE:View.GONE);});
        findViewById(R.id.btnNuevaSesion).setOnClickListener(v->abrir(PlanificarSesionActivity.class));findViewById(R.id.btnRecargar).setOnClickListener(v->cargar());
        findViewById(R.id.btnSemanaAnterior).setOnClickListener(v->mover(-1));findViewById(R.id.btnSemanaSiguiente).setOnClickListener(v->mover(1));
        findViewById(R.id.btnElegirSemana).setOnClickListener(v->elegir());mostrarSemana();
    }
    @Override protected void onResume(){super.onResume();long elegido=ambito.getSelectedItemPosition()>0&&ambito.getSelectedItemPosition()<=ambitos.size()?ambitos.get(ambito.getSelectedItemPosition()-1).id:0;
        ejecutar(()->repositorio.ambitos(),datos->{ambitos=datos;List<String>nombres=new ArrayList<>();nombres.add(getString(R.string.todos_ambitos));for(Ambito a:datos)nombres.add(a.nombre);
            ArrayAdapter<String>a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,nombres);a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);ambito.setAdapter(a);
            for(int i=0;i<datos.size();i++)if(datos.get(i).id==elegido)ambito.setSelection(i+1);cargar();});
    }
    private void mostrarSemana(){texto(R.id.tvSemana,Fechas.rango(semana));}
    private void mover(int n){semana=LocalDate.parse(semana).plusWeeks(n).toString();filtrarSemana.setChecked(true);mostrarSemana();cargar();}
    private void elegir(){LocalDate d=LocalDate.parse(semana);new DatePickerDialog(this,(p,y,m,dia)->{semana=Fechas.lunes(LocalDate.of(y,m+1,dia)).toString();filtrarSemana.setChecked(true);mostrarSemana();cargar();},d.getYear(),d.getMonthValue()-1,d.getDayOfMonth()).show();}
    private void cargar(){
        long filtro=ambito.getSelectedItemPosition()>0&&ambito.getSelectedItemPosition()<=ambitos.size()?ambitos.get(ambito.getSelectedItemPosition()-1).id:0;
        long desde=filtrarSemana.isChecked()?Fechas.inicioSemana(semana):0,hasta=filtrarSemana.isChecked()?Fechas.finSemana(semana):0;
        String q=ReglasEstudio.clave(buscar.getText().toString()),e=estado.getSelectedItemPosition()==0?"":estado.getSelectedItem().toString();
        ejecutar(()->repositorio.sesiones(filtro,desde,hasta),datos->{List<SesionDetalle> resultado=new ArrayList<>();
            for(SesionDetalle d:datos)if((e.isEmpty()||e.equals(d.sesion.estado))&&(q.isEmpty()||ReglasEstudio.clave(d.tituloTarea+" "+d.nombreAmbito).contains(q)))resultado.add(d);
            adapter.setDatos(resultado);TextView t=findViewById(R.id.tvEstado);t.setText(R.string.vacio_sesiones);t.setVisibility(resultado.isEmpty()?View.VISIBLE:View.GONE);
        });
    }
    @Override protected void onSaveInstanceState(Bundle b){b.putString("semana",semana);super.onSaveInstanceState(b);}
}
