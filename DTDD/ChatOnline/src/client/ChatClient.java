package client;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ChatClient {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private volatile Listener listener;

    public interface Listener {
        void onLine(String line);
        void onDisconnect(Exception e);
    }

    public void connect(String host, int port, Listener listener) throws Exception {

        this.listener = listener;

        try {
            System.out.println("Đang kết nối tới: " + host + ":" + port);

            socket = new Socket(host, port);

            in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8)
            );

            out = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8),
                    true
            );

            System.out.println("Kết nối server thành công!");

        } catch (Exception e) {
            System.err.println("Lỗi khi connect:");
            e.printStackTrace();
            throw e;   // QUAN TRỌNG: ném lại để LoginFrame bắt
        }

        Thread t = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    Listener l = this.listener;
                    if (l != null) l.onLine(line);
                }
            } catch (Exception e) {
                Listener l = this.listener;
                if (l != null) l.onDisconnect(e);
            }
        }, "client-reader");

        t.setDaemon(true);
        t.start();
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void send(String s) {
        if (out != null) {
            out.println(s);
            out.flush(); // thêm dòng :)
        }
    }

    public void close() {
        try {
            if (socket != null) socket.close();
        } catch (Exception ignored) {}
    }
}