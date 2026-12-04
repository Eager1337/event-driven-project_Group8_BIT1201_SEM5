package edu.limkokwing.marketflow;

import javax.swing.*;
import java.awt.*;

/**
 * Base class for every MarketFlow button (inheritance: PosButton extends JButton).
 * Subclasses override baseColor(), textColor() and roleDescription(); paintComponent()
 * calls those methods, so each subclass draws itself differently (polymorphism).
 */
public abstract class PosButton extends JButton {
    private static final long serialVersionUID = 1L;
    private static final int ARC = 12;

    protected PosButton(String text, int mnemonic) {
        super(text);
        setMnemonic(mnemonic);
        setContentAreaFilled(false);   // we paint our own rounded background
        setOpaque(false);
        setFocusPainted(false);        // we draw our own, more visible focus ring
        setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        getAccessibleContext().setAccessibleName(text);
        getAccessibleContext().setAccessibleDescription(roleDescription() + ": " + text);
    }

    /** Fill colour of the button. Each subclass must decide. */
    protected abstract Color baseColor();

    /** Short description read by screen readers, e.g. "Main action". */
    protected abstract String roleDescription();

    /** Text colour; white by default, overridden by light buttons. */
    protected Color textColor() { return Color.WHITE; }

    /** Text colour stays readable even when high-contrast mode recolours the window. */
    @Override public Color getForeground() { return textColor(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        ButtonModel m = getModel();
        Color fill = !isEnabled() ? new Color(190, 196, 204)
                : m.isPressed() ? baseColor().darker()
                : m.isRollover() ? blend(baseColor(), Color.WHITE, 0.15f)
                : baseColor();
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
        g2.setColor(fill.darker());   // thin outline keeps light buttons visible
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, ARC, ARC);
        if (isFocusOwner()) {   // visible keyboard focus (accessibility)
            g2.setColor(new Color(142, 195, 206));
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, ARC, ARC);
        }
        g2.dispose();
        super.paintComponent(g);   // let Swing paint the text and mnemonic underline
    }

    private static Color blend(Color a, Color b, float t) {
        return new Color(Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** Main action of a screen: Add to cart, Complete sale, New product. */
    public static final class PrimaryButton extends PosButton {
        private static final long serialVersionUID = 1L;
        public PrimaryButton(String text, int mnemonic) { super(text, mnemonic); }
        @Override protected Color baseColor() { return new Color(18, 105, 125); }
        @Override protected String roleDescription() { return "Main action"; }
    }

    /** Actions that remove or hide data: Archive, Remove item, Clear cart. */
    public static final class DangerButton extends PosButton {
        private static final long serialVersionUID = 1L;
        public DangerButton(String text, int mnemonic) { super(text, mnemonic); }
        @Override protected Color baseColor() { return new Color(173, 59, 58); }
        @Override protected String roleDescription() { return "Removes or hides data, asks for confirmation"; }
    }

    /** Everyday secondary actions: Edit, Refresh, Export, Close. */
    public static final class NeutralButton extends PosButton {
        private static final long serialVersionUID = 1L;
        public NeutralButton(String text, int mnemonic) { super(text, mnemonic); }
        @Override protected Color baseColor() { return new Color(248, 250, 252); }
        @Override protected Color textColor() { return new Color(28, 43, 61); }
        @Override protected String roleDescription() { return "Action"; }
    }
}
