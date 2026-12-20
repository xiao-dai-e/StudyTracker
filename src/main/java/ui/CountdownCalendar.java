package ui;

import model.CountdownItem;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

import static ui.UiStyle.*;

final class CountdownCalendar extends MonthCalendar<CountdownItem> {
    private final Consumer<CountdownItem> edit;

    CountdownCalendar(Consumer<CountdownItem> edit) {
        super("事件", "个");
        this.edit = edit;
    }

    @Override
    LocalDate dateOf(CountdownItem item) {
        return item.getTargetDate();
    }

    @Override
    EventTag tagFor(CountdownItem item, boolean past) {
        return new EventTag(item.getTitle(), item.getId(), past);
    }

    @Override
    void openDay(LocalDate date, List<CountdownItem> items) {
        if (items.isEmpty()) return;
        JPanel rows = new ScrollablePanel();
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        rows.setBackground(UIManager.getColor("Panel.background"));
        JScrollPane scroll = new JScrollPane(rows);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        boolean past = date.isBefore(LocalDate.now());
        JLabel title = new JLabel(date.format(DATE) + "  ·  " + items.size() + " 项事件"
                + (past ? "  ·  已结束" : ""));
        title.setFont(font(Font.BOLD, 18));
        title.setForeground(INK);
        title.setBorder(padding(0, 0, 10, 0));
        JOptionPane pane = new JOptionPane(new Object[]{title, scroll}, JOptionPane.PLAIN_MESSAGE,
                JOptionPane.DEFAULT_OPTION, null, new String[]{"关闭"}, "关闭");
        JDialog dialog = pane.createDialog(this, date.toString());
        for (CountdownItem item : items) {
            JPanel row = surface(new BorderLayout(scale(10), 0));
            row.setBackground(itemColor(item.getId(), past));
            row.setBorder(padding(10, 12, 10, 12));
            String remark = item.getRemark();
            JTextArea name = new JTextArea(item.getTitle() +
                    (remark == null || remark.trim().isEmpty() ? "" : "\n" + remark));
            name.setOpaque(false);
            name.setEditable(false);
            name.setFont(font(Font.PLAIN, 16));
            name.setForeground(past ? CARD_DETAIL : INK);
            name.setLineWrap(true);
            name.setWrapStyleWord(true);
            name.setSize(scale(320), Short.MAX_VALUE);
            name.setPreferredSize(new Dimension(scale(320), name.getPreferredSize().height));
            row.add(name);
            JButton change = new JButton("修改");
            change.addActionListener(e -> {
                dialog.dispose();
                edit.accept(item);
            });
            JPanel actions = new JPanel(new BorderLayout());
            actions.setOpaque(false);
            actions.add(change, BorderLayout.NORTH);
            row.add(actions, BorderLayout.EAST);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
            rows.add(row);
            rows.add(Box.createVerticalStrut(scale(6)));
        }
        scroll.setPreferredSize(new Dimension(scale(470), Math.min(scale(360), rows.getPreferredSize().height)));
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        // 文字组件在初次布局时会滚动到插入点，等布局结束后从第一项展示。
        SwingUtilities.invokeLater(() -> scroll.getViewport().setViewPosition(new Point()));
        dialog.setVisible(true);
        dialog.dispose();
    }
}
