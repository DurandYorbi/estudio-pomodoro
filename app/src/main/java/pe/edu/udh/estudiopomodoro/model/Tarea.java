package pe.edu.udh.estudiopomodoro.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "tareas", foreignKeys = @ForeignKey(entity = Ambito.class,
        parentColumns = "id", childColumns = "ambitoId", onDelete = ForeignKey.RESTRICT),
        indices = {@Index("ambitoId"), @Index(value = {"ambitoId", "claveTitulo"}, unique = true)})
public class Tarea {
    @PrimaryKey(autoGenerate = true) public long id;
    public long ambitoId;
    @NonNull public String titulo = "";
    @NonNull public String claveTitulo = "";
    @NonNull public String descripcion = "";
    public boolean completada;
    @Override public String toString() { return titulo; }
}
