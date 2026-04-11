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

## 📁 Estrutura de Diretórios
O projeto está organizado dentro do diretório principal SMAR, com a lógica centralizada na pasta src:

*   `/src` **(Diretório Principal de Código e Infra):**
    *   **Arquivos Java:** Todos os emuladores de sensores, atuadores e o servidor encontram-se neste diretório no default package para facilitar a compilação via Docker.
    *   **`Dockerfile:`** Define o ambiente baseado no **JDK 17 (Eclipse Temurin)** e realiza a compilação automática de todos os fontes `.java` para o diretório de execução do contêiner.
    *   **`docker-compose.yml:`** Orquestrador que define os serviços, nomes de imagens e perfis de rede.
   
---

### 🧩 Descrição dos Componentes (em `/src`)

*   **Servidor:** `Servidor.java`, `GerenciadorConexao.java` e `ReceptorUDP.java`. São responsáveis por centralizar a lógica, gerenciar as conexões TCP/UDP e executar as regras de automação.
*   **Descoberta:** `IPServidor.java`. Implementa o serviço de *Discovery* via UDP Broadcast, permitindo que os dispositivos localizem o servidor na rede sem configuração manual.
*   **Sensores (Emuladores):** `SensorTemperatura.java`, `SensorPresenca.java` e `SensorFumaca.java`. Simulam a coleta de dados do ambiente e enviam telemetria via UDP.
*   **Atuadores (Emuladores):** `Lampada.java`, `ArCondicionado.java`, `Fechadura.java` e `Alarme.java`. Recebem comandos de controle via TCP e alteram seu estado físico simulado.
*   **Aplicação:** `InterfaceCliente.java`. Interface interativa que permite ao usuário monitorar os sensores em tempo real e enviar comandos manuais aos atuadores.

---

## ⚙️ Arquitetura de Comunicação
*   **Porta 55000 (TCP):** Utilizada para o tráfego de controle (Atuadores e Interface Cliente). Garante a entrega dos comandos sem perdas.
*   **Porta 55001 (UDP):** Utilizada para o tráfego de telemetria (Sensores). Alta frequência de dados com baixa sobrecarga de rede.
*   **Porta 55005 (UDP Broadcast):** Utilizada para o *Service Discovery*, permitindo que os dispositivos encontrem o servidor na rede local sem configuração manual de IP.

---

## 🚀 Como Executar
Devido à necessidade de interatividade da interface do usuário e para evitar condições de corrida na rede, os serviços devem ser iniciados sequencialmente. Esta ordem é fundamental para garantir o sucesso do mecanismo de Service Discovery, pois uma inicialização simultânea pode fazer com que sensores e atuadores tentem localizar o servidor via UDP Broadcast antes que o serviço de anúncio de IP esteja totalmente operacional, resultando em falhas de conexão.

### 1. Navegue até o diretório dos arquivos
No terminal, acesse a pasta src localizada dentro do diretório principal do projeto:
```bash
cd "/caminho/para/pasta/SMAR/src"
```

### 2. Build da Imagem Local
O Docker irá compilar os fontes Java e configurar o ambiente. Como a instrução de compilação está vinculada ao serviço do servidor, execute:
```bash
docker-compose build servidor
```

### 3. Iniciar o Servidor Central
Abra um terminal dedicado e execute:
```bash
docker-compose run --rm servidor
```

### 4. Iniciar os Sensores
Abra novos terminais para os sensores (eles começarão a enviar dados imediatamente):
```bash
docker-compose run --rm sensor_temperatura
docker-compose run --rm sensor_presenca
docker-compose run --rm sensor_fumaca
```

### 5. Iniciar os Atuadores
Abra novos terminais para cada atuador que deseja simular:
```bash
docker-compose run --rm atuador_lampada
docker-compose run --rm atuador_ar_condicionado
docker-compose run --rm atuador_fechadura
docker-compose run --rm atuador_alarme
```

### 6. Iniciar a Interface do Usuário (Cliente)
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
