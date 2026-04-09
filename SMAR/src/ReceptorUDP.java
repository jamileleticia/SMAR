import java.net.DatagramPacket;
import java.net.DatagramSocket;

/**
 * Thread do Servidor que escuta dados vindos de sensores via UDP (Porta 55001).
 * O UDP é usado aqui por ser mais leve para dispositivos que enviam dados constantes.
 */
public class ReceptorUDP extends Thread {
    private int porta;

    public ReceptorUDP(int porta) { this.porta = porta; }

    @Override
    public void run() {
        try (DatagramSocket socket = new DatagramSocket(porta)) {
            byte[] buffer = new byte[1024];
            while (true) {
                DatagramPacket pacote = new DatagramPacket(buffer, buffer.length);
                socket.receive(pacote); // Recebe dado do sensor (ex: "TEMP:25.5")
                String msg = new String(pacote.getData(), 0, pacote.getLength());

                String[] dados = msg.split(":");
                String sensor = dados[0];
                String valor = dados[1];

                // REPASSE PARA MONITORAMENTO: Avisa todos os clientes (usuários) sobre o novo valor
                for (var cliente : Servidor.clientes) {
                    try { cliente.writeUTF("MONITOR:" + sensor + ":" + valor); } catch (Exception e) {}
                }

                // LÓGICA DE NEGÓCIO: Verifica se o valor recebido deve disparar alguma automação
                Servidor.processarAutomacao(sensor, valor);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}