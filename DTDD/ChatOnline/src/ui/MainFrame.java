package ui;

import client.ChatClient;
import components.RoundedBorder;
import components.RoundedPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import common.Models;
public class MainFrame {

    private final ChatClient client;
    private final int myId;
    private final String myName;
    private final String myRole;

    private JFrame frame;

    private DefaultListModel<String> userModel = new DefaultListModel<>();
    private DefaultListModel<String> filteredModel = new DefaultListModel<>();
    private JList<String> userList;
    private JTextField searchField;

    private JPanel chatArea;
    private JScrollPane chatScroll;
    private JTextField tfMsg;

    private JLabel chatTitle;

    private int peerId = -1;

    public MainFrame(ChatClient client,int myId,String myName,String myRole){
        this.client = client;
        this.myId = myId;
        this.myName = myName;
        this.myRole = myRole;
    }

    public void showUI(){

        frame = new JFrame("Chat OnLine");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(1150,680);
        frame.setLocationRelativeTo(null);

        frame.setUndecorated(false);

        // nền gradient
        JPanel root = new JPanel(new BorderLayout()){
            protected void paintComponent(Graphics g){
                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g;

                GradientPaint gp = new GradientPaint(
                        0,0,new Color(15,30,70),
                        getWidth(),getHeight(),new Color(30,60,120)
                );

                g2.setPaint(gp);
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };

        root.setBorder(new EmptyBorder(30,30,30,30));

        // CARD PANEL (form nổi)
        RoundedPanel card = new RoundedPanel(22,new Color(20,35,70));
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(20,20,20,20));

        card.add(buildTop(),BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(20,0));
        center.setOpaque(false);

        center.add(buildLeft(),BorderLayout.WEST);
        center.add(buildRight(),BorderLayout.CENTER);

        card.add(center,BorderLayout.CENTER);

        root.add(card,BorderLayout.CENTER);

        frame.setContentPane(root);
        frame.setVisible(true);

        client.send("LIST");
    }

    public void onServerLine(String line){

        String[] p = line.split("\\|",-1);
        if(p.length==0) return;

        switch(p[0]){

            case "USERS" ->{
                userModel.clear();
                filteredModel.clear();
            }

            case "USER" ->{

                String item = p[1]+"|"+p[2]+"|"+p[3]+"|"+p[4];

                userModel.addElement(item);
                filteredModel.addElement(item);
            }

            case "MSG" -> {

                int msgId = Integer.parseInt(p[1]);
                int fromId = Integer.parseInt(p[2]);
                int toId = Integer.parseInt(p[3]);

                String time = p[4];
                String content = new String(
                        Base64.getDecoder().decode(p[5]),
                        StandardCharsets.UTF_8
                );

                // nếu mình gửi
                if(fromId == myId){
                    addBubble(msgId,true,time,content);
                }

                // nếu người kia gửi
                if(fromId == peerId){
                    addBubble(msgId,false,time,content);
                }
            }
            case "HISTORY" ->{

                int msgId = Integer.parseInt(p[1]);
                int fromId = Integer.parseInt(p[2]);
                int toId = Integer.parseInt(p[3]);

                String time = p[4];
                String content = new String(Base64.getDecoder().decode(p[5]),StandardCharsets.UTF_8);

                int peer = (fromId==myId)?toId:fromId;

                if(peer==peerId){
                    addBubble(msgId,fromId==myId,time,content);
                }
            }
        }
    }

