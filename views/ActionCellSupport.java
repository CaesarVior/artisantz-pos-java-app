package views;

import java.util.function.IntConsumer;
import javax.swing.AbstractCellEditor;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;

public final class ActionCellSupport {

    private ActionCellSupport() {
    }

    public static void install(JTable table, int actionColumnIndex, IntConsumer onEdit, IntConsumer onDelete) {
        TableColumn column = table.getColumnModel().getColumn(actionColumnIndex);
        column.setCellRenderer(new ActionRenderer());
        column.setCellEditor(new ActionEditor(onEdit, onDelete));
        column.setMinWidth(150);
        column.setPreferredWidth(160);
        column.setMaxWidth(180);
    }

    private static JPanel createActionPanel(JButton editButton, JButton deleteButton) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.add(Box.createHorizontalGlue());
        panel.add(editButton);
        panel.add(Box.createHorizontalStrut(6));
        panel.add(deleteButton);
        panel.add(Box.createHorizontalGlue());
        return panel;
    }

    private static final class ActionRenderer implements TableCellRenderer {

        private final JPanel panel;

        private ActionRenderer() {
            JButton editButton = new JButton("Edit");
            JButton deleteButton = new JButton("Hapus");
            this.panel = createActionPanel(editButton, deleteButton);
        }

        @Override
        public JPanel getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            panel.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            return panel;
        }
    }

    private static final class ActionEditor extends AbstractCellEditor implements TableCellEditor {

        private final JPanel panel;
        private int currentRow = -1;

        private ActionEditor(IntConsumer onEdit, IntConsumer onDelete) {
            JButton editButton = new JButton("Edit");
            JButton deleteButton = new JButton("Hapus");

            editButton.addActionListener(e -> {
                int targetRow = currentRow;
                fireEditingStopped();
                SwingUtilities.invokeLater(() -> onEdit.accept(targetRow));
            });

            deleteButton.addActionListener(e -> {
                int targetRow = currentRow;
                fireEditingStopped();
                SwingUtilities.invokeLater(() -> onDelete.accept(targetRow));
            });

            this.panel = createActionPanel(editButton, deleteButton);
        }

        @Override
        public JPanel getTableCellEditorComponent(
                JTable table, Object value, boolean isSelected, int row, int column) {
            this.currentRow = row;
            panel.setBackground(table.getSelectionBackground());
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }
    }
}
