package pe.edu.udh.estudiopomodoro.model;

import androidx.room.*;
import java.util.List;

@Dao
public interface MetaDao {
    @Insert long insertar(MetaSemanal m);
    @Update int actualizar(MetaSemanal m);
    @Delete int eliminar(MetaSemanal m);
    @Query("SELECT * FROM metas WHERE semana = :semana") List<MetaSemanal> listar(String semana);
    @Query("SELECT * FROM metas WHERE id = :id") MetaSemanal buscar(long id);
    @Query("SELECT * FROM metas WHERE ambitoId = :ambito AND semana = :semana") MetaSemanal buscarDeSemana(long ambito, String semana);
}
