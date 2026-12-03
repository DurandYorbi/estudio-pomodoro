package pe.edu.udh.estudiopomodoro.model.negocio;
import org.junit.Test;
import static org.junit.Assert.*;
import pe.edu.udh.estudiopomodoro.model.Sesion;

public class LogicaTemporizadorTest {
    private Sesion iniciada(){Sesion s=new Sesion();s.id=15;LogicaTemporizador.iniciar(s,1000,100000);return s;}
    @Test public void pausaExcluyeTodoElTiempoDetenido(){Sesion s=iniciada();LogicaTemporizador.tick(s,61000,160000,0);LogicaTemporizador.pausar(s);LogicaTemporizador.tick(s,6000000,6100000,0);assertEquals(60000,s.efectivoMs);LogicaTemporizador.iniciar(s,6000000,6100000);LogicaTemporizador.tick(s,6060000,6160000,0);assertEquals(120000,s.efectivoMs);assertEquals(15,s.id);}
    @Test public void cancelarTrasDiezMinutosConserva600Segundos(){Sesion s=iniciada();LogicaTemporizador.tick(s,601000,700000,0);LogicaTemporizador.cancelar(s,700000);assertEquals(600,s.segundosEfectivos);assertEquals("Cancelada",s.estado);assertEquals(15,s.id);}
    @Test public void guardaFraccionesSinRedondearCadaTick(){Sesion s=iniciada();LogicaTemporizador.tick(s,1700,100700,0);LogicaTemporizador.tick(s,2400,101400,0);LogicaTemporizador.tick(s,3000,102000,0);assertEquals(2000,s.efectivoMs);assertEquals(2,s.segundosEfectivos);}
    @Test public void repetirMismoTickNoDuplicaTiempo(){Sesion s=iniciada();LogicaTemporizador.tick(s,61000,160000,0);LogicaTemporizador.tick(s,61000,160000,0);assertEquals(60000,s.efectivoMs);}
    @Test public void limitaElTiempoAlObjetivoAunqueElTickLlegueTarde(){Sesion s=iniciada();assertTrue(LogicaTemporizador.tick(s,2000000,2099000,0));assertEquals(1500000,s.efectivoMs);assertEquals(1600000,s.cierreReal);}
    @Test public void ofreceDescansoCortoDespuesDelPrimerBloque(){Sesion s=iniciada();LogicaTemporizador.tick(s,1501000,1600000,0);assertEquals("Completada",s.estado);assertEquals("Descanso corto",s.fase);assertEquals("Pendiente",s.estadoDescanso);assertEquals(300000,s.restanteMs);}
    @Test public void ofreceDescansoLargoEnElCuartoBloque(){Sesion s=iniciada();LogicaTemporizador.tick(s,1501000,1600000,3);assertEquals("Descanso largo",s.fase);assertEquals(900000,s.restanteMs);}
    @Test public void ciclosConfigurablesCambianElDescanso(){Sesion s=iniciada();s.cadaLargo=2;s.largoMin=20;LogicaTemporizador.tick(s,1501000,1600000,1);assertEquals(1200000,s.restanteMs);}
    @Test public void siguienteBloqueVuelveADescansoCorto(){Sesion s=iniciada();LogicaTemporizador.tick(s,1501000,1600000,4);assertEquals("Descanso corto",s.fase);}
    @Test public void descansoNoSeSumaAlEstudio(){Sesion s=iniciada();LogicaTemporizador.tick(s,1501000,1600000,0);LogicaTemporizador.descansar(s,1502000);LogicaTemporizador.tick(s,1802000,1901000,1);assertEquals("Finalizado",s.estadoDescanso);assertEquals(1500000,s.efectivoMs);}
    @Test public void descansoSePuedePausarSinCambiarSesionCompletada(){Sesion s=iniciada();LogicaTemporizador.tick(s,1501000,1600000,0);LogicaTemporizador.descansar(s,1502000);LogicaTemporizador.tick(s,1562000,1661000,1);LogicaTemporizador.pausar(s);assertEquals("Pausado",s.estadoDescanso);assertEquals("Completada",s.estado);assertEquals(240000,s.restanteMs);}
    @Test public void omitirDescansoConservaTiempoCompletado(){Sesion s=iniciada();LogicaTemporizador.tick(s,1501000,1600000,0);LogicaTemporizador.cancelar(s,1700000);assertEquals("Completada",s.estado);assertEquals("Omitido",s.estadoDescanso);assertEquals(1500000,s.efectivoMs);}
    @Test public void sinDescansoElTrabajoQuedaCerrado(){Sesion s=iniciada();s.usarDescanso=false;LogicaTemporizador.tick(s,1501000,1600000,0);assertEquals("No aplica",s.estadoDescanso);assertEquals(0,s.restanteMs);}
    @Test public void recuperarProcesoInterrumpidoNoSumaTiempoDeCierre(){Sesion s=iniciada();LogicaTemporizador.tick(s,61000,160000,0);LogicaTemporizador.recuperar(s);LogicaTemporizador.tick(s,999999999,999999999,0);assertEquals("Pausada",s.estado);assertEquals(60000,s.efectivoMs);}
    @Test public void recuperarDescansoNoModificaTiempoDeEstudio(){Sesion s=iniciada();LogicaTemporizador.tick(s,1501000,1600000,0);LogicaTemporizador.descansar(s,1502000);LogicaTemporizador.recuperar(s);assertEquals("Pausado",s.estadoDescanso);assertEquals(1500000,s.efectivoMs);}
    @Test public void reinicioDeRelojMonotonicoDejaPausadaLaSesion(){Sesion s=iniciada();LogicaTemporizador.tick(s,50,200000,0);assertEquals("Pausada",s.estado);assertEquals(0,s.efectivoMs);}
    @Test public void noReiniciaSesionCancelada(){Sesion s=iniciada();LogicaTemporizador.cancelar(s,100000);assertThrows(ReglaException.class,()->LogicaTemporizador.iniciar(s,2000,200000));}
    @Test public void noIniciaEstudioSobreSesionCompletada(){Sesion s=iniciada();LogicaTemporizador.tick(s,1501000,1600000,0);assertThrows(ReglaException.class,()->LogicaTemporizador.iniciar(s,2000000,2100000));}
    @Test public void cancelarUnaSesionSinIniciarNoInventaTiempo(){Sesion s=new Sesion();LogicaTemporizador.cancelar(s,1000);assertEquals(0,s.efectivoMs);assertEquals(0,s.inicioReal);}
}
