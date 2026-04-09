import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Central de Monitoramento (Servidor Central).
 * Gerencia as conexões, mantém o estado da casa e executa as regras de automação.
 */
public class Servidor {
    // Mapas thread-safe para armazenar atuadores conectados, seus estados e sensores ativos
    public static Map<String, DataOutputStream> atuadores = new ConcurrentHashMap<>();
    public static List<DataOutputStream> clientes = new CopyOnWriteArrayList<>();
    public static Map<String, String> estadosAtuadores = new ConcurrentHashMap<>();
    public static Map<String, Long> sensoresAtivos = new ConcurrentHashMap<>();

    private static int totalUsuariosJaConectados = 0;

    // Gera IDs incrementais para os usuários que conectam
    public static synchronized int gerarProximoIdUsuario() {
        return ++totalUsuariosJaConectados;
    }

    public static void main(String[] args) {
        try {
            // Inicia o anúncio de presença na rede (Discovery)
            new IPServidor.AnunciadorServidor().start();
            // Inicia a escuta de sensores (UDP)
            new ReceptorUDP(55001).start();
            // Inicia a verificação de sensores que pararam de enviar dados
            monitorarSensores();

            // Abre o servidor TCP para Atuadores e Clientes
            ServerSocket servidorSocket = new ServerSocket(55000);
            System.out.println("Central de Monitoramento Online...");

            while (true) {
                Socket conexao = servidorSocket.accept();
                // Cria uma thread para cada nova conexão TCP
                new GerenciadorConexao(conexao).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * REGRAS DE AUTOMAÇÃO:
     * Define o comportamento inteligente da casa baseado nos inputs dos sensores.
     */
    public static void processarAutomacao(String sensor, String valor) {
        // Log de novo sensor detectado
        if (!sensoresAtivos.containsKey(sensor)) {
            System.out.println(">>> Sensor ATIVO: " + sensor);
        }
        sensoresAtivos.put(sensor, System.currentTimeMillis());

        switch (sensor.toUpperCase()) {
            case "PRESENCA":
                // Regra: Luz segue a presença (true = liga, false = desliga)
                enviarComando("LAMPADA", valor, "AUTO");
                break;

            case "TEMP":
                // Regra: Ar-condicionado liga acima de 24.2 e desliga abaixo de 23.8 (Histerese)
                double temp = Double.parseDouble(valor);
                String estadoAtual = estadosAtuadores.getOrDefault("AR_CONDICIONADO", "false");
                if (temp > 24.2 && estadoAtual.equals("false")) {
                    enviarComando("AR_CONDICIONADO", "true", "AUTO");
                } else if (temp < 23.8 && estadoAtual.equals("true")) {
                    enviarComando("AR_CONDICIONADO", "false", "AUTO");
                }
                break;

            case "FUMACA":
                // Regra de Segurança: Se houver fumaça, liga alarme e abre a porta para fuga.
                if (valor.equalsIgnoreCase("true")) {
                    enviarComando("ALARME", "true", "AUTO");
                    enviarComando("FECHADURA", "ABRIR", "AUTO");
                } else if (valor.equalsIgnoreCase("false") && "true".equals(estadosAtuadores.get("ALARME"))) {
                    // Quando a fumaça sai, restaura o alarme e tranca a casa
                    enviarComando("ALARME", "false", "AUTO");
                    enviarComando("FECHADURA", "FECHAR", "AUTO");
                }
                break;
        }
    }

    /**
     * Monitora se os sensores UDP pararam de enviar dados (Keep-alive de 5 segundos).
     */
    private static void monitorarSensores() {
        new Thread(() -> {
            while (true) {
                long agora = System.currentTimeMillis();
                for (String nomeSensor : sensoresAtivos.keySet()) {
                    if (agora - sensoresAtivos.get(nomeSensor) > 5000) {
                        System.out.println("<<< Sensor INATIVO: " + nomeSensor);
                        sensoresAtivos.remove(nomeSensor);
                    }
                }
                try { Thread.sleep(2000); } catch (Exception e) {}
            }
        }).start();
    }

    /**
     * Envia o comando físico para o atuador via o socket TCP aberto.
     * Evita re-enviar comandos se o dispositivo já estiver no estado desejado (otimização).
     */
    public static void enviarComando(String id, String acao, String origem) {
        DataOutputStream out = atuadores.get(id);
        if (out != null) {
            String ultimoEstado = estadosAtuadores.get(id);
            // Comandos manuais de usuário sempre são enviados; automáticos só se houver mudança de estado.
            if (ultimoEstado == null || !ultimoEstado.equals(acao) || origem.startsWith("USUARIO")) {
                try {
                    out.writeUTF(origem + ":" + acao);
                    estadosAtuadores.put(id, acao);
                } catch (IOException e) {
                    atuadores.remove(id);
                }
            }
        }
    }
}