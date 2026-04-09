import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

/**
 * Representa o atuador de Alarme.
 * Conecta-se via TCP ao servidor e aguarda comandos para ativar ou desativar.
 */
public class Alarme {
    public static void main(String[] args) {
        try {
            // Descobre o IP do servidor na rede local automaticamente
            String ipServidor = IPServidor.descobrirIPServidor();
            // Estabelece conexão TCP na porta 55000
            Socket conexao = new Socket(ipServidor, 55000);
            DataOutputStream saida = new DataOutputStream(conexao.getOutputStream());
            DataInputStream entrada = new DataInputStream(conexao.getInputStream());

            // Identifica-se para o servidor como um atuador do tipo ALARME
            saida.writeUTF("ATUADOR:ALARME");
            System.out.println("Alarme conectado ao servidor...");

            while (true) {
                try {
                    // Aguarda o recebimento de uma mensagem do servidor (Bloqueante)
                    String msg = entrada.readUTF(); // Formato esperado: "ORIGEM:ESTADO"
                    String[] partes = msg.split(":");
                    String origemRaw = partes[0];
                    String estado = partes[1];

                    // Formata a origem para exibição amigável
                    String origemExibicao = origemRaw.equals("AUTO") ? "Comando Automático - " : "Comando do " + origemRaw + " -";

                    // Lógica de acionamento baseada no estado recebido
                    if (estado.equalsIgnoreCase("true")) {
                        System.out.println(">>> " + origemExibicao + " Alarme ATIVADO!");
                    } else {
                        System.out.println(">>> " + origemExibicao + " Alarme DESATIVADO");
                    }
                } catch (IOException e) {
                    System.out.println("Conexão perdida.");
                    break;
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}