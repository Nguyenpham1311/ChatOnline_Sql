package app;

import client.ChatClient;
import ui.LoginFrame;
import ui.Theme;

import javax.swing.*;

public class MainClient {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Theme.install(); // theme cần thiết
            ChatClient client = new ChatClient();
            new LoginFrame(client, "localhost", 9090).showUI();
        });
    }
}

