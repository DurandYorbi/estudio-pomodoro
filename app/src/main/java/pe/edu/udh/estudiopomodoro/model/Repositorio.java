package pe.edu.udh.estudiopomodoro.model;

import android.content.Context;
import android.os.SystemClock;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import pe.edu.udh.estudiopomodoro.model.negocio.*;

public class Repositorio {
    private static volatile Repositorio instancia;
    public final ExecutorService io = Executors.newSingleThreadExecutor();
    private final AppDatabase db;
    private Repositorio(Context context) {
        db = AppDatabase.getInstance(context);
        io.execute(() -> db.runInTransaction(() -> {
            configuracion();
            for (Sesion s : db.sesionDao().ocupadas()) {
                LogicaTemporizador.recuperar(s);db.sesionDao().actualizar(s);
            }
        }));
    }
    public static Repositorio getInstance(Context contexto) {
        if (instancia == null) synchronized(Repositorio.class) {
            if (instancia == null) instancia = new Repositorio(contexto.getApplicationContext());
        }
        return instancia;
    }
    public List<Ambito> ambitos() { return db.ambitoDao().listar(); }
    public List<Ambito> activos() { return db.ambitoDao().activos(); }
    public Ambito ambito(long id) {
        Ambito a = db.ambitoDao().buscar(id);
        if (a == null) throw new ReglaException("no_existe");return a;
    }
    public long guardarAmbito(Ambito a) {
        return db.runInTransaction(() -> {
            a.nombre=ReglasEstudio.limpiar(a.nombre);a.claveNombre=ReglasEstudio.clave(a.nombre);a.descripcion=a.descripcion.trim();
            ReglasEstudio.validarAmbito(a);
            if(db.ambitoDao().repetidos(a.claveNombre,a.id)>0) throw new ReglaException("repetido");
            if(a.id==0)return db.ambitoDao().insertar(a);
            if(!a.activo) comprobarSinActiva(a.id,0);
            ambito(a.id);db.ambitoDao().actualizar(a);return a.id;
        });
    }
    private void comprobarSinActiva(long ambito,long tarea) {
        for(Sesion s:db.sesionDao().ocupadas()) if((ambito!=0&&s.ambitoId==ambito)||(tarea!=0&&s.tareaId==tarea)) throw new ReglaException("sesion_activa");
    }
    public void eliminarAmbito(long id) {
        db.runInTransaction(() -> {
            if(db.ambitoDao().dependencias(id)>0)throw new ReglaException("con_dependencias");
            db.ambitoDao().eliminar(ambito(id));
        });
    }
    public List<TareaDetalle> tareas(long ambito) { return db.tareaDao().listar(ambito); }
    public List<TareaDetalle> tareasPendientes() { return db.tareaDao().pendientes(); }
    public Tarea tarea(long id) {
        Tarea t=db.tareaDao().buscar(id);if(t==null)throw new ReglaException("no_existe");return t;
    }
    public long guardarTarea(Tarea t) {
        return db.runInTransaction(() -> {
            t.titulo=ReglasEstudio.limpiar(t.titulo);t.claveTitulo=ReglasEstudio.clave(t.titulo);t.descripcion=t.descripcion.trim();
            ReglasEstudio.validarTarea(t,ambito(t.ambitoId));
            if(db.tareaDao().repetidos(t.ambitoId,t.claveTitulo,t.id)>0)throw new ReglaException("tarea_repetida");
            if(t.id==0)return db.tareaDao().insertar(t);
            Tarea anterior=tarea(t.id);
            if(anterior.ambitoId!=t.ambitoId&&db.tareaDao().contarSesiones(t.id)>0)throw new ReglaException("mover_tarea");
            t.completada=anterior.completada;db.tareaDao().actualizar(t);return t.id;
        });
    }
    public void cambiarTarea(long id) {
        db.runInTransaction(() -> {
            Tarea t=tarea(id);comprobarSinActiva(0,id);
            if(!ambito(t.ambitoId).activo)throw new ReglaException("inactivo");
            t.completada=!t.completada;
            if(t.completada) for(Sesion s:db.sesionDao().planificadas()) if(s.tareaId==id) {
                LogicaTemporizador.cancelar(s,System.currentTimeMillis());db.sesionDao().actualizar(s);
            }
            db.tareaDao().actualizar(t);
        });
    }
    public void eliminarTarea(long id) {
        db.runInTransaction(() -> {
            if(db.tareaDao().contarSesiones(id)>0)throw new ReglaException("tarea_con_sesiones");
            db.tareaDao().eliminar(tarea(id));
        });
    }
    public Configuracion configuracion() {
        Configuracion c=db.configuracionDao().obtener();
        if(c==null){c=new Configuracion();db.configuracionDao().guardar(c);}return c;
    }
    public void guardarConfiguracion(Configuracion c) {
        db.runInTransaction(() -> {
            ReglasEstudio.validarConfiguracion(c);c.id=1;c.ciclosCompletados=configuracion().ciclosCompletados;
            db.configuracionDao().guardar(c);
        });
    }
    public List<MetaSemanal> metas(String semana) { return db.metaDao().listar(semana); }
    public long guardarMeta(MetaSemanal m) {
        return db.runInTransaction(() -> {
            ReglasEstudio.validarMeta(m,LocalDate.now());
            if(!ambito(m.ambitoId).activo)throw new ReglaException("inactivo");
            MetaSemanal existente=db.metaDao().buscarDeSemana(m.ambitoId,m.semana);
            if(existente!=null&&existente.id!=m.id)throw new ReglaException("meta_repetida");
            if(m.id==0)return db.metaDao().insertar(m);
            MetaSemanal anterior=db.metaDao().buscar(m.id);
            if(anterior==null)throw new ReglaException("no_existe");
            if(anterior.ambitoId!=m.ambitoId||!anterior.semana.equals(m.semana))throw new ReglaException("estado");
            db.metaDao().actualizar(m);return m.id;
        });
    }
    public void eliminarMeta(long id) {
        db.runInTransaction(() -> {
            MetaSemanal m=db.metaDao().buscar(id);if(m==null)throw new ReglaException("no_existe");
            ReglasEstudio.validarMeta(m,LocalDate.now());db.metaDao().eliminar(m);
        });
    }
    public List<SesionDetalle> sesiones(long ambito,long desde,long hasta) { return db.sesionDao().listar(ambito,desde,hasta); }
    public SesionDetalle detalle(long id) {
        SesionDetalle d=db.sesionDao().detalle(id);if(d==null)throw new ReglaException("no_existe");return d;
    }
    public long guardarSesion(long id,long tareaId,long programado,boolean usarDescanso) {
        return db.runInTransaction(() -> {
            Tarea t=tarea(tareaId);Sesion s;
            if(id==0) {
                s=new Sesion();Configuracion c=configuracion();s.trabajoMin=c.trabajoMin;s.cortoMin=c.cortoMin;
                s.largoMin=c.largoMin;s.cadaLargo=c.cadaLargo;
            } else {
                s=detalle(id).sesion;
                if(!s.estado.equals(ReglasEstudio.PLANIFICADA))throw new ReglaException("solo_planificada");
            }
            s.tareaId=t.id;s.ambitoId=t.ambitoId;s.inicioProgramado=programado;s.usarDescanso=usarDescanso;
            ReglasEstudio.validarSesion(s,t,ambito(t.ambitoId),System.currentTimeMillis());
            for(Sesion otra:db.sesionDao().planificadas())if(otra.id!=id&&ReglasEstudio.seCruzan(s,otra))throw new ReglaException("cruce");
            s.restanteMs=s.trabajoMin*60000L;
            if(id==0)return db.sesionDao().insertar(s);
            db.sesionDao().actualizar(s);return s.id;
        });
    }
    public void eliminarSesion(long id) {
        db.runInTransaction(() -> {
            Sesion s=detalle(id).sesion;if(ReglasEstudio.ocupada(s))throw new ReglaException("sesion_activa");
            db.sesionDao().eliminar(s);
        });
    }
    public SesionDetalle ocupada() {
        List<Sesion> lista=db.sesionDao().ocupadas();return lista.isEmpty()?null:db.sesionDao().detalle(lista.get(0).id);
    }
    private void avanzar(Sesion s) {
        Configuracion c=configuracion();
        boolean completa=LogicaTemporizador.tick(s,SystemClock.elapsedRealtime(),System.currentTimeMillis(),c.ciclosCompletados);
        if(completa){c.ciclosCompletados++;db.configuracionDao().guardar(c);}
    }
    public SesionDetalle tick(long id) {
        return db.runInTransaction(() -> {
            Sesion s=detalle(id).sesion;
            if(LogicaTemporizador.corriendo(s)){avanzar(s);db.sesionDao().actualizar(s);}
            return db.sesionDao().detalle(id);
        });
    }
    public SesionDetalle accionTemporizador(long id,String accion) {
        return db.runInTransaction(() -> {
            Sesion s=detalle(id).sesion;
            if(LogicaTemporizador.corriendo(s))avanzar(s);
            if(accion.equals("iniciar")||accion.equals("descansar")) {
                for(Sesion otra:db.sesionDao().ocupadas())if(otra.id!=id)throw new ReglaException("otra_activa");
                if(accion.equals("iniciar")) {
                    Tarea t=tarea(s.tareaId);
                    if(t.completada)throw new ReglaException("tarea_completada");
                    if(!ambito(s.ambitoId).activo)throw new ReglaException("inactivo");
                    LogicaTemporizador.iniciar(s,SystemClock.elapsedRealtime(),System.currentTimeMillis());
                } else LogicaTemporizador.descansar(s,SystemClock.elapsedRealtime());
            } else if(accion.equals("pausar")) {
                if(LogicaTemporizador.corriendo(s))LogicaTemporizador.pausar(s);
            } else if(accion.equals("cancelar"))LogicaTemporizador.cancelar(s,System.currentTimeMillis());
            else if(!accion.equals("actualizar"))throw new ReglaException("estado");
            db.sesionDao().actualizar(s);return db.sesionDao().detalle(id);
        });
    }
    public ReporteSemanal reporte(String semana,long ambito) {
        return new ReporteSemanal(semana,ambitos(),tareas(0),db.sesionDao().paraReporte(Fechas.inicioSemana(semana),Fechas.finSemana(semana)),metas(semana),ambito);
    }
    public void cargarEjemplos() {
        db.runInTransaction(() -> {
            if(!ambitos().isEmpty()||db.sesionDao().contar()>0)throw new ReglaException("no_vacia");
            Ambito a=new Ambito();a.nombre="[Ejemplo] Redes";a.claveNombre=ReglasEstudio.clave(a.nombre);a.descripcion="Datos de prueba";
            a.id=db.ambitoDao().insertar(a);
            Tarea t=new Tarea();t.ambitoId=a.id;t.titulo="[Ejemplo] Practicar subredes";t.claveTitulo=ReglasEstudio.clave(t.titulo);t.descripcion="Tarea de demostración";
            t.id=db.tareaDao().insertar(t);
            MetaSemanal m=new MetaSemanal();m.ambitoId=a.id;m.semana=Fechas.semanaActual();m.minutos=120;db.metaDao().insertar(m);
            long hoy=LocalDate.now().atTime(9,0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            for(int i=0;i<3;i++) {
                Sesion s=new Sesion();s.ambitoId=a.id;s.tareaId=t.id;s.inicioReal=hoy-i*86400000L;
                s.inicioProgramado=s.inicioReal;s.efectivoMs=(i==1?10:25)*60000L;s.segundosEfectivos=s.efectivoMs/1000;
                s.cierreReal=s.inicioReal+s.efectivoMs;s.estado=i==1?"Cancelada":"Completada";
                db.sesionDao().insertar(s);
            }
            Configuracion c=configuracion();c.ciclosCompletados=2;db.configuracionDao().guardar(c);
        });
    }
}
