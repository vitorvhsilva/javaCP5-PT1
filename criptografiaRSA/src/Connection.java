import java.io.*;
import java.net.Socket;

public class Connection {
    private final Socket socket;
    private final BufferedReader in;
    private final BufferedWriter out;

    public Connection(Socket socket) throws IOException {
        this.socket = socket;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
        this.out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"));
    }

    public synchronized void sendLine(String line) throws IOException {
        out.write(line);
        out.newLine();
        out.flush();
    }

    public String receiveLine() throws IOException {
        return in.readLine();
    }

    public void close() {
        try { socket.close(); } catch (Exception ignored) {}
        try { in.close(); } catch (Exception ignored) {}
        try { out.close(); } catch (Exception ignored) {}
    }
}
