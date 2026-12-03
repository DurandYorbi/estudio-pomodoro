package pe.edu.udh.estudiopomodoro.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "sesiones", foreignKeys = {
        @ForeignKey(entity = Ambito.class, parentColumns = "id", childColumns = "ambitoId", onDelete = ForeignKey.RESTRICT),
        @ForeignKey(entity = Tarea.class, parentColumns = "id", childColumns = "tareaId", onDelete = ForeignKey.RESTRICT)},
        indices = {@Index("ambitoId"), @Index("tareaId"), @Index("inicioProgramado"), @Index("inicioReal")})
public class Sesion {
    @PrimaryKey(autoGenerate = true) public long id;
    public long ambitoId;
    public long tareaId;
    public long inicioProgramado;
    public long inicioReal;
    public long cierreReal;
    public int trabajoMin = 25;
    public int cortoMin = 5;
    public int largoMin = 15;
    public int cadaLargo = 4;
    public boolean usarDescanso = true;
    @NonNull public String estado = "Planificada";
    @NonNull public String fase = "Estudio";
    @NonNull public String estadoDescanso = "No aplica";
    public long restanteMs;
    public long efectivoMs;
    public long segundosEfectivos;
    public long ultimoTickElapsed;
}
