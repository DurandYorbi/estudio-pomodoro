package pe.edu.udh.estudiopomodoro.view;

import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.*;
import pe.edu.udh.estudiopomodoro.R;
import pe.edu.udh.estudiopomodoro.model.SesionDetalle;
import pe.edu.udh.estudiopomodoro.model.negocio.Fechas;

public class SesionAdapter extends RecyclerView.Adapter<SesionAdapter.Fila> {
    private final List<SesionDetalle> datos=new ArrayList<>();
    public interface Click {void elegir(SesionDetalle d);}
    private final Click detalle,timer;
    public SesionAdapter(Click detalle,Click timer){this.detalle=detalle;this.timer=timer;}
    public void setDatos(List<SesionDetalle> lista){datos.clear();datos.addAll(lista);notifyDataSetChanged();}
    @NonNull @Override public Fila onCreateViewHolder(@NonNull ViewGroup p,int t){return new Fila(LayoutInflater.from(p.getContext()).inflate(R.layout.item_sesion,p,false));}
    @Override public void onBindViewHolder(@NonNull Fila h,int p){SesionDetalle d=datos.get(p);h.tarea.setText(d.tituloTarea);h.ambito.setText(d.nombreAmbito);
        h.fecha.setText(h.itemView.getContext().getString(R.string.lista_sesion,Fechas.fecha(d.sesion.inicioProgramado),Fechas.hora(d.sesion.inicioProgramado),d.sesion.estado));
        h.duracion.setText(h.itemView.getContext().getString(R.string.lista_duracion,d.sesion.trabajoMin,String.format(Locale.getDefault(),"%.2f",d.sesion.efectivoMs/60000.0)));
        h.itemView.setOnClickListener(v->detalle.elegir(d));h.timer.setOnClickListener(v->timer.elegir(d));}
    @Override public int getItemCount(){return datos.size();}
    public static class Fila extends RecyclerView.ViewHolder {TextView tarea,ambito,fecha,duracion;Button timer;
        public Fila(View v){super(v);tarea=v.findViewById(R.id.tvTareaItem);ambito=v.findViewById(R.id.tvAmbitoItem);fecha=v.findViewById(R.id.tvFechaItem);duracion=v.findViewById(R.id.tvDuracionItem);timer=v.findViewById(R.id.btnFilaTimer);}}
}
