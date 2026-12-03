package pe.edu.udh.estudiopomodoro.model;

import androidx.room.*;
import java.util.List;

@Dao
public interface SesionDao {
    @Insert long insertar(Sesion s);
    @Update int actualizar(Sesion s);
    @Delete int eliminar(Sesion s);
    @Query("SELECT * FROM sesiones WHERE id = :id") Sesion buscar(long id);
    @Query("SELECT sesiones.*, tareas.titulo AS tituloTarea, tareas.descripcion AS descripcionTarea, ambitos.nombre AS nombreAmbito FROM sesiones JOIN tareas ON sesiones.tareaId = tareas.id JOIN ambitos ON sesiones.ambitoId = ambitos.id WHERE (:ambito = 0 OR sesiones.ambitoId = :ambito) AND (:desde = 0 OR inicioProgramado >= :desde) AND (:hasta = 0 OR inicioProgramado < :hasta) ORDER BY inicioProgramado DESC, sesiones.id DESC") List<SesionDetalle> listar(long ambito, long desde, long hasta);
    @Query("SELECT sesiones.*, tareas.titulo AS tituloTarea, tareas.descripcion AS descripcionTarea, ambitos.nombre AS nombreAmbito FROM sesiones JOIN tareas ON sesiones.tareaId = tareas.id JOIN ambitos ON sesiones.ambitoId = ambitos.id WHERE sesiones.id = :id") SesionDetalle detalle(long id);
    @Query("SELECT * FROM sesiones WHERE estado = 'Planificada'") List<Sesion> planificadas();
    @Query("SELECT * FROM sesiones WHERE estado IN ('En curso','Pausada') OR estadoDescanso IN ('En curso','Pausado')") List<Sesion> ocupadas();
    @Query("SELECT * FROM sesiones WHERE estado IN ('Completada','Cancelada') AND inicioReal >= :desde AND inicioReal < :hasta ORDER BY inicioReal") List<Sesion> paraReporte(long desde, long hasta);
    @Query("SELECT COUNT(*) FROM sesiones") int contar();
}
