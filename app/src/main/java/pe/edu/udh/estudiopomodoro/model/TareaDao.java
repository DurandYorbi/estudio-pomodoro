package pe.edu.udh.estudiopomodoro.model;

import androidx.room.*;
import java.util.List;

@Dao
public interface TareaDao {
    @Insert long insertar(Tarea t);
    @Update int actualizar(Tarea t);
    @Delete int eliminar(Tarea t);
    @Query("SELECT * FROM tareas WHERE id = :id") Tarea buscar(long id);
    @Query("SELECT tareas.*, ambitos.nombre AS nombreAmbito, ambitos.activo AS ambitoActivo FROM tareas JOIN ambitos ON tareas.ambitoId = ambitos.id WHERE (:ambito = 0 OR tareas.ambitoId = :ambito) ORDER BY completada, titulo COLLATE NOCASE") List<TareaDetalle> listar(long ambito);
    @Query("SELECT tareas.*, ambitos.nombre AS nombreAmbito, ambitos.activo AS ambitoActivo FROM tareas JOIN ambitos ON tareas.ambitoId = ambitos.id WHERE tareas.completada = 0 AND ambitos.activo = 1 ORDER BY titulo COLLATE NOCASE") List<TareaDetalle> pendientes();
    @Query("SELECT COUNT(*) FROM tareas WHERE ambitoId = :ambito AND claveTitulo = :clave AND id != :id") int repetidos(long ambito, String clave, long id);
    @Query("SELECT COUNT(*) FROM sesiones WHERE tareaId = :id") int contarSesiones(long id);
    @Query("SELECT COUNT(*) FROM sesiones WHERE tareaId = :id AND estado = 'Planificada'") int pendientesDeTarea(long id);
}
