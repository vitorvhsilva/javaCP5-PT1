# Aplicativo Cliente-Servidor com Criptografia RSA

Este projeto implementa uma **aplicação Cliente-Servidor** em **Java**, que realiza comunicação bidirecional via **Sockets TCP**, utilizando **criptografia RSA** para proteger as mensagens trocadas entre Cliente e Servidor.

O sistema demonstra as principais etapas de um canal seguro:
1. Conexão TCP entre Cliente e Servidor  
2. Geração e troca de chaves públicas  
3. Criptografia e descriptografia de mensagens  
4. Comunicação bidirecional segura  
5. Encerramento da conexão  

---
## Integrantes

Vitor Hugo da Silva - RM558961

---

## Algoritmo RSA Utilizado

Foram utilizados números primos distintos para gerar as chaves RSA, conforme orientado em aula.

| Valor | Descrição |
|-------|------------|
| **p** | 41 |
| **q** | 53 |
| **N = p × q** | 2173 |
| **φ(N) = (p−1)(q−1)** | 2080 |
| **e (expoente público)** | 3 |
| **d (inverso multiplicativo de e mod φ(N))** | **1387** |

🔑 **Chaves finais:**
- **Chave pública (N, e):** (2173, 3) — usada para **criptografar**  
- **Chave privada (N, d):** (2173, 1387) — usada para **descriptografar**

Esses valores foram **validados** com o simulador da **Drexel University (RSA Express Encryption-Decryption Calculator)**.

---

## Estrutura de Arquivos

```bash
criptografiaRSA/
│
├── Client.java         # Código do cliente TCP (envia e recebe mensagens criptografadas)
├── Server.java         # Código do servidor TCP (escuta, aceita e responde mensagens)
├── Connection.java     # Classe auxiliar que gerencia a conexão via socket
├── RSA.java            # Implementação da lógica de criptografia RSA (p, q, e fixos)
└── README.md           # Este arquivo de documentação
```

## Compilação e Execução

### Compilar o código

```bash
# Acesse o diretório onde estão os arquivos do projeto
cd C:\Users\labsfiap\Downloads\criptografiaRSA

# Compile todos os arquivos Java de uma vez
javac *.java

# Após executar, os arquivos compilados (.class) serão criados automaticamente.
# Exemplo de resultado esperado:
# Client.class
# Server.class
# Connection.class
# RSA.class
```

### Executar o Servidor
```bash
# Inicie o servidor na porta padrão (5000)
java Server

# OU, se desejar definir uma porta específica (ex: 5001)
java Server 5001
```

Dica:
Ao iniciar, o servidor exibirá no console as chaves RSA geradas automaticamente (p, q, n, φ(n), e, d).
Esses valores são usados para criptografar e descriptografar as mensagens recebidas.

### Executar o Cliente
```bash
# Execute o cliente, conectando ao servidor local
java Client localhost 5000

# Caso o servidor esteja em outro computador:
java Client 192.168.0.10 5000
```

Ao iniciar o cliente:

1 - Ele exibirá suas próprias chaves RSA.

2 - Receberá a chave pública do servidor.

3 - Começará o loop de envio e recebimento de mensagens seguras.

### Fluxo de Comunicação

1 - Servidor inicia e aguarda conexões.

2 - Cliente conecta ao servidor via socket TCP.

3 - Servidor envia sua chave pública (N, e) ao cliente.

4 - Cliente gera sua chave e envia sua chave pública de volta.

5 - Ambos agora podem criptografar mensagens com a chave pública do outro lado.

6 - Ao receber, cada lado usa sua chave privada (d) para descriptografar.

7 - O ciclo continua até que um deles envie "exit", encerrando a sessão.

### Encerrando a Conexão
Orientações sobre como finalizar corretamente o programa

Para encerrar o programa de forma segura:

No cliente, digite:

exit

Isso enviará o comando "BYE" ao servidor.

O servidor reconhece o comando e fecha automaticamente a conexão.

Ambos os programas terminam a execução sem erro.
