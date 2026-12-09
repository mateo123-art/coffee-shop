package ui;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;

/** The soft rounded message at the top of each page: red for errors, green for success. */
public class MessageBar extends RoundPanel {
    private JLabel label = new JLabel(" ");

    public MessageBar() {
        super(new BorderLayout(), null);   // empty at first: nothing is painted
        setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        add(label, BorderLayout.CENTER);
    }

    /** Back to empty. Used when the user opens another page. */
    public void clear() {
        label.setText(" ");
        setFill(null);
    }

    public void showError(String text) {
        label.setText(text);
        label.setForeground(Style.ERROR_TEXT);
        setFill(Style.ERROR_BACK);
    }

    public void showSuccess(String text) {
        label.setText(text);
        label.setForeground(Style.OK_TEXT);
        setFill(Style.OK_BACK);
    }
}
