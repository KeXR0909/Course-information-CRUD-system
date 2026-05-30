package client;
import util.ConfigReader;
import java.io.*;
import java.net.Socket;
import java.net.SocketTimeoutException;

public class ClientNetwork {
    
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private boolean connected = false;

    public boolean connect() {
        try {
            socket = new Socket(ConfigReader.getIP(), ConfigReader.getPort());
            socket.setSoTimeout(5000); // 5秒超时
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            connected = true;
            return true;
        } catch (IOException e) {
            System.err.println("Connection failed: " + e.getMessage());
            connected = false;
            return false;
        }
    }

    public String send(String request) {
        if (!connected || out == null || in == null) {
            return "ERROR: Not connected to server";
        }
        
        try {
            out.println(request);
            String response = in.readLine();
            return response != null ? response : "ERROR: Empty response from server";
        } catch (SocketTimeoutException e) {
            return "ERROR: Request timeout";
        } catch (IOException e) {
            return "ERROR: Communication error - " + e.getMessage();
        }
    }

    public void disconnect() {
        try {
            connected = false;
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null) socket.close();
        } catch (IOException e) {
            System.err.println("Disconnect error: " + e.getMessage());
        }
    }

    public boolean isConnected() {
        return connected;
    }
}
