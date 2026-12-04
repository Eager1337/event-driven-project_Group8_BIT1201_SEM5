package edu.limkokwing.marketflow;

import javax.accessibility.AccessibleContext;
import javax.swing.*;
import java.awt.*;

/**
 * Base class for the three workspace tabs (inheritance: PosPanel extends JPanel).
 * build() is a template method: it always asks the subclass for its content and footer.
 * Subclasses override createContent() (required) and createFooter() (optional) - polymorphism.
 * Also extends Swing's accessibility class AccessibleJPanel to give every section a spoken name.
 */
public abstract class PosPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final String title, summary;

    protected PosPanel(String title, String summary) {
        super(new BorderLayout(12, 12));
        this.title = title;
        this.summary = summary;
        setBackground(new Color(243, 246, 250));
        setBorder(BorderFactory.createEmptyBorder(12, 8, 8, 8));
    }

    /** Assemble the panel. Final so every tab is built the same way. */
    public final PosPanel build() {
        add(createContent(), BorderLayout.CENTER);
        JComponent footer = createFooter();
        if (footer != null) add(footer, BorderLayout.SOUTH);
        return this;
    }

    /** Main area of the tab. Every subclass must provide it. */
    protected abstract JComponent createContent();

    /** Optional bottom bar. Default: none. Subclasses override when they need one. */
    protected JComponent createFooter() { return null; }

    public String title() { return title; }
    public String summary() { return summary; }

    @Override public AccessibleContext getAccessibleContext() {
        if (accessibleContext == null) accessibleContext = new AccessiblePosPanel();
        return accessibleContext;
    }

    /** Extends Swing's own accessibility class so screen readers announce the section. */
    protected class AccessiblePosPanel extends AccessibleJPanel {
        private static final long serialVersionUID = 1L;
        @Override public String getAccessibleName() {
            String name = super.getAccessibleName();
            return name != null ? name : title + " section";
        }
        @Override public String getAccessibleDescription() {
            String description = super.getAccessibleDescription();
            return description != null ? description : summary;
        }
    }
}
