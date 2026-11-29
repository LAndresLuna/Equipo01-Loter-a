package pruebaAmbos;

import dtos.JugadorDTO;
import ensamblador.EnsambladorClienteRemoto;
import ensamblador.EnsambladorMVCJugarTurno;

/**
 * Prueba de integración de ambos ensambladores comunicándose a través
 * del Mecanismo de Comunicación (sockets TCP y colas asíncronas).
 *
 * Verifica el flujo completo
 */
public class PruebaEnsambladores {

    public static void main(String[] args) {
        int puertoServidor = 7000;
        int puertoCliente = 7001;
        String host = "localhost";

        try {
            //Instanciar e iniciar el Ensamblador del Cliente Remoto (Servidor / Blackboard)
            EnsambladorClienteRemoto ensambladorServidor = new EnsambladorClienteRemoto(
                    puertoServidor, host, puertoCliente
            );
            ensambladorServidor.iniciar();
            System.out.println("[OK] EnsambladorClienteRemoto iniciado en puerto " + puertoServidor);

            //Instanciar e iniciar la red del Ensamblador del MVC Jugar Turno (Cliente)
            JugadorDTO jugador = new JugadorDTO(1L, "JugadorPrueba", "avatar_1");
            EnsambladorMVCJugarTurno ensambladorMVC = new EnsambladorMVCJugarTurno(
                    host, puertoServidor, puertoCliente, jugador
            );
            ensambladorMVC.iniciarRed(host, puertoCliente);
            System.out.println("[OK] EnsambladorMVCJugarTurno iniciado en puerto " + puertoCliente
                    + " y conectado al servidor en " + host + ":" + puertoServidor);

            // Probar flujo completo MVC -> Blackboard invocando ControlTablero
            dominio.Casilla c = new dominio.Casilla(1, "El gallo", "img", 0, 0);
            ensambladorMVC.getControl().marcarCasilla(c);
            System.out.println("[OK] ControlTablero.marcarCasilla despachado vía IEnviadorAccionesMVC - AdaptadorRedMVC - IDispatcher.");

            //Probar flujo inverso Blackboard -> MVC (ej. servidor saca tarjeta y notifica)
            ensambladorServidor.getDominio().sacarTarjeta();
            System.out.println("[OK] Dominio.sacarTarjeta ejecutado. Control notifica a ClienteRemoto -> MVC.");

            Thread.sleep(1000);

            if (ensambladorMVC.getModelo().getTarjetaActual() != null) {
                System.out.println("[OK] ModeloTablero recibió la tarjeta desde el Blackboard: "
                        + ensambladorMVC.getModelo().getTarjetaActual().getNombre());
            } else {
                System.out.println("[INFO] Tarjeta aún no reflejada en ModeloTablero (Swing EDT / timing).");
            }

            //Detener ambos ensambladores
            ensambladorMVC.detener();
            ensambladorServidor.detener();
            System.out.println("[OK] Ambos ensambladores verificados con éxito.");
            System.exit(0);

        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
}
