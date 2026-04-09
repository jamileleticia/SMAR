import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

/**
 * Representa o atuador de Ar-Condicionado.
 * Similar ao Alarme, reage a comandos booleanos (true/false) enviados pelo servidor via TCP.
 */
public class ArCondicionado {
    public static void main(String[] args) {
        try {
            String ipServidor = IPServidor.descobrirIPServidor();
            Socket conexao = new Socket(ipServidor, 55000);
            DataOutputStream saida = new DataOutputStream(conexao.getOutputStream());
            DataInputStream entrada = new DataInputStream(conexao.getInputStream());

            // Identificação inicial do dispositivo
            saida.writeUTF("ATUADOR:AR_CONDICIONADO");
            System.out.println("Ar-condicionado conectado ao servidor...");

            while (true) {
                try {
                    String msg = entrada.readUTF();
                    String[] partes = msg.split(":");
                    String origemRaw = partes[0];
                    String comando = partes[1];

                    String origemExibicao = origemRaw.equals("AUTO") ? "Comando Automático - " : "Comando do " + origemRaw + " -";

                    if (comando.equalsIgnoreCase("true")) {
                        System.out.println(">>> " + origemExibicao + " Ar-condicionado LIGADO");
                    } else {
                        System.out.println(">>> " + origemExibicao + " Ar-condicionado DESLIGADO");
                    }
                } catch (IOException e) {
                    System.out.println("Conexão perdida.");
                    break;
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}