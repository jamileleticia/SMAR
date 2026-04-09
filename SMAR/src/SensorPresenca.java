import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Random;

/**
 * Simula um sensor de movimento (PIR) enviando dados via UDP.
 */
public class SensorPresenca {

    public static void main(String[] args) {
        try {
            String ipServidor = IPServidor.descobrirIPServidor();
            DatagramSocket socket = new DatagramSocket();
            InetAddress ip = InetAddress.getByName(ipServidor);
            Random random = new Random();

            while (true) {
                // Sorteia se há presença ou não
                boolean presenca = random.nextBoolean();

                String mensagem = "PRESENCA:" + presenca;
                byte[] dados = mensagem.getBytes();
                DatagramPacket pacote = new DatagramPacket(dados, dados.length, ip, 55001);

                socket.send(pacote);
                System.out.println(presenca ? "Presença detectada!" : "Não há sinal de presença.");

                Thread.sleep(2000);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}