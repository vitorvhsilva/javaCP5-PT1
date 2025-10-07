import java.io.IOException;
import java.math.BigInteger;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

public class Server {
    public static void main(String[] args) throws Exception {
        int port = 5000;
        if (args.length >= 1) port = Integer.parseInt(args[0]);

        System.out.println("=== SERVIDOR RSA TCP ===");
        System.out.println("Aguardando conexao na porta " + port + "...");

        try (ServerSocket ss = new ServerSocket(port)) {
            Socket s = ss.accept();
            System.out.println("Cliente conectado: " + s.getRemoteSocketAddress());
            Connection conn = new Connection(s);

            RSA rsa = new RSA();
            System.out.println(rsa);

            String pub = "PUB:" + rsa.getN().toString() + ":" + rsa.getE().toString();
            conn.sendLine(pub);
            System.out.println("Chave publica enviada ao cliente.");

            String clientPubLine = conn.receiveLine();
            if (clientPubLine == null || !clientPubLine.startsWith("PUB:")) {
                System.err.println("Chave publica do cliente inválida.");
                conn.close();
                return;
            }
            String[] tokens = clientPubLine.split(":");
            BigInteger clientN = new BigInteger(tokens[1]);
            BigInteger clientE = new BigInteger(tokens[2]);
            System.out.println("Recebida chave publica do cliente: n=" + clientN + " e=" + clientE);

            Thread reader = new Thread(() -> {
                try {
                    String line;
                    while ((line = conn.receiveLine()) != null) {
                        if (line.startsWith("MSG:")) {
                            String payload = line.substring(4);
                            String decrypted = rsa.decryptString(payload);
                            System.out.println("[Cliente -> Servidor] Mensagem: " + decrypted);
                        } else if (line.equals("BYE")) {
                            System.out.println("Cliente encerrou a conexão.");
                            break;
                        }
                    }
                } catch (IOException e) {
                    System.out.println("Conexão encerrada.");
                }
            });
            reader.start();

            Scanner scanner = new Scanner(System.in, "UTF-8");
            System.out.println("Digite mensagens para enviar (ou 'exit' para sair):");

            while (true) {
                String text = scanner.nextLine();
                if (text.equalsIgnoreCase("exit")) {
                    conn.sendLine("BYE");
                    break;
                }
                String enc = rsa.encryptString(text, clientE, clientN);
                conn.sendLine("MSG:" + enc);
                System.out.println("[Servidor] Mensagem criptografada enviada.");
            }

            conn.close();
            System.out.println("Servidor finalizado.");
        }
    }
}
