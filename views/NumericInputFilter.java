package views;

import java.awt.Component;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public final class NumericInputFilter extends DocumentFilter {

    private final Component parent;
    private final String fieldName;
    private final boolean allowDecimal;

    private NumericInputFilter(Component parent, String fieldName, boolean allowDecimal) {
        this.parent = parent;
        this.fieldName = fieldName;
        this.allowDecimal = allowDecimal;
    }

    public static void install(JTextField field, Component parent, String fieldName, boolean allowDecimal) {
        ((AbstractDocument) field.getDocument())
                .setDocumentFilter(new NumericInputFilter(parent, fieldName, allowDecimal));
    }

    @Override
    public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr)
            throws BadLocationException {
        if (text == null || text.isEmpty()) {
            return;
        }
        String current = fb.getDocument().getText(0, fb.getDocument().getLength());
        String next = current.substring(0, offset) + text + current.substring(offset);
        if (isValid(next)) {
            super.insertString(fb, offset, text, attr);
        } else {
            notifyInvalid();
        }
    }

    @Override
    public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
            throws BadLocationException {
        String replacement = text == null ? "" : text;
        String current = fb.getDocument().getText(0, fb.getDocument().getLength());
        String next = current.substring(0, offset) + replacement + current.substring(offset + length);
        if (isValid(next)) {
            super.replace(fb, offset, length, replacement, attrs);
        } else {
            notifyInvalid();
        }
    }

    private boolean isValid(String candidate) {
        if (candidate.isEmpty()) {
            return true;
        }
        return allowDecimal
                ? candidate.matches("\\d+(\\.\\d*)?")
                : candidate.matches("\\d+");
    }

    private void notifyInvalid() {
        SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                parent,
                "Input \"" + fieldName + "\" hanya boleh diisi dengan angka!",
                "Validasi Input",
                JOptionPane.WARNING_MESSAGE));
    }
}
