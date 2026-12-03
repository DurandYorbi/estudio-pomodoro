package pe.edu.udh.estudiopomodoro.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "configuracion")
public class Configuracion {
    @PrimaryKey public int id = 1;
    public int trabajoMin = 25;
    public int cortoMin = 5;
    public int largoMin = 15;
    public int cadaLargo = 4;
    public int ciclosCompletados;
    public boolean sonido = true;
    public boolean vibracion = true;
}
