package pe.edu.udh.estudiopomodoro.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "metas", foreignKeys = @ForeignKey(entity = Ambito.class,
        parentColumns = "id", childColumns = "ambitoId", onDelete = ForeignKey.RESTRICT),
        indices = {@Index("ambitoId"), @Index(value = {"ambitoId", "semana"}, unique = true)})
public class MetaSemanal {
    @PrimaryKey(autoGenerate = true) public long id;
    public long ambitoId;
    @NonNull public String semana = "";
    public int minutos;
}
