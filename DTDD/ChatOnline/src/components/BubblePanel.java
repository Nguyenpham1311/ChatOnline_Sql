package components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class BubblePanel extends RoundedPanel {


    private final JLabel text = new JLabel();
    private final JLabel time = new JLabel();

    public BubblePanel(int radius, Color bg, Color fg) {

        super(radius, bg);

        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(8,12,8,12));

        text.setForeground(fg);
        text.setFont(new Font("Segoe UI",Font.PLAIN,14));

        time.setForeground(new Color(220,220,240,150));
        time.setFont(new Font("Segoe UI",Font.PLAIN,11));

        add(text,BorderLayout.CENTER);
        add(time,BorderLayout.SOUTH);
    }

    public void setText(String s){

        text.setText(
                "<html><div style='max-width:260px;'>"
                        + escape(s)
                        + "</div></html>"
        );

    }

    public void setTime(String t){

        time.setText(t);

    }

    private String escape(String s){

        return s.replace("&","&amp;")
                .replace("<","&lt;")
                .replace(">","&gt;")
                .replace("\n","<br>");

    }


}
