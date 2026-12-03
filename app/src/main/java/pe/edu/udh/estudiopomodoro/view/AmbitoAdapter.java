package pe.edu.udh.estudiopomodoro.view;

import android.view.*;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.*;
import pe.edu.udh.estudiopomodoro.R;
import pe.edu.udh.estudiopomodoro.model.Ambito;

public class AmbitoAdapter extends RecyclerView.Adapter<AmbitoAdapter.Fila> {
    private final List<Ambito> datos=new ArrayList<>();
    public interface Click {void elegir(Ambito a);}
    private final Click click;
    public AmbitoAdapter(Click click){this.click=click;}
    public void setDatos(List<Ambito> lista){datos.clear();datos.addAll(lista);notifyDataSetChanged();}
    @NonNull @Override public Fila onCreateViewHolder(@NonNull ViewGroup p,int t){return new Fila(LayoutInflater.from(p.getContext()).inflate(R.layout.item_ambito,p,false));}
    @Override public void onBindViewHolder(@NonNull Fila h,int p){Ambito a=datos.get(p);h.nombre.setText(a.nombre);h.datos.setText(h.itemView.getContext().getString(R.string.ambito_fila,a.tipo,h.itemView.getContext().getString(a.activo?R.string.activo:R.string.archivado)));h.itemView.setOnClickListener(v->click.elegir(a));}
    @Override public int getItemCount(){return datos.size();}
    public static class Fila extends RecyclerView.ViewHolder {TextView nombre,datos;
        public Fila(View v){super(v);nombre=v.findViewById(R.id.tvNombreAmbito);datos=v.findViewById(R.id.tvDatosAmbito);}}
}
