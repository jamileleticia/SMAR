import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

/**
 * Representa a Fechadura eletrônica.
 * Diferencia-se por usar comandos textuais específicos ("ABRIR"/"FECHAR") em vez de booleanos.
 */
public class Fechadura {
    public static void main(String[] args) {
        try {
            String ipServidor = IPServidor.descobrirIPServidor();
            Socket conexao = new Socket(ipServidor, 55000);
            DataOutputStream saida = new DataOutputStream(conexao.getOutputStream());
            DataInputStream entrada = new DataInputStream(conexao.getInputStream());

            saida.writeUTF("ATUADOR:FECHADURA");
            System.out.println("Fechadura conectada ao servidor...");

            while (true) {
                try {
                    String msg = entrada.readUTF();
                    String[] partes = msg.split(":");
                    String origemRaw = partes[0];
                    String acao = partes[1];

                    String origemExibicao = origemRaw.equals("AUTO") ? "Comando Automático - " : "Comando do " + origemRaw + " -";

                    // Lógica baseada em strings de ação
                    if (acao.equalsIgnoreCase("ABRIR")) {
                        System.out.println(">>> " + origemExibicao + " Fechadura ABERTA");
                    } else {
                        System.out.println(">>> " + origemExibicao + " Fechadura FECHADA");
                    }
                } catch (IOException e) {
                    System.out.println("Conexão perdida.");
                    break;
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}