    private JPanel buildTop(){

        RoundedPanel top = new RoundedPanel(18,new Color(20,35,70));
        top.setLayout(new BorderLayout());
        top.setBorder(new EmptyBorder(15,20,15,20));

        JLabel brand = new JLabel("Chat OnLine");
        brand.setFont(new Font("Segoe UI",Font.BOLD,26));
        brand.setForeground(Color.WHITE);

        JLabel me = new JLabel("Logged in as "+myName);
        me.setForeground(new Color(200,210,255));

        JButton logout = new JButton("Logout");


        logout.setForeground(Color.WHITE);
        logout.setBackground(new Color(70,120,255));
        logout.setFocusPainted(false);

        logout.setBorderPainted(false);
        logout.setContentAreaFilled(false);
        logout.setOpaque(true);
        logout.setBorder(new RoundedBorder(16,new Color(70,120,255)));

        logout.addActionListener(e->{
            client.send("LOGOUT");
            client.close();
            System.exit(0);
        });

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        right.setOpaque(false);

        right.add(me);

        if(myRole.equals("ADMIN")){

            JButton btnAdmin = new JButton("Admin");

            btnAdmin.setFocusPainted(false);
            btnAdmin.setBackground(new Color(70,120,255));
            btnAdmin.setForeground(Color.WHITE);
            btnAdmin.setBackground(new Color(70,120,255));
            btnAdmin.setFocusPainted(false);

            btnAdmin.setBorderPainted(false);
            btnAdmin.setContentAreaFilled(false);
            btnAdmin.setOpaque(true);
            btnAdmin.addActionListener(e -> {

                AdminDialog admin = new AdminDialog(frame, client, myId);
                admin.showWithUsers(userModel);

            });

            right.add(btnAdmin);
        }

        right.add(logout);

        top.add(brand,BorderLayout.WEST);
        top.add(right,BorderLayout.EAST);

        return top;
    }

    private JPanel buildLeft(){

        RoundedPanel left = new RoundedPanel(18,new Color(20,35,70));
        left.setPreferredSize(new Dimension(300,0));
        left.setLayout(new BorderLayout(10,10));
        left.setBorder(new EmptyBorder(12,12,12,12));

        searchField = new JTextField();

        searchField.getDocument().addDocumentListener(new DocumentListener(){

            public void insertUpdate(DocumentEvent e){ filter(); }
            public void removeUpdate(DocumentEvent e){ filter(); }
            public void changedUpdate(DocumentEvent e){}

            private void filter(){

                String text = searchField.getText().toLowerCase();

                filteredModel.clear();

                for(int i=0;i<userModel.size();i++){

                    String user = userModel.get(i);

                    if(user.toLowerCase().contains(text)){
                        filteredModel.addElement(user);
                    }
                }

                if(text.isEmpty()){
                    userList.setModel(userModel);
                }else{
                    userList.setModel(filteredModel);
                }
            }
        });

        userList = new JList<>(userModel);
        userList.setBackground(new Color(20,35,70));
        userList.setForeground(Color.WHITE);

        userList.setCellRenderer(new DefaultListCellRenderer(){

            public Component getListCellRendererComponent(
                    JList<?> list,Object value,int index,
                    boolean isSelected,boolean cellHasFocus){

                JPanel panel = new JPanel(new BorderLayout());
                panel.setBackground(isSelected
                        ? new Color(40,60,110)
                        : new Color(20,35,70));

                String[] p = value.toString().split("\\|");

                JLabel name = new JLabel(p[1]);
                name.setForeground(Color.WHITE);

                JLabel dot = new JLabel("●");
                dot.setForeground(p[3].equals("1") ? Color.GREEN : Color.GRAY);

                panel.add(name,BorderLayout.WEST);
                panel.add(dot,BorderLayout.EAST);

                panel.setBorder(new EmptyBorder(8,12,8,12));

                return panel;
            }
        });

        userList.addListSelectionListener(e -> {

            if(e.getValueIsAdjusting()) return;

            String s = userList.getSelectedValue();
            if(s == null) return;

            String[] p = s.split("\\|");

            peerId = Integer.parseInt(p[0]);

            chatTitle.setText(p[1]);

            clearChat();

            client.send("HISTORY|" + peerId + "|0");

        });

        left.add(searchField,BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(userList);
        scroll.getViewport().setBackground(new Color(20,35,70));
        scroll.setBorder(null);

        left.add(scroll,BorderLayout.CENTER);

        return left;
    }

    private JPanel buildRight(){

        RoundedPanel right = new RoundedPanel(18,new Color(20,35,70));
        right.setLayout(new BorderLayout());
        right.setBorder(new EmptyBorder(12,12,12,12));

        chatTitle = new JLabel("No conversation selected yet");
        chatTitle.setForeground(Color.WHITE);

        chatArea = new JPanel();
        chatArea.setLayout(new BoxLayout(chatArea,BoxLayout.Y_AXIS));
        chatArea.setBackground(new Color(20,35,70));

        chatScroll = new JScrollPane(chatArea);
        chatScroll.setBorder(null);
        chatScroll.setBackground(new Color(20,35,70));
        chatScroll.getViewport().setBackground(new Color(20,35,70));



        JPanel input = new RoundedPanel(20,new Color(25,40,80));
        input.setPreferredSize(new Dimension(0,50));
        input.setLayout(new BorderLayout(8,0));
        input.setBorder(new EmptyBorder(6,10,6,6));

        tfMsg = new JTextField();
        tfMsg.setBorder(new EmptyBorder(0,10,0,0));
        tfMsg.setBorder(null);
        tfMsg.setOpaque(false);
        tfMsg.setForeground(Color.WHITE);
        tfMsg.setCaretColor(Color.WHITE);

        JButton send = new JButton("Send");
        send.setFont(new Font("Segoe UI",Font.BOLD,16));
        send.setPreferredSize(new Dimension(50,38));
        send.setFocusPainted(false);
        send.setBorder(null);
        send.setForeground(Color.WHITE);
        send.setBackground(new Color(80,130,220));
        send.setPreferredSize(new Dimension(45,36));

        send.addActionListener(e->sendMsg());
        tfMsg.addActionListener(e->sendMsg());

        input.add(tfMsg,BorderLayout.CENTER);
        input.add(send,BorderLayout.EAST);

        right.add(chatTitle,BorderLayout.NORTH);
        right.add(chatScroll,BorderLayout.CENTER);
        right.add(input,BorderLayout.SOUTH);

        return right;
    }

    private void sendMsg(){

        if(peerId<=0) return;

        String text = tfMsg.getText().trim();
        if(text.isEmpty()) return;

        String b64 = Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8));

