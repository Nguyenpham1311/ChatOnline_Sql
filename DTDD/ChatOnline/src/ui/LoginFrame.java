package ui;

import client.ChatClient;
import components.RoundedBorder;
import components.RoundedPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import common.Protocol;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
public class LoginFrame {

    private final ChatClient client;
    private final String host;
    private final int port;

    private JFrame frame;
    private JTextField tfUser;
    private JPasswordField tfPass;

    public LoginFrame(ChatClient client,String host,int port){
        this.client = client;
        this.host = host;
        this.port = port;
    }

    public void showUI(){

        frame = new JFrame("Chat Online");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(640,520);
        frame.setLocationRelativeTo(null);

        JPanel root = new JPanel(){
            protected void paintComponent(Graphics g){

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g;

                GradientPaint gp = new GradientPaint(
                        0,0,new Color(70,120,255),
                        getWidth(),getHeight(),new Color(170,80,255)
                );

                g2.setPaint(gp);
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };

        root.setLayout(new GridBagLayout());

        RoundedPanel card = new RoundedPanel(28,new Color(20,30,70));
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(480,460));

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(120,140,255),2,true),
                new EmptyBorder(35,5,35,30)
        ));

        JLabel title = new JLabel("Chat Online");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI",Font.BOLD,26));

        JLabel sub = new JLabel("Đăng nhập để bắt đầu chat realtime");
        sub.setForeground(new Color(200,210,255));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header,BoxLayout.Y_AXIS));

        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(sub);

        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        tfUser = createInput();
        tfPass = new JPasswordField();
        stylePassword(tfPass);

        JButton btnLogin = createGradientButton("Đăng nhập");

        // sự kiện đăng nhập
        btnLogin.addActionListener(e -> doLogin());

        JLabel bottom = new JLabel();
        bottom.setText("<html>Quên mật khẩu?  |  <u>Đăng ký tài khoản</u></html>");
        bottom.setForeground(new Color(180,200,255));
        bottom.setAlignmentX(Component.CENTER_ALIGNMENT);
        bottom.setHorizontalAlignment(SwingConstants.CENTER);
        bottom.setMaximumSize(new Dimension(300,25));
        bottom.setCursor(new Cursor(Cursor.HAND_CURSOR));

        bottom.addMouseListener(new MouseAdapter() {

            public void mouseEntered(MouseEvent e){
                bottom.setForeground(new Color(210,160,255));
            }

            public void mouseExited(MouseEvent e){
                bottom.setForeground(new Color(180,200,255));
            }

            public void mouseClicked(MouseEvent e){

                RegisterDialog dialog = new RegisterDialog(frame, client);
                dialog.showUI();

            }
        });
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(25,40,0,40));
        form.add(label("Username"));
        form.add(Box.createVerticalStrut(6));
        form.add(tfUser);

        form.add(Box.createVerticalStrut(14));

        form.add(label("Password"));
        form.add(Box.createVerticalStrut(6));
        form.add(tfPass);

        form.add(Box.createVerticalStrut(18));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnRow.setOpaque(false);
        btnRow.add(btnLogin);

        form.add(btnRow);
        form.add(Box.createVerticalStrut(16));
        form.add(bottom);

        card.add(header,BorderLayout.NORTH);
        card.add(form,BorderLayout.CENTER);

        root.add(card);

        frame.setContentPane(root);
        frame.setVisible(true);

        // kết nối server
        connectServer();
    }

    private void doLogin(){

        String username = tfUser.getText().trim();
        String password = new String(tfPass.getPassword());

        if(username.isEmpty() || password.isEmpty()){
            UIManager.put("OptionPane.background", Color.WHITE);
            UIManager.put("Panel.background", Color.WHITE);
            UIManager.put("OptionPane.messageForeground", Color.BLACK);
            JOptionPane.showMessageDialog(frame,"Nhập username và password");
            return;
        }

        // debug
        System.out.println("LOGIN SENT: " + username + " - " + password);

        client.send(Protocol.LOGIN + "|" + username + "|" + password);
    }

    private void connectServer(){

        try{

            client.connect(host,port,new ChatClient.Listener(){

                @Override
                public void onLine(String line){
                    SwingUtilities.invokeLater(() -> handleServer(line));
                }

                @Override
                public void onDisconnect(Exception e){
                    JOptionPane.showMessageDialog(frame,"Mất kết nối server");
                }
            });

        }catch(Exception e){

            JOptionPane.showMessageDialog(frame,"Không kết nối được server");
        }
    }

    private void handleServer(String msg){

        String[] p = msg.split("\\|",-1);

        if("ERR".equals(p[0])){
            JOptionPane.showMessageDialog(frame,p[1]);
            return;
        }

        if("OK".equals(p[0]) && "LOGIN".equals(p[1])){
            UIManager.put("OptionPane.background", Color.WHITE);
            UIManager.put("Panel.background", Color.WHITE);
            UIManager.put("OptionPane.messageForeground", Color.BLACK);
            JOptionPane.showMessageDialog(frame,"Đăng nhập thành công");
            int myId = Integer.parseInt(p[2]);
            String myName = p[3];
            String myRole = p[4];

            frame.dispose();

            MainFrame app = new MainFrame(client,myId,myName,myRole);

// CHUYỂN listener sang MainFrame
            client.setListener(new ChatClient.Listener() {

                @Override
                public void onLine(String line) {
                    SwingUtilities.invokeLater(() -> app.onServerLine(line));
                }

                @Override
                public void onDisconnect(Exception e) {
                    JOptionPane.showMessageDialog(null,"Mất kết nối server");
                }
            });

            app.showUI();
        }
    }

    private JLabel label(String text){

        JLabel lb = new JLabel(text);
        lb.setForeground(new Color(200,210,255));
        lb.setFont(new Font("Segoe UI",Font.BOLD,14));

        lb.setAlignmentX(Component.CENTER_ALIGNMENT);   // căn giữa

        return lb;
    }

    private JTextField createInput(){

        JTextField field = new JTextField();

        field.setFont(new Font("Segoe UI",Font.BOLD,15));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);

        field.setBackground(new Color(30,45,95));

        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(18,new Color(110,140,255)),
                new EmptyBorder(12,15,12,15)
        ));

        field.setMaximumSize(new Dimension(320,36));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);

        return field;
    }

    private void stylePassword(JPasswordField field){

        field.setFont(new Font("Segoe UI",Font.BOLD,15));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);

        field.setBackground(new Color(30,45,100));

        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(18,new Color(110,140,255)),
                new EmptyBorder(12,15,12,15)
        ));

        field.setMaximumSize(new Dimension(320,36));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    private JButton createGradientButton(String text){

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
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI",Font.BOLD,18));
        btn.setPreferredSize(new Dimension(170,38));

        return btn;
    }
}
