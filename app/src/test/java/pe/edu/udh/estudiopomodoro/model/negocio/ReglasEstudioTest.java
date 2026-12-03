package pe.edu.udh.estudiopomodoro.model.negocio;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import pe.edu.udh.estudiopomodoro.model.*;

public class ReglasEstudioTest {
    private Ambito ambito(){Ambito a=new Ambito();a.id=1;a.nombre="Redes";return a;}
    private Tarea tarea(){Tarea t=new Tarea();t.id=1;t.ambitoId=1;t.titulo="Subredes";return t;}
    private Sesion sesion(long inicio){Sesion s=new Sesion();s.ambitoId=1;s.tareaId=1;s.inicioProgramado=inicio;return s;}
    private void rechaza(String codigo,Runnable trabajo){assertEquals(codigo,assertThrows(ReglaException.class,trabajo::run).codigo);}
    @Test public void normalizaNombreSinPerderAcentos(){assertEquals("Álgebra II",ReglasEstudio.limpiar("  Álgebra   II  "));assertEquals("álgebra ii",ReglasEstudio.clave("Álgebra II"));}
    @Test public void rechazaNombreVacio(){Ambito a=ambito();a.nombre="  ";rechaza("campos",()->ReglasEstudio.validarAmbito(a));}
    @Test public void aceptaDescripcionOpcional(){ReglasEstudio.validarAmbito(ambito());}
    @Test public void validaTipoDelAmbito(){Ambito a=ambito();a.tipo="Otro";rechaza("tipo",()->ReglasEstudio.validarAmbito(a));}
    @Test public void tareaNoPuedeReferirAmbitoInexistente(){rechaza("ambito",()->ReglasEstudio.validarTarea(tarea(),null));}
    @Test public void tareaNoSeGuardaEnAmbitoArchivado(){Ambito a=ambito();a.activo=false;rechaza("inactivo",()->ReglasEstudio.validarTarea(tarea(),a));}
    @Test public void tareaRequiereTitulo(){Tarea t=tarea();t.titulo="";rechaza("campos",()->ReglasEstudio.validarTarea(t,ambito()));}
    @Test public void configuracionInicialEsValida(){ReglasEstudio.validarConfiguracion(new Configuracion());}
    @Test public void configuracionNoPermiteTrabajoCero(){Configuracion c=new Configuracion();c.trabajoMin=0;rechaza("configuracion",()->ReglasEstudio.validarConfiguracion(c));}
    @Test public void configuracionNoPermiteTrabajoExcesivo(){Configuracion c=new Configuracion();c.trabajoMin=181;rechaza("configuracion",()->ReglasEstudio.validarConfiguracion(c));}
    @Test public void configuracionExigeDescansoCortoPositivo(){Configuracion c=new Configuracion();c.cortoMin=-1;rechaza("configuracion",()->ReglasEstudio.validarConfiguracion(c));}
    @Test public void configuracionMantieneSentidoDelDescansoLargo(){Configuracion c=new Configuracion();c.largoMin=3;rechaza("configuracion",()->ReglasEstudio.validarConfiguracion(c));}
    @Test public void configuracionExigeCiclosPositivos(){Configuracion c=new Configuracion();c.cadaLargo=0;rechaza("configuracion",()->ReglasEstudio.validarConfiguracion(c));}
    private MetaSemanal meta(){MetaSemanal m=new MetaSemanal();m.semana="2026-11-30";m.minutos=120;return m;}
    @Test public void metaActualSePuedeGuardar(){ReglasEstudio.validarMeta(meta(),LocalDate.of(2026,12,2));}
    @Test public void metaFuturaSePuedeGuardar(){MetaSemanal m=meta();m.semana="2026-12-07";ReglasEstudio.validarMeta(m,LocalDate.of(2026,12,2));}
    @Test public void metaPasadaQuedaBloqueada(){MetaSemanal m=meta();m.semana="2026-11-23";rechaza("semana_pasada",()->ReglasEstudio.validarMeta(m,LocalDate.of(2026,12,2)));}
    @Test public void metaNoPuedeSerCero(){MetaSemanal m=meta();m.minutos=0;rechaza("meta",()->ReglasEstudio.validarMeta(m,LocalDate.of(2026,12,2)));}
    @Test public void metaSeIdentificaPorLunes(){MetaSemanal m=meta();m.semana="2026-12-01";rechaza("semana",()->ReglasEstudio.validarMeta(m,LocalDate.of(2026,12,2)));}
    @Test public void aceptaFechaBisiesta(){assertTrue(Fechas.combinar("29/02/2028","23:59")>0);}
    @Test public void rechazaFechaInexistente(){rechaza("fecha_hora",()->Fechas.combinar("31/02/2026","16:00"));}
    @Test public void rechazaHoraInvalida(){rechaza("fecha_hora",()->Fechas.combinar("02/12/2026","24:01"));}
    @Test public void domingoPerteneceALaSemanaDelLunesAnterior(){assertEquals(LocalDate.of(2026,11,30),Fechas.lunes(LocalDate.of(2026,12,6)));}
    @Test public void siguienteLunesIniciaOtraSemana(){assertEquals(LocalDate.of(2026,12,7),Fechas.lunes(LocalDate.of(2026,12,7)));}
    @Test public void planificacionFuturaEsValida(){ReglasEstudio.validarSesion(sesion(2000),tarea(),ambito(),1000);}
    @Test public void noPlanificaUnaTareaCompletada(){Tarea t=tarea();t.completada=true;rechaza("tarea_completada",()->ReglasEstudio.validarSesion(sesion(2000),t,ambito(),1000));}
    @Test public void noPlanificaEnElPasado(){rechaza("fecha_pasada",()->ReglasEstudio.validarSesion(sesion(999),tarea(),ambito(),1000));}
    @Test public void protegeLaRelacionEntreTareaYAmbito(){Tarea t=tarea();t.ambitoId=2;rechaza("tarea",()->ReglasEstudio.validarSesion(sesion(2000),t,ambito(),1000));}
    @Test public void detectaHorariosCruzados(){assertTrue(ReglasEstudio.seCruzan(sesion(1000),sesion(1000+60000)));}
    @Test public void permiteSesionesConsecutivasSinDescanso(){Sesion a=sesion(1000);a.usarDescanso=false;assertFalse(ReglasEstudio.seCruzan(a,sesion(1000+25*60000)));}
}
