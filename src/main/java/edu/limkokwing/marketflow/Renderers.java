package edu.limkokwing.marketflow;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Custom table cell renderers.
 * Inheritance: DefaultTableCellRenderer -> PosCellRenderer -> StatusCellRenderer / MoneyCellRenderer.
 * Polymorphism: JTable only knows the TableCellRenderer interface; at run time it calls the
 * overridden decorate() of whichever subclass is installed on the column.
 */
public final class Renderers {
    private Renderers() {}

    /** Template method: shared padding/font, then the subclass decorates the cell. */
    public abstract static class PosCellRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                                 boolean focused, int row, int column) {
            setForeground(null);   // forget the colour used for the previous cell
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            label.setFont(table.getFont());
            label.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            decorate(label, value, selected, table);
            return label;
        }

        /** Each subclass changes text, colour or alignment for its own kind of value. */
        protected abstract void decorate(JLabel label, Object value, boolean selected, JTable table);

        /** True when high-contrast (dark background) mode is on, so colours can be lightened. */
        protected static boolean darkBackground(JTable table) {
            Color bg = table.getBackground();
            return bg != null && (bg.getRed() * 299 + bg.getGreen() * 587 + bg.getBlue() * 114) / 1000 < 128;
        }
    }

    /** Status column: symbol + text + colour, so meaning never depends on colour alone. */
    public static final class StatusCellRenderer extends PosCellRenderer {
        private static final long serialVersionUID = 1L;
        static final Color LOW = new Color(165, 45, 50), ARCHIVED = new Color(104, 120, 139), OK = new Color(21, 115, 80);

        @Override protected void decorate(JLabel label, Object value, boolean selected, JTable table) {
            String status = String.valueOf(value);
            boolean dark = darkBackground(table);
            switch (status) {
                case "Low stock" -> style(label, "\u25B2 Low stock", Font.BOLD, dark ? new Color(255, 160, 160) : LOW, selected);
                case "Archived" -> style(label, "\u25CB Archived", Font.ITALIC, dark ? Color.LIGHT_GRAY : ARCHIVED, selected);
                default -> style(label, "\u25CF " + status, Font.PLAIN, dark ? new Color(145, 235, 180) : OK, selected);
            }
            label.getAccessibleContext().setAccessibleName("Stock status: " + status);
        }

        private static void style(JLabel label, String text, int fontStyle, Color colour, boolean selected) {
            label.setText(text);
            label.setFont(label.getFont().deriveFont(fontStyle));
            if (!selected) label.setForeground(colour);
        }
    }

    /** Money columns: right-aligned with thousands separators, e.g. 1,234.50. */
    public static final class MoneyCellRenderer extends PosCellRenderer {
        private static final long serialVersionUID = 1L;
        private final DecimalFormat format = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));

        @Override protected void decorate(JLabel label, Object value, boolean selected, JTable table) {
            label.setHorizontalAlignment(SwingConstants.RIGHT);
            if (value instanceof BigDecimal amount) {
                label.setText(format.format(amount));
                label.getAccessibleContext().setAccessibleName(format.format(amount) + " Leones");
            }
        }
    }
}
