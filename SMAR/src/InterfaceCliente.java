import java.io.*;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Interface de linha de comando para o usuário final.
 * Permite monitorar sensores em tempo real e enviar comandos manuais.
 */
public class InterfaceCliente {

    // Armazena localmente o último estado conhecido dos sensores recebidos do servidor
    private static Map<String, String> sensores = new HashMap<>();

    public static void main(String[] args) {
        try {
            String ipServidor = IPServidor.descobrirIPServidor();
            Socket conexao = new Socket(ipServidor, 55000);
            DataOutputStream saida = new DataOutputStream(conexao.getOutputStream());
            DataInputStream entrada = new DataInputStream(conexao.getInputStream());

            // Identifica-se como cliente para o servidor
            saida.writeUTF("CLIENTE");

            // THREAD DE MONITORAMENTO: Roda em background recebendo atualizações dos sensores
            new Thread(() -> {
                try {
                    while (true) {
                        String msg = entrada.readUTF();
                        if (msg.startsWith("MONITOR:")) {
                            // Atualiza o mapa local de sensores
                            String[] partes = msg.split(":");
                            sensores.put(partes[1], partes[2]);
                        }
                    }
                } catch (Exception e) {
                    System.out.println("Desconectado do servidor.");
                }
            }).start();

            Scanner sc = new Scanner(System.in);

            // Loop do Menu Principal (Interface de interação)
            while (true) {
                System.out.println("\n===== MENU PRINCIPAL =====");
                System.out.println("1 - Visualizar sensores");
                System.out.println("2 - Enviar comando");
                System.out.println("0 - Sair");
                System.out.print("Escolha: ");

                String opStr = sc.nextLine();
                int op = Integer.parseInt(opStr);

                switch (op) {
                    case 1:
                        menuSensores(sc);
                        break;
                    case 2:
                        menuComandos(sc, saida);
                        break;
                    case 0:
                        System.exit(0);
                        break;
                    default:
                        System.out.println("Opção inválida! Digite 0, 1 ou 2.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Submenu para escolher qual sensor monitorar
    private static void menuSensores(Scanner sc) {
        while (true) {
            System.out.println("\n--- ESCOLHA O SENSOR PARA MONITORAR ---");
            System.out.println("1 - Temperatura");
            System.out.println("2 - Presença");
            System.out.println("3 - Fumaça");
            System.out.println("0 - Voltar");
            System.out.print("Escolha: ");

            String opStr = sc.nextLine();
            int op = Integer.parseInt(opStr);

            switch (op) {
                case 1:
                    monitorarIndividualmente("TEMP", "Temperatura", "°C", sc);
                    break;
                case 2:
                    monitorarIndividualmente("PRESENCA", "Presença", "", sc);
                    break;
                case 3:
                    monitorarIndividualmente("FUMACA", "Fumaça", "", sc);
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Opção inválida.");
            }
        }
    }

    /**
     * Mostra o valor do sensor atualizando na mesma linha até que o usuário pressione ENTER.
     */
    private static void monitorarIndividualmente(String chaveSensor, String nomeExibicao, String unidade, Scanner sc) {
        System.out.println("\n>> Lendo " + nomeExibicao + " em tempo real...");
        System.out.println(">> Pressione ENTER para parar e voltar ao menu anterior.\n");

        AtomicBoolean rodando = new AtomicBoolean(true);

        // Thread para detectar a interrupção do monitoramento (tecla Enter)
        Thread detectorParada = new Thread(() -> {
            sc.nextLine();
            rodando.set(false);
        });
        detectorParada.start();

        while (rodando.get()) {
            String valor = sensores.getOrDefault(chaveSensor, "N/A");

            // Formatação visual: \r retorna o cursor ao início da linha
            if ((chaveSensor.equals("PRESENCA") || chaveSensor.equals("FUMACA")) && valor.equals("true")) {
                System.out.print("\r" + nomeExibicao + " Atual: Detectada            ");
            } else if ((chaveSensor.equals("PRESENCA") || chaveSensor.equals("FUMACA")) && valor.equals("false")) {
                System.out.print("\r" + nomeExibicao + " Atual: Não Detectada        ");
            } else {
                System.out.print("\r" + nomeExibicao + " Atual: " + valor + unidade + "      ");
            }

            try {
                Thread.sleep(500); // Frequência de atualização da tela
            } catch (InterruptedException e) {
                break;
            }
        }
        System.out.println("\nLeitura de " + nomeExibicao + " parada.");
    }

    // Submenu para envio de comandos manuais para os atuadores via TCP
    private static void menuComandos(Scanner sc, DataOutputStream saida) {
        while (true) {
            System.out.println("\n--- COMANDOS ---");
            System.out.println("1 - Ligar Ar-condicionado");
            System.out.println("2 - Desligar Ar-condicionado");
            System.out.println("3 - Ligar Lâmpada");
            System.out.println("4 - Desligar Lâmpada");
            System.out.println("5 - Destravar Fechadura");
            System.out.println("6 - Travar Fechadura");
            System.out.println("0 - Voltar");
            System.out.print("Escolha: ");

            String opStr = sc.nextLine();
            int op = Integer.parseInt(opStr);

            try {
                switch (op) {
                    case 1: saida.writeUTF("AR_CONDICIONADO:true"); break;
                    case 2: saida.writeUTF("AR_CONDICIONADO:false"); break;
                    case 3: saida.writeUTF("LAMPADA:true"); break;
                    case 4: saida.writeUTF("LAMPADA:false"); break;
                    case 5: saida.writeUTF("FECHADURA:ABRIR"); break;
                    case 6:
                        // Regra de segurança: impede trancar a porta se houver fumaça
                        if ("true".equalsIgnoreCase(sensores.get("FUMACA"))) {
                            System.out.println("Não é possível travar a fechadura. Fumaça detectada!");
                        } else {
                            saida.writeUTF("FECHADURA:FECHAR");
                        }
                        break;
                    case 0: return;
                    default: System.out.println("Opção inválida.");
                }
            } catch (IOException e) {
                System.out.println("Erro ao enviar comando.");
            }
        }
    }
}