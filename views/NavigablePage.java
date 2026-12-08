package views;

import javax.swing.JComponent;

public interface NavigablePage {
    String getTitle();

    JComponent getView();

    void refresh();
}
