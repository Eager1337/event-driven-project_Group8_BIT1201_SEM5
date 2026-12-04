package edu.limkokwing.marketflow;

import org.junit.jupiter.api.Test;
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import static edu.limkokwing.marketflow.Domain.*;
import static org.junit.jupiter.api.Assertions.*;

/** Checks the custom components: inheritance, overridden methods and accessibility. Runs headless. */
class ComponentsTest {
    private static Product product(String sku, int stock, int reorder, boolean active) {
        return new Product(1, sku, "Item " + sku, "Food", new BigDecimal("1234.5"), stock, reorder, active);
    }

    @Test void buttonsShareParentButOverrideColour() {
        List<PosButton> buttons = List.of(new PosButton.PrimaryButton("Pay", 'P'),
                new PosButton.DangerButton("Archive", 'A'), new PosButton.NeutralButton("Refresh", 'R'));
        for (PosButton b : buttons) assertTrue(b instanceof JButton, "every PosButton is a JButton");
        // Same method call, three different results: polymorphism
        assertEquals(3, buttons.stream().map(PosButton::baseColor).distinct().count());
        assertEquals(new Color(22, 38, 53), buttons.get(2).getForeground());
        assertEquals("Removes or hides data, asks for confirmation: Archive",
                buttons.get(1).getAccessibleContext().getAccessibleDescription());
        assertEquals('A', buttons.get(1).getMnemonic());
    }

    @Test void statusRendererUsesTextSymbolAndColour() {
        Tables.Products model = new Tables.Products();
        model.setRows(List.of(product("LOW", 2, 5, true), product("OK", 50, 5, true), product("OLD", 9, 5, false)));
        JTable table = new JTable(model);
        Renderers.StatusCellRenderer renderer = new Renderers.StatusCellRenderer();
        JLabel low = (JLabel) renderer.getTableCellRendererComponent(table, model.getValueAt(0, 6), false, false, 0, 6);
        assertEquals("\u25B2 Low stock", low.getText());
        assertTrue(low.getFont().isBold());
        assertEquals(Renderers.StatusCellRenderer.LOW, low.getForeground());
        // The renderer is reused for every row; the red must not leak into the next row
        JLabel ok = (JLabel) renderer.getTableCellRendererComponent(table, model.getValueAt(1, 6), false, false, 1, 6);
        assertEquals("\u25CF Available", ok.getText());
        assertEquals(Renderers.StatusCellRenderer.OK, ok.getForeground());
        JLabel archived = (JLabel) renderer.getTableCellRendererComponent(table, model.getValueAt(2, 6), false, false, 2, 6);
        assertTrue(archived.getFont().isItalic());
        assertEquals("Stock status: Archived", archived.getAccessibleContext().getAccessibleName());
    }

    @Test void moneyRendererFormatsAndAlignsRight() {
        JTable table = new JTable(new Tables.Products());
        JLabel cell = (JLabel) new Renderers.MoneyCellRenderer()
                .getTableCellRendererComponent(table, new BigDecimal("1234.50"), false, false, 0, 3);
        assertEquals("1,234.50", cell.getText());
        assertEquals(SwingConstants.RIGHT, cell.getHorizontalAlignment());
    }

    @Test void panelTemplateCallsOverriddenMethods() {
        PosPanel plain = new PosPanel("Plain", "No footer") {
            @Override protected JComponent createContent() { return new JLabel("content"); }
        }.build();
        assertEquals(1, plain.getComponentCount(), "default createFooter() adds nothing");
        PosPanel withFooter = new PosPanel("Footer", "Has footer") {
            @Override protected JComponent createContent() { return new JLabel("content"); }
            @Override protected JComponent createFooter() { return new JLabel("footer"); }
        }.build();
        assertEquals(2, withFooter.getComponentCount(), "overridden createFooter() is used");
        assertEquals("Footer section", withFooter.getAccessibleContext().getAccessibleName());
        assertEquals("Has footer", withFooter.getAccessibleContext().getAccessibleDescription());
    }
}
