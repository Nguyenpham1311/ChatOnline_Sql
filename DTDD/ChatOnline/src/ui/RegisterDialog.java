package ui;

import client.ChatClient;
import components.RoundedBorder;
import components.RoundedPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RegisterDialog {

    private final JFrame parent;
    private final ChatClient client;

    private JDialog dialog;
    private JTextField tfUser;
    private JPasswordField tfPass;
    private JTextField tfEmail;
    private JLabel lbMsg;

    public RegisterDialog(JFrame parent, ChatClient client) {
        this.parent = parent;
        this.client = client;
    }

    public void showUI() {

        dialog = new JDialog(parent, "Đăng ký", true);
        dialog.setSize(520,520);
        dialog.setLocationRelativeTo(parent);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.setBorder(new EmptyBorder(20,20,20,20));

        RoundedPanel card = new RoundedPanel(22,Theme.PANEL);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(28,28,28,28));

        /* ================= HEADER ================= */

        JLabel title = new JLabel("Đăng ký tài khoản");
        title.setForeground(Theme.TEXT);
        title.setFont(new Font("Segoe UI",Font.BOLD,22));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Tạo tài khoản để chat");
        sub.setForeground(Theme.SUBTEXT);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel head = new JPanel();
        head.setLayout(new BoxLayout(head,BoxLayout.Y_AXIS));
        head.setOpaque(false);

        head.add(title);
        head.add(Box.createVerticalStrut(6));
        head.add(sub);

        /* ================= INPUT ================= */

        tfUser = new JTextField();
        tfPass = new JPasswordField();
        tfEmail = new JTextField();

        styleField(tfUser);
        styleField(tfPass);
        styleField(tfEmail);

        /* ================= BUTTON ================= */

        JButton btnCreate = gradientButton("Tạo tài khoản");
        JButton btnCancel = grayButton("Hủy");

        btnCreate.addActionListener(e -> doRegister());
        btnCancel.addActionListener(e -> dialog.dispose());

        JPanel rowBtn = new JPanel(new FlowLayout(FlowLayout.CENTER,20,0));
        rowBtn.setOpaque(false);
        rowBtn.add(btnCreate);
        rowBtn.add(btnCancel);

        /* ================= MESSAGE ================= */

        lbMsg = new JLabel(" ");
        lbMsg.setForeground(Theme.DANGER);
        lbMsg.setAlignmentX(Component.CENTER_ALIGNMENT);

        /* ================= BOTTOM TEXT ================= */

        JLabel bottom = new JLabel("Bạn đã có tài khoản?   |   Quên mật khẩu?");
        bottom.setForeground(Theme.SUBTEXT);
        bottom.setAlignmentX(Component.CENTER_ALIGNMENT);

        /* ================= FORM ================= */

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(24,0,0,0));

        form.add(label("Username"));
        form.add(Box.createVerticalStrut(6));
        form.add(tfUser);

        form.add(Box.createVerticalStrut(14));

        form.add(label("Password"));
        form.add(Box.createVerticalStrut(6));
        form.add(tfPass);

        form.add(Box.createVerticalStrut(14));

        form.add(label("Email"));
        form.add(Box.createVerticalStrut(6));
        form.add(tfEmail);

        form.add(Box.createVerticalStrut(20));

        form.add(rowBtn);
        form.add(Box.createVerticalStrut(10));
        form.add(lbMsg);

        form.add(Box.createVerticalStrut(20));
        form.add(bottom);

        /* ================= ADD ================= */

        card.add(head,BorderLayout.NORTH);
        card.add(form,BorderLayout.CENTER);

        root.add(card,BorderLayout.CENTER);

        dialog.setContentPane(root);
        dialog.setVisible(true);
    }

    private void doRegister() {

        String u = tfUser.getText().trim();
        String pw = new String(tfPass.getPassword());
        String email = tfEmail.getText().trim();

        if(u.isEmpty() || pw.isEmpty()){
            lbMsg.setText("Nhập username/password");
            return;
        }

        lbMsg.setText(" ");
        client.send("REGISTER|" + u + "|" + pw + "|" + email);
        dialog.dispose();
    }

    /* ================= LABEL ================= */

    private JLabel label(String s){
        JLabel l = new JLabel(s);
        l.setForeground(Theme.SUBTEXT);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    /* ================= INPUT STYLE ================= */

    private void styleField(JTextField f){

        f.setBackground(Theme.PANEL_2);
        f.setForeground(Theme.TEXT);
        f.setCaretColor(Theme.TEXT);

        f.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(14,Theme.BORDER),
                new EmptyBorder(12,14,12,14)
        ));

        f.setMaximumSize(new Dimension(360,42));
        f.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    /* ================= BUTTON STYLE ================= */

    private JButton gradientButton(String text){

        JButton btn = new JButton(text){

            protected void paintComponent(Graphics g){

                Graphics2D g2 = (Graphics2D) g.create();

                GradientPaint gp = new GradientPaint(
                        0,0,new Color(70,150,255),
                        getWidth(),getHeight(),new Color(200,80,255)
                );

                g2.setPaint(gp);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),40,40);

                g2.dispose();

                super.paintComponent(g);
            }
        };

        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI",Font.BOLD,16));
        btn.setPreferredSize(new Dimension(170,42));

        return btn;
    }

    private JButton grayButton(String text){

        JButton btn = new JButton(text){

            protected void paintComponent(Graphics g){

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setColor(new Color(70,80,120));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),40,40);

                g2.dispose();

                super.paintComponent(g);
            }
        };

        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);

        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI",Font.BOLD,16));
        btn.setPreferredSize(new Dimension(170,42));

        return btn;
    }
}