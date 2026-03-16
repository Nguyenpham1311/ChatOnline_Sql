package ui;

import client.ChatClient;
import common.Models;
import components.RoundedPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class AdminDialog {

    private final JFrame parent;
    private final ChatClient client;
    private final int myId;

    private JDialog dialog;
    private DefaultTableModel model;
    private JTable table;

    public AdminDialog(JFrame parent, ChatClient client, int myId) {
        this.parent = parent;
        this.client = client;
        this.myId = myId;
    }

    public void showWithUsers(DefaultListModel<String> userListModel){
        if (dialog == null) buildUI();

        model.setRowCount(0);
        for (int i = 0; i < userListModel.size(); i++) {
            String[] p = userListModel.get(i).split("\\|");

            model.addRow(new Object[]{
                    p[0],
                    p[1],
                    p[2],
                    p[3].equals("1") ? "Online" : "Offline"
            });
        }

        dialog.setVisible(true);
    }

    private void buildUI() {
        dialog = new JDialog(parent, "Admin - Quản lý người dùng", false);
        dialog.setSize(700, 420);
        dialog.setLocationRelativeTo(parent);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.setBorder(new EmptyBorder(12, 12, 12, 12));

        RoundedPanel card = new RoundedPanel(16, Theme.PANEL);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(12, 12, 12, 12));

        model = new DefaultTableModel(new Object[]{"ID", "Username", "Role", "Status"}, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(26);
        JButton btnDel = new JButton("Xóa user");
        btnDel.setBackground(Theme.DANGER);
        btnDel.setForeground(Color.WHITE);
        btnDel.setFocusPainted(false);
        btnDel.setBorderPainted(false);
        btnDel.setContentAreaFilled(false);
        btnDel.setOpaque(true);

        btnDel.addActionListener(e -> deleteSelected());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(btnDel);

        card.add(new JScrollPane(table), BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);

        root.add(card, BorderLayout.CENTER);
        dialog.setContentPane(root);
    }

    private void deleteSelected() {

        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(dialog, "Chọn user cần xóa");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());

        if (id == myId) {
            JOptionPane.showMessageDialog(dialog, "Không thể xóa chính mình");
            return;
        }

        int ok = JOptionPane.showConfirmDialog(
                dialog,
                "Xóa user id=" + id + "?",
                "Confirm",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (ok == JOptionPane.OK_OPTION) {

            // gửi lệnh lên server
            client.send("DELETE_USER|" + id);

            // xóa khỏi bảng UI
            model.removeRow(row);
        }
    }
}