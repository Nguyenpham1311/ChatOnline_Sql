package components;

import javax.swing.*;
import java.awt.*;

public class RoundedPanel extends JPanel {


    private final int radius;
    private final Color bg;

    public RoundedPanel(int radius, Color bg) {

        this.radius = radius;
        this.bg = bg;

        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g){

        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        // shadow
        g2.setColor(new Color(0,0,0,60));
        g2.fillRoundRect(4,4,getWidth()-4,getHeight()-4,radius,radius);

        // panel
        g2.setColor(bg);
        g2.fillRoundRect(0,0,getWidth()-4,getHeight()-4,radius,radius);
    }


}
