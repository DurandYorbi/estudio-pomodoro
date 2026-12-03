package pe.edu.udh.estudiopomodoro.model;

import androidx.room.*;

@Dao
public interface ConfiguracionDao {
    @Query("SELECT * FROM configuracion WHERE id = 1") Configuracion obtener();
    @Insert(onConflict = OnConflictStrategy.REPLACE) void guardar(Configuracion c);
}
