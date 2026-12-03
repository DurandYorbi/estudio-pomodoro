package pe.edu.udh.estudiopomodoro.model;

import androidx.room.*;
import java.util.List;

@Dao
public interface AmbitoDao {
    @Insert long insertar(Ambito a);
    @Update int actualizar(Ambito a);
    @Delete int eliminar(Ambito a);
    @Query("SELECT * FROM ambitos ORDER BY activo DESC, nombre COLLATE NOCASE") List<Ambito> listar();
    @Query("SELECT * FROM ambitos WHERE activo = 1 ORDER BY nombre COLLATE NOCASE") List<Ambito> activos();
    @Query("SELECT * FROM ambitos WHERE id = :id") Ambito buscar(long id);
    @Query("SELECT COUNT(*) FROM ambitos WHERE claveNombre = :clave AND id != :id") int repetidos(String clave, long id);
    @Query("SELECT (SELECT COUNT(*) FROM tareas WHERE ambitoId = :id) + (SELECT COUNT(*) FROM metas WHERE ambitoId = :id) + (SELECT COUNT(*) FROM sesiones WHERE ambitoId = :id)") int dependencias(long id);
}
