package tetris.model;

import com.google.gson.Gson;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;

public class SocketClient {
    private final String host;
    private final int port;

    public SocketClient(final String host, final int port) {
        this.host = host;
        this.port = port;
    }

    public OpMove sendJsonObject(final Object o) {
        final Gson gson = new Gson();
        try (final Socket socket = new Socket(this.host, this.port)) {
            final PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);
            final BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            final String jsonMessage = gson.toJson(o);
            out.println(jsonMessage);
            final String jsonResponse = in.readLine();
            return gson.fromJson(jsonResponse, OpMove.class);
        }
        catch (final Exception e) {
            return null;
        }
    }

    public static OpMove sendObject(final Object o) {
        final SocketClient sc = new SocketClient("localhost", 3000);
        return sc.sendJsonObject(o);
    }
}
