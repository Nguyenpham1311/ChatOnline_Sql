package server;

import common.Protocol;
import dao.MessageDAO;
import dao.UserDAO;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServerSocket {

    private final int port;
    private final Map<Integer, ClientHandler> online = new ConcurrentHashMap<>();
    private final UserDAO userDAO = new UserDAO();
    private final MessageDAO msgDAO = new MessageDAO();

    public ChatServerSocket(int port) {
        this.port = port;
    }

    public void start() throws Exception {
        try (ServerSocket ss = new ServerSocket(port)) {
            System.out.println("ChatServerSocket listening on port " + port);
            while (true) {
                Socket s = ss.accept();
                ClientHandler h = new ClientHandler(s);
                new Thread(h).start();
            }
        }
    }

    private List<Integer> onlineIds() {
        return new ArrayList<>(online.keySet());
    }

    private void broadcastUsers() {
        try {
            var users = userDAO.listAll(onlineIds());
            for (ClientHandler h : online.values()) {
                // Gửi tiêu đề danh sách
                h.send(Protocol.USERS);
                for (var u : users) {
                    h.send(Protocol.USER + "|" + u.id + "|" + u.username + "|" +
                            u.role + "|" + (u.online ? "1" : "0"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private class ClientHandler implements Runnable {
        private final Socket socket;
        private BufferedReader in;
        private PrintWriter out;
        private int userId = -1;
        private String username = "";
        private String role = "USER";

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        // ✅ ĐÃ THÊM FLUSH Ở ĐÂY
        void send(String line) {
            if (out != null) {
                out.println(line);
                out.flush();
            }
        }

        @Override
        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
                out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);

                String line;
                while ((line = in.readLine()) != null) {
                    handle(line.trim());
                }
            } catch (Exception ignored) {
            } finally {
                cleanup();
            }
        }

        private void cleanup() {
            try {
                if (userId > 0) {
                    online.remove(userId);
                    try { userDAO.touchLastSeen(userId); } catch (Exception ignored) {}
                    broadcastUsers();
                }
            } catch (Exception ignored) {}
            try { socket.close(); } catch (Exception ignored) {}
        }

        private void ensureLogin() {
            if (userId <= 0) throw new RuntimeException("Not logged in");
        }

        private String timeNow() {
            return java.time.LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        }

        private String timeOf(Timestamp ts) {
            if (ts == null) return "";
            return ts.toLocalDateTime().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"));
        }

        private void handle(String raw) throws Exception {
            System.out.println("SERVER RECEIVED: " + raw);
            if (raw.isEmpty()) return;

            String[] p = raw.split("\\|", -1);
            String cmd = p[0];

            switch (cmd) {
                case Protocol.LOGIN -> {
                    if (p.length < 3) {
                        send(Protocol.ERR + "|Sai format LOGIN");
                        return;
                    }
                    var u = userDAO.login(p[1].trim(), p[2]);
                    if (u == null) {
                        send(Protocol.ERR + "|Sai tài khoản hoặc mật khẩu");
                        return;
                    }
                    userId = u.id;
                    username = u.username;
                    role = (u.role == null ? "USER" : u.role);
                    online.put(userId, this);
                    userDAO.touchLastSeen(userId);

                    // Phản hồi LOGIN thành công
                    send(Protocol.OK + "|" + Protocol.LOGIN + "|" + userId + "|" + username + "|" + role);
                    broadcastUsers();
                }

                case Protocol.REGISTER -> {
                    if (p.length < 4) {
                        send(Protocol.ERR + "|Sai format REGISTER");
                        return;
                    }
                    String user = p[1].trim();
                    String pw = p[2];
                    String email = p[3].trim();
                    if (user.isEmpty() || pw.isEmpty()) {
                        send(Protocol.ERR + "|Thiếu username/password");
                        return;
                    }
                    if (userDAO.usernameExists(user)) {
                        send(Protocol.ERR + "|Username đã tồn tại");
                        return;
                    }
                    userDAO.register(user, pw, email);
                    send(Protocol.OK + "|" + Protocol.REGISTER);
                }

                case Protocol.LIST -> {
                    ensureLogin();
                    broadcastUsers();
                }

                case Protocol.HISTORY -> {
                    ensureLogin();
                    if (p.length < 2) return;
                    int peerId = Integer.parseInt(p[1]);
                    var rows = msgDAO.history(userId, peerId, 80);
                    for (var r : rows) {
                        send(Protocol.HISTORY_ROW + "|" + peerId + "|" + r.senderId + "|" +
                                r.receiverId + "|" + timeOf(r.createdAt) + "|" + r.content);
                    }
                }

                case Protocol.SEND -> {

                    ensureLogin();

                    if (p.length < 3) {
                        send(Protocol.ERR + "|Sai format SEND");
                        return;
                    }

                    int peerId = Integer.parseInt(p[1]);
                    String b64 = p[2];

                    int msgId = msgDAO.insert(userId, peerId, b64);

                    String payload = Protocol.MSG + "|" + msgId + "|" + userId + "|" +
                            peerId + "|" + timeNow() + "|" + b64;

                    ClientHandler peer = online.get(peerId);

                    if (peer != null) peer.send(payload);
                    send(payload);

                }
                case "EDIT" -> {

                    ensureLogin();

                    int editId = Integer.parseInt(p[1]);
                    String content = p[2];

                    msgDAO.update(editId, content);

                }
                case "DELETE" -> {

                    ensureLogin();

                    int deleteId = Integer.parseInt(p[1]);

                    msgDAO.delete(deleteId);

                }


                case Protocol.LOGOUT -> {
                    send(Protocol.OK + "|" + Protocol.LOGOUT);
                    cleanup();
                }
                default -> send(Protocol.ERR + "|Unknown cmd: " + cmd);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        // Chạy Server ở port 9090
        new ChatServerSocket(9090).start();
    }
}