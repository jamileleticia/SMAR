import java.net.*;

/**
 * Classe responsável por facilitar o encontro entre Clientes/Sensores e o Servidor.
 * Utiliza o protocolo UDP Broadcast para que ninguém precise digitar IPs manualmente.
 */
public class IPServidor {
    private static final int PORTA_DISCOVERY = 55005;
    private static final String MENSAGEM_DISCOVERY = "SERVIDOR_IOT_AQUI";

    /**
     * Chamado por Clientes/Sensores. Ouve um pacote UDP na rede para descobrir onde o servidor está.
     */
    public static String descobrirIPServidor() {
        System.out.println("Buscando servidor na rede local...");

        try (DatagramSocket socket = new DatagramSocket(PORTA_DISCOVERY)) {
            socket.setSoTimeout(5000); // Aguarda por 5 segundos
            byte[] buffer = new byte[1024];
            DatagramPacket pacote = new DatagramPacket(buffer, buffer.length);

            socket.receive(pacote); // Bloqueia até receber o anúncio do servidor
            String resposta = new String(pacote.getData(), 0, pacote.getLength());

            if (resposta.equals(MENSAGEM_DISCOVERY)) {
                String ip = pacote.getAddress().getHostAddress();
                System.out.println("Servidor encontrado no IP: " + ip);
                return ip;
            }
        } catch (Exception e) {
            System.err.println("Servidor não respondeu. Usando localhost.");
        }
        return "127.0.0.1";
    }

    /**
     * Thread executada pelo Servidor Central.
     * Envia um "grito" UDP para o endereço de broadcast (255.255.255.255) periodicamente.
     */
    public static class AnunciadorServidor extends Thread {
        public void run() {
            try (DatagramSocket socket = new DatagramSocket()) {
                socket.setBroadcast(true);
                byte[] buffer = MENSAGEM_DISCOVERY.getBytes();

                while (true) {
                    DatagramPacket pacote = new DatagramPacket(
                            buffer, buffer.length,
                            InetAddress.getByName("255.255.255.255"), PORTA_DISCOVERY
                    );
                    socket.send(pacote); // Envia para todos na rede local
                    Thread.sleep(3000); // Repete a cada 3 segundos
                }
            } catch (Exception e) { e.printStackTrace(); }
        }
    }
}
