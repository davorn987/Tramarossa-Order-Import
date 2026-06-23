package clientImport.ui.table;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.Set;

public class FailedMarkReadRowRenderer extends DefaultTableCellRenderer {

    private final Set<String> failedEntryIds;

    private final Color failedBg = new Color(180, 0, 0);
    private final Color failedFg = Color.WHITE;

    public FailedMarkReadRowRenderer(Set<String> failedEntryIds) {
        this.failedEntryIds = failedEntryIds;
        setOpaque(true);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table,
                                                   Object value,
                                                   boolean isSelected,
                                                   boolean hasFocus,
                                                   int row,
                                                   int column) {

        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        // Keep selection highlight as-is
        if (isSelected) {
            return c;
        }

        String entryId = null;
        try {
            Object v = table.getValueAt(row, 0); // col 0 = "Entry ID"
            entryId = (v == null) ? null : v.toString().trim();
            if (entryId != null && entryId.isEmpty()) entryId = null;
        } catch (Exception ignore) {
            entryId = null;
        }

        boolean failed = entryId != null && failedEntryIds != null && failedEntryIds.contains(entryId);

        if (failed) {
            c.setBackground(failedBg);
            c.setForeground(failedFg);
        } else {
            c.setBackground(table.getBackground());
            c.setForeground(table.getForeground());
        }

        return c;
    }
}