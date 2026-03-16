package ui;

import javax.swing.*;
import javax.swing.plaf.ColorUIResource;
import java.awt.*;
import java.util.Enumeration;

public class Theme {


    /* ========= BACKGROUND ========= */

    public static final Color BG = new Color(12,16,30);

    public static final Color PANEL = new Color(20,28,48);

    public static final Color PANEL_2 = new Color(28,38,66);

    public static final Color BORDER = new Color(70,90,140);



    /* ========= TEXT ========= */

    public static final Color TEXT = new Color(235,240,255);

    public static final Color SUBTEXT = new Color(170,185,220);

    public static final Color MUTED = new Color(120,140,180);



    /* ========= ACCENT ========= */

    public static final Color ACCENT = new Color(120,90,255);

    public static final Color ACCENT_START = new Color(90,120,255);

    public static final Color ACCENT_END = new Color(170,80,255);

    public static final Color ACCENT_2 = new Color(48,210,150);

    public static final Color DANGER = new Color(255,90,90);



    /* ========= BUTTON ========= */

    public static final Color BTN_TEXT = Color.WHITE;



    /* ========= FONT ========= */

    public static final Font FONT_NORMAL = new Font("Segoe UI",Font.PLAIN,14);

    public static final Font FONT_BOLD = new Font("Segoe UI",Font.BOLD,14);

    public static final Font FONT_TITLE = new Font("Segoe UI",Font.BOLD,22);



    public static void install() {

        try {

            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());

        } catch (Exception ignored) {}



        Enumeration<Object> keys = UIManager.getDefaults().keys();



        while (keys.hasMoreElements()) {

            Object key = keys.nextElement();

            Object val = UIManager.get(key);



            if (val instanceof Font) {

                UIManager.put(key,FONT_NORMAL);

            }

        }



        /* ========= GLOBAL COLORS ========= */

        UIManager.put("Panel.background",new ColorUIResource(BG));

        UIManager.put("Label.foreground",new ColorUIResource(TEXT));



        UIManager.put("TextField.background",new ColorUIResource(PANEL_2));

        UIManager.put("TextField.foreground",new ColorUIResource(TEXT));



        UIManager.put("PasswordField.background",new ColorUIResource(PANEL_2));

        UIManager.put("PasswordField.foreground",new ColorUIResource(TEXT));



        UIManager.put("TextArea.background",new ColorUIResource(PANEL_2));

        UIManager.put("TextArea.foreground",new ColorUIResource(TEXT));



        UIManager.put("ScrollPane.background",new ColorUIResource(PANEL));

    }


}
