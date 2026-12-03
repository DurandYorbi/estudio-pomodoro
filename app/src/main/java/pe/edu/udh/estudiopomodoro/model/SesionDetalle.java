package pe.edu.udh.estudiopomodoro.model;

import androidx.room.Embedded;

public class SesionDetalle {
    @Embedded public Sesion sesion;
    public String tituloTarea;
    public String nombreAmbito;
    public String descripcionTarea;
}
