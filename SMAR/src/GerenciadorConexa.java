import java.io.*;
import java.net.Socket;

/**
 * Thread criada pelo Servidor para cada nova conexão TCP.
 * Responsável por tratar a comunicação individual de cada Atuador ou Cliente.
 */
public class GerenciadorConexao extends Thread {
    private Socket socket;
    private String idDispositivo = "Desconhecido";
    private int meuIdUsuario = 0;
    private DataOutputStream saida;

    public GerenciadorConexao(Socket socket) { this.socket = socket; }

    @Override
    public void run() {
        try {
            DataInputStream entrada = new DataInputStream(socket.getInputStream());
            this.saida = new DataOutputStream(socket.getOutputStream());

            // A primeira mensagem recebida define se é um ATUADOR ou um CLIENTE
            String id = entrada.readUTF();
            this.idDispositivo = id;

            if (id.startsWith("ATUADOR:")) {
                // Se for atuador, registra o fluxo de saída no mapa global do servidor
                String nome = id.split(":")[1];
                Servidor.atuadores.put(nome, saida);
                System.out.println(">>> Dispositivo CONECTADO: " + nome);

                // Mantém a conexão viva enquanto o socket estiver aberto
                while (entrada.read() != -1);

            } else if (id.equals("CLIENTE")) {
                // Se for cliente (interface usuário), registra na lista de clientes para monitoramento
                this.meuIdUsuario = Servidor.gerarProximoIdUsuario();
                Servidor.clientes.add(saida);
                System.out.println(">>> Usuário #" + meuIdUsuario + " CONECTADO.");

                // Loop para receber comandos manuais vindos da interface do usuário
                while (true) {
                    String cmd = entrada.readUTF(); // Formato: "DISPOSITIVO:AÇÃO"
                    String[] partes = cmd.split(":");
                    // Repassa o comando para o atuador correspondente
                    Servidor.enviarComando(partes[0], partes[1], "USUARIO #" + meuIdUsuario);
                }
            }
        } catch (IOException e) {
            // Erro de leitura/escrita geralmente significa desconexão
        } finally {
            // Limpeza ao desconectar
            if (idDispositivo.equals("CLIENTE")) {
                System.out.println("<<< Usuário #" + meuIdUsuario + " DESCONECTADO.");
                Servidor.clientes.remove(saida);
            } else if (idDispositivo.startsWith("ATUADOR:")) {
                String nome = idDispositivo.split(":")[1];
                System.out.println("<<< Dispositivo DESCONECTADO: " + nome);
                Servidor.atuadores.remove(nome);
            }
            try { socket.close(); } catch (IOException e) {}
        }
    }
}
