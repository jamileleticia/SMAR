import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Random;

/**
 * Simula um sensor de fumaça físico enviando dados via UDP.
 * Possui lógica para simular um estado de alerta por alguns segundos.
 */
public class SensorFumaca {

    public static void main(String[] args) {
        try {
            String ipServidor = IPServidor.descobrirIPServidor();
            DatagramSocket socket = new DatagramSocket();
            InetAddress ip = InetAddress.getByName(ipServidor);

            Random random = new Random();
            boolean fumaca = false;
            int tempoRestante = 0;

            while (true) {
                if (fumaca) {
                    tempoRestante--;
                    if (tempoRestante <= 0) fumaca = false;
                } else {
                    // 10% de chance de detectar fumaça a cada iteração
                    if (random.nextDouble() < 0.1) {
                        fumaca = true;
                        tempoRestante = 3 + random.nextInt(4); // Fica ativo por 6 a 12s
                    }
                }

                String mensagem = "FUMACA:" + fumaca;
                byte[] dados = mensagem.getBytes();
                DatagramPacket pacote = new DatagramPacket(dados, dados.length, ip, 55001);

                socket.send(pacote); // Envio sem confirmação (UDP)
                System.out.println(fumaca ? "Fumaça detectada!" : "Não há fumaça.");

                Thread.sleep(2000); // Envia atualização a cada 2 segundos
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}