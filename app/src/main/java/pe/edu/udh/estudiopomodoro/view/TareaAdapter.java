package pe.edu.udh.estudiopomodoro.view;

import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.*;
import pe.edu.udh.estudiopomodoro.R;
import pe.edu.udh.estudiopomodoro.model.TareaDetalle;

public class TareaAdapter extends RecyclerView.Adapter<TareaAdapter.Fila> {
    private final List<TareaDetalle> datos=new ArrayList<>();
    public interface Click {void elegir(TareaDetalle t);}
    private final Click click;
    public TareaAdapter(Click click){this.click=click;}
    public void setDatos(List<TareaDetalle> lista){datos.clear();datos.addAll(lista);notifyDataSetChanged();}
    @NonNull @Override public Fila onCreateViewHolder(@NonNull ViewGroup p,int t){return new Fila(LayoutInflater.from(p.getContext()).inflate(R.layout.item_tarea,p,false));}
    @Override public void onBindViewHolder(@NonNull Fila h,int p){TareaDetalle d=datos.get(p);h.titulo.setText(d.tarea.titulo);h.datos.setText(h.itemView.getContext().getString(R.string.tarea_fila,d.nombreAmbito,h.itemView.getContext().getString(d.tarea.completada?R.string.completada:R.string.pendiente),d.ambitoActivo?"":h.itemView.getContext().getString(R.string.ambito_archivado)));h.itemView.setOnClickListener(v->click.elegir(d));}
    @Override public int getItemCount(){return datos.size();}
    public static class Fila extends RecyclerView.ViewHolder {TextView titulo,datos;
        public Fila(View v){super(v);titulo=v.findViewById(R.id.tvTituloTarea);datos=v.findViewById(R.id.tvDatosTarea);}}
}
