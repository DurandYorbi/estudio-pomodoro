package pe.edu.udh.estudiopomodoro.model;

import androidx.room.Embedded;

public class TareaDetalle {
    @Embedded public Tarea tarea;
    public String nombreAmbito;
    public boolean ambitoActivo;
}
