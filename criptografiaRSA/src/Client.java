import java.io.IOException;
import java.math.BigInteger;
import java.net.Socket;
import java.util.Scanner;

public class Client {
    public static void main(String[] args) throws Exception {
        String host = "localhost";
        int port = 5000;
        if (args.length >= 1) host = args[0];
        if (args.length >= 2) port = Integer.parseInt(args[1]);

        System.out.println("=== CLIENTE RSA TCP ===");
        Socket socket = new Socket(host, port);
        System.out.println("Conectado ao servidor: " + host + ":" + port);
        Connection conn = new Connection(socket);

        RSA rsa = new RSA();
        System.out.println(rsa);

        String serverPub = conn.receiveLine();
        if (serverPub == null || !serverPub.startsWith("PUB:")) {
            System.err.println("Chave publica do servidor inválida.");
            conn.close();
            return;
        }
        String[] st = serverPub.split(":");
        BigInteger serverN = new BigInteger(st[1]);
        BigInteger serverE = new BigInteger(st[2]);
        System.out.println("Recebida chave publica do servidor: n=" + serverN + " e=" + serverE);

        String myPub = "PUB:" + rsa.getN().toString() + ":" + rsa.getE().toString();
        conn.sendLine(myPub);
        System.out.println("Chave publica enviada ao servidor.");

        Thread reader = new Thread(() -> {
            try {
                String line;
                while ((line = conn.receiveLine()) != null) {
                    if (line.startsWith("MSG:")) {
                        String payload = line.substring(4);
                        String decrypted = rsa.decryptString(payload);
                        System.out.println("[Servidor -> Cliente] Mensagem: " + decrypted);
                    } else if (line.equals("BYE")) {
                        System.out.println("Servidor encerrou a conexão.");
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
            String enc = rsa.encryptString(text, serverE, serverN);
            conn.sendLine("MSG:" + enc);
            System.out.println("[Cliente] Mensagem criptografada enviada.");
        }

        conn.close();
        System.out.println("Cliente finalizado.");
    }
}
