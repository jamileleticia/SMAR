import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

/**
 * Atuador de Iluminação. 
 * Conecta via TCP e altera o estado entre ACESA e APAGADA.
 */
public class Lampada {
    public static void main(String[] args) {
        try {
            String ipServidor = IPServidor.descobrirIPServidor();
            Socket conexao = new Socket(ipServidor, 55000);
            DataOutputStream saida = new DataOutputStream(conexao.getOutputStream());
            DataInputStream entrada = new DataInputStream(conexao.getInputStream());

            saida.writeUTF("ATUADOR:LAMPADA");
            System.out.println("Lâmpada conectada ao servidor...");

            while (true) {
                try {
                    String msg = entrada.readUTF();
                    String[] partes = msg.split(":");
                    String origemRaw = partes[0];
                    String estado = partes[1];

                    String origemExibicao = origemRaw.equals("AUTO") ? "Comando Automático - " : "Comando do " + origemRaw + " -";

                    if (estado.equalsIgnoreCase("true")) {
                        System.out.println(">>> " + origemExibicao + " Lâmpada ACESA");
                    } else {
                        System.out.println(">>> " + origemExibicao + " Lâmpada APAGADA");
                    }
                } catch (IOException e) {
                    System.out.println("Conexão perdida.");
                    break;
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}