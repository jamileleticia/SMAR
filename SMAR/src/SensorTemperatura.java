import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Locale;
import java.util.Random;

/**
 * Simula um sensor de temperatura com variação gradual.
 * Tenta estabilizar em 24°C para testar a automação do Ar-Condicionado.
 */
public class SensorTemperatura {

    public static void main(String[] args) {
        try {
            String ipServidor = IPServidor.descobrirIPServidor();
            DatagramSocket socket = new DatagramSocket();
            InetAddress ip = InetAddress.getByName(ipServidor);
            Random random = new Random();

            double temperatura = 18 + (random.nextDouble() * 14);
            boolean estabilizou = false;

            while (true) {
                if (!estabilizou) {
                    // Simula o aquecimento ou resfriamento gradual até chegar perto de 24
                    if (temperatura < 24) {
                        temperatura += 0.2;
                        if (temperatura >= 24) estabilizou = true;
                    } else {
                        temperatura -= 0.2;
                        if (temperatura <= 24) estabilizou = true;
                    }
                } else {
                    // Após estabilizar, oscila aleatoriamente para testar os limites do servidor
                    temperatura += (random.nextDouble() - 0.5);
                }

                String valor = String.format(Locale.US, "%.1f", temperatura);
                String mensagem = "TEMP:" + valor;
                byte[] dados = mensagem.getBytes();
                DatagramPacket pacote = new DatagramPacket(dados, dados.length, ip, 55001);

                socket.send(pacote);
                System.out.println("Temperatura atual: " + valor + "°C");

                Thread.sleep(1000); // Envio mais frequente (1s) para suavidade
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}