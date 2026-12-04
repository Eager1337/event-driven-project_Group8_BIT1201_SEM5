package edu.limkokwing.marketflow;

import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import java.awt.*;
import java.util.Enumeration;

public final class App {
    private static final Color CANVAS = new Color(243, 246, 250);
    private static final Color INK = new Color(28, 43, 61);
    private static final Color TEAL = new Color(18, 105, 125);
    private static final Color LINE = new Color(220, 228, 236);

    private App() {}
    static void configureUI() throws Exception {
        for(UIManager.LookAndFeelInfo info:UIManager.getInstalledLookAndFeels()) {
            if(info.getName().equals("Nimbus")){UIManager.setLookAndFeel(info.getClassName());break;}
        }
        for(Enumeration<Object> keys=UIManager.getDefaults().keys();keys.hasMoreElements();) {
            Object key=keys.nextElement(); if(UIManager.get(key) instanceof Font)UIManager.put(key,new FontUIResource("SansSerif",Font.PLAIN,14));
        }
        UIManager.put("control", CANVAS);
        UIManager.put("Panel.background", CANVAS);
        UIManager.put("Label.foreground", INK);
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("TextField.foreground", INK);
        UIManager.put("TextField.caretForeground", TEAL);
        UIManager.put("TextField.selectionBackground", new Color(194, 225, 232));
        UIManager.put("TextField.selectionForeground", INK);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.foreground", INK);
        UIManager.put("Spinner.background", Color.WHITE);
        UIManager.put("Spinner.foreground", INK);
        UIManager.put("Button.background", Color.WHITE);
        UIManager.put("Button.foreground", INK);
        UIManager.put("Button.focus", new Color(142, 195, 206));
        UIManager.put("TabbedPane.background", CANVAS);
        UIManager.put("TabbedPane.foreground", INK);
        UIManager.put("TabbedPane.selected", Color.WHITE);
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.foreground", INK);
        UIManager.put("Table.gridColor", new Color(235, 239, 244));
        UIManager.put("Table.selectionBackground", TEAL);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("TableHeader.background", new Color(235, 240, 246));
        UIManager.put("TableHeader.foreground", new Color(60, 76, 95));
        UIManager.put("ScrollPane.border", BorderFactory.createLineBorder(LINE));
    }
    public static void main(String[] args) {
        if(args.length>0 && args[0].equals("--check-db")) {
            try{Database.configured().ping();System.out.println("Database connected; product schema is available.");}
            catch(Exception e){System.err.println("Database check failed: "+e.getMessage());System.exit(1);}
            return;
        }
        if(GraphicsEnvironment.isHeadless()) {System.err.println("MarketFlow needs a graphical desktop. Use mvn test for headless validation.");System.exit(1);}
        SwingUtilities.invokeLater(()->{
            try {
                configureUI();
                MainFrame frame=new MainFrame(new Store(Database.configured()));frame.setVisible(true);
            }catch(Exception e){JOptionPane.showMessageDialog(null,e.getMessage(),"MarketFlow setup required",JOptionPane.ERROR_MESSAGE);}
        });
    }
}
