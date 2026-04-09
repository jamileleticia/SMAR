# Problema 1: A Rota das Coisas - Sistema de Monitoramento e Automação Residencial

**Autor:** Jamile Letícia Carneiro da Silva  
**Tutor:** Prof. Dr. José Amancio Macedo Santos  
**Disciplina:** MI - Conectividade e Redes  
**Instituição:** UEFS - Universidade Estadual de Feira de Santana  

---

## 📝 Descrição do Projeto
Este sistema foi desenvolvido para resolver o problema de alto acoplamento em redes de dispositivos IoT. Utilizando uma arquitetura de **Servidor Central**, a solução permite que sensores e atuadores operem de forma independente, enquanto o servidor gerencia a lógica de automação e a distribuição de dados para as interfaces dos usuários.

A solução suporta diferentes perfis de tráfego, utilizando protocolos específicos para cada necessidade: **UDP** para telemetria de sensores (priorizando velocidade) e **TCP** para comandos de controle (priorizando confiabilidade).

---

## 📁 Estrutura de Diretórios e Pacotes
O projeto foi desenvolvido em Java padrão, sem frameworks externos de mensageria, conforme as restrições do problema.

*   **Raiz do Projeto:**
    *   `Servidor.java`: Central de monitoramento e automação.
    *   `GerenciadorConexao.java`: Thread responsável pelas conexões TCP dos clientes/atuadores.
    *   `ReceptorUDP.java`: Thread responsável por ouvir os dados dos sensores via UDP.
    *   `IPServidor.java`: Classe utilitária para descoberta automática de IP (UDP Broadcast).
    *   `InterfaceCliente.java`: Interface iterativa para o usuário final.
    *   **Sensores (Emuladores):** `SensorTemperatura.java`, `SensorPresenca.java`, `SensorFumaca.java`.
    *   **Atuadores (Emuladores):** `Lampada.java`, `ArCondicionado.java`, `Fechadura.java`, `Alarme.java`.
    *   **Infraestrutura:** `Dockerfile` e `docker-compose.yml`.

---

## ⚙️ Arquitetura de Comunicação
*   **Porta 55000 (TCP):** Utilizada para o tráfego de controle (Atuadores e Interface Cliente). Garante a entrega dos comandos sem perdas.
*   **Porta 55001 (UDP):** Utilizada para o tráfego de telemetria (Sensores). Alta frequência de dados com baixa sobrecarga de rede.
*   **Porta 55005 (UDP Broadcast):** Utilizada para o *Service Discovery*, permitindo que os dispositivos encontrem o servidor na rede local sem configuração manual de IP.

---

## 🚀 Como Executar
Devido à necessidade de interatividade da interface do usuário e para evitar condições de corrida na rede, os serviços devem ser iniciados sequencialmente.

### 1. Build da Imagem Local
O Docker irá compilar os fontes Java e configurar o ambiente. Como a instrução de compilação está vinculada ao serviço do servidor, execute:
```bash
docker-compose build servidor
```

### 2. Iniciar o Servidor Central
Abra um terminal dedicado e execute:
```bash
docker-compose run --rm servidor
```

### 3. Iniciar os Atuadores
Abra novos terminais para cada atuador que deseja simular:
```bash
docker-compose run --rm atuador_lampada
docker-compose run --rm atuador_ar_condicionado
docker-compose run --rm atuador_fechadura
docker-compose run --rm atuador_alarme
```

### 4. Iniciar os Sensores
Abra novos terminais para os sensores (eles começarão a enviar dados imediatamente):
```bash
docker-compose run --rm sensor_temperatura
docker-compose run --rm sensor_presenca
docker-compose run --rm sensor_fumaca
```

### 5. Iniciar a Interface do Usuário (Cliente)
Para monitorar em tempo real e enviar comandos manuais:
```bash
docker-compose run --rm usuario
```

---

## 🤖 Lógica de Automação Implementada
O Servidor Central processa os dados dos sensores e executa ações automáticas nos atuadores:
1.  **Controle de Iluminação:** A Lâmpada acende ao detectar presença e apaga após a inatividade.
2.  **Climatização:** O Ar-condicionado é ligado se a temperatura exceder 24.2°C e desligado ao baixar de 23.8°C.
3.  **Segurança de Incêndio:** Ao detectar fumaça, o Alarme é disparado e a Fechadura é aberta automaticamente. Durante o estado crítico de fumaça, o travamento manual da fechadura é bloqueado.

---

## 🛠️ Configurações do Docker
*   **Imagens:** O sistema utiliza a imagem base `openjdk:17-jdk-slim` para compilação interna dos arquivos `.java`.
*   **Rede:** Configurado em `network_mode: "host"` para permitir que o tráfego de Broadcast UDP de descoberta funcione entre os diversos contêineres e a rede local do laboratório.
*   **Interatividade:** O serviço `usuario` possui as flags `stdin_open: true` e `tty: true` para permitir a navegação pelos menus via terminal.

---

## 📌 Regras de Uso
*   Sempre inicie o **Servidor** antes dos demais componentes.
*   Utilize o comando `run --rm` conforme as instruções para garantir que o menu do usuário receba as entradas do teclado corretamente.
*   Para encerrar um serviço, utilize `Ctrl+C`. O parâmetro `--rm` garantirá a limpeza dos contêineres encerrados.
