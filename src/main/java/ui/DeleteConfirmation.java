package ui;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.Component;

final class DeleteConfirmation {
    private DeleteConfirmation() {
    }

    static boolean confirm(Component parent, String prompt) {
        Object message = prompt;
        JLabel label = new JLabel(prompt);
        if (label.getPreferredSize().width > 420) {
            // 长标题在固定宽度内换行。用户仍可滚动查看完整标题再确认。
            JTextArea text = new JTextArea(prompt, 3, 32);
            text.setFont(label.getFont());
            text.setEditable(false);
            text.setLineWrap(true);
            text.setCaretPosition(0);
            message = new JScrollPane(text);
        }
        return JOptionPane.showConfirmDialog(
                parent, message, "确认删除", JOptionPane.YES_NO_OPTION
        ) == JOptionPane.YES_OPTION;
    }
}