        client.send("SEND|"+peerId+"|"+b64);

        tfMsg.setText("");
    }

    private void addBubble(int msgId, boolean mine,String time,String text){

        RoundedPanel bubble = new RoundedPanel(16,mine?new Color(110,160,255):new Color(40,60,110));

        JPopupMenu menu = new JPopupMenu();

        JMenuItem edit = new JMenuItem("Edit");
        JMenuItem delete = new JMenuItem("Delete");

        menu.add(edit);
        menu.add(delete);

        bubble.setComponentPopupMenu(menu);

        edit.addActionListener(e -> {

            String newText = JOptionPane.showInputDialog(frame,"Edit message:",text);

            if(newText != null){

                String b64 = Base64.getEncoder()
                        .encodeToString(newText.getBytes(StandardCharsets.UTF_8));

                client.send("EDIT|" + msgId + "|" + b64);
            }

        });

        delete.addActionListener(e -> {

            client.send("DELETE|" + msgId);

        });

        bubble.setBorder(new EmptyBorder(10,14,10,14));

        JLabel msg = new JLabel("<html>"+text+"<br><small>"+time+"</small></html>");
        msg.setForeground(Color.WHITE);

        bubble.add(msg);

        JPanel row = new JPanel(new FlowLayout(mine?FlowLayout.RIGHT:FlowLayout.LEFT));
        row.setOpaque(false);

        row.add(bubble);

        chatArea.add(row);
        chatArea.revalidate();

        SwingUtilities.invokeLater(()->{

            JScrollBar bar = chatScroll.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());

        });
    }

    private void clearChat(){

        chatArea.removeAll();
        chatArea.repaint();
        chatArea.revalidate();

    }
}