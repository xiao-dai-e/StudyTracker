package ui;

import com.toedter.calendar.JDayChooser;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static ui.UiStyle.*;

/** 任务与倒计时共用日期导航和网格，只展示调用方提供的查询副本。 */
abstract class MonthCalendar<T> extends JPanel {
    static final Color INK = new Color(38, 50, 65);
    private static final int MIN_WEEK_HEIGHT = 84;
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("M月d日  E", Locale.CHINA);
    private final Map<LocalDate, List<T>> events = new HashMap<>();
    private final String noun;
    private final String quantity;

    abstract LocalDate dateOf(T item);
    abstract EventTag tagFor(T item, boolean past);
    abstract void openDay(LocalDate date, List<T> items);
    private LocalDate selected = LocalDate.now();
    private final JDayChooser grid = new JDayChooser(false);
    private final JSpinner year = new JSpinner(new SpinnerNumberModel(selected.getYear(), 1, 9999, 1));
    private final JComboBox<String> month = new JComboBox<>();
    private final JButton previous = dateArrow(false, "上个月");
    private final JButton next = dateArrow(true, "下个月");
    private final JLabel heading = new JLabel();
    private boolean adjusting;

    MonthCalendar(String noun, String quantity) {
        super(new BorderLayout());
        this.noun = noun;
        this.quantity = quantity;
        setOpaque(false);
        JPanel card = surface(new BorderLayout(0, scale(8)));
        card.setBackground(Color.WHITE);
        card.setBorder(padding(12, 12, 10, 12));
        add(card);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(navigation(), BorderLayout.WEST);
        heading.setFont(font(Font.BOLD, 14));
        heading.setForeground(CARD_DETAIL);
        heading.setHorizontalAlignment(SwingConstants.RIGHT);
        heading.setBorder(padding(0, 0, 0, 6));
        header.add(heading);
        card.add(header, BorderLayout.NORTH);
        configureGrid();
        card.add(grid);
        selectDate(selected);
    }

    private JPanel navigation() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, scale(4), 0));
        bar.setOpaque(false);
        for (int i = 1; i <= 12; i++) month.addItem(i + "月");
        year.setEditor(new JSpinner.NumberEditor(year, "0000"));
        year.setPreferredSize(scaledSize(88, 32));
        month.setPreferredSize(scaledSize(78, 32));
        JButton today = new JButton("今天");
        today.setMargin(new Insets(0, 0, 0, 0));
        today.setPreferredSize(scaledSize(58, 32));
        bar.add(previous);
        bar.add(year);
        bar.add(month);
        bar.add(next);
        bar.add(today);
        previous.addActionListener(e -> selectDate(selected.minusMonths(1)));
        next.addActionListener(e -> selectDate(selected.plusMonths(1)));
        today.addActionListener(e -> selectDate(LocalDate.now()));
        year.addChangeListener(e -> {
            if (!adjusting) selectDate(selected.withYear((Integer) year.getValue()));
        });
        month.addActionListener(e -> {
            if (!adjusting) selectDate(selected.withMonth(month.getSelectedIndex() + 1));
        });
        return bar;
    }

    private void configureGrid() {
        grid.setLocale(Locale.CHINA);
        grid.setAlwaysFireDayProperty(true);
        grid.setDecorationBackgroundVisible(false);
        grid.setDecorationBordersVisible(false);
        grid.setBackground(Color.WHITE);
        grid.setFont(font(Font.PLAIN, 14));
        JPanel days = grid.getDayPanel();
        days.setBackground(new Color(231, 236, 244));
        GridBagLayout layout = new GridBagLayout();
        days.setLayout(layout);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1;
        c.insets = new Insets(0, 0, scale(1), scale(1));

        // 保留 JCalendar 的周标题、日期按钮及键盘操作。七列等宽，每周按最多标签数决定高度。
        for (int i = 0; i < days.getComponentCount(); i++) {
            JButton cell = (JButton) days.getComponent(i);
            c.gridx = i % 7;
            c.gridy = i / 7;
            layout.setConstraints(cell, c);
            cell.setBorder(null);
            if (i < 7) {
                String weekday = cell.getText();
                cell.setText("周" + weekday.substring(weekday.length() - 1));
                cell.setForeground(MUTED);
                cell.setBackground(new Color(246, 248, 252));
                cell.setOpaque(true);
                cell.setPreferredSize(scaledSize(0, 26));
            } else {
                cell.setLayout(new GridBagLayout());
                cell.setVerticalAlignment(SwingConstants.TOP);
                cell.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                cell.addActionListener(e -> {
                    LocalDate day = selected.withDayOfMonth(Integer.parseInt(cell.getText()));
                    // 等 JCalendar 完成本次选择，再打开详情，避免弹窗修改后被旧选择覆盖。
                    SwingUtilities.invokeLater(() -> {
                        if (day.equals(selected)) {
                            openDay(day, events.getOrDefault(day, Collections.emptyList()));
                        }
                    });
                });
            }
        }
        grid.addPropertyChangeListener("day", e -> {
            if (!adjusting) {
                selected = selected.withDayOfMonth(grid.getDay());
                render();
            }
        });
    }

    LocalDate getSelectedDate() {
        return selected;
    }

    void selectDate(LocalDate date) {
        selected = date;
        adjusting = true;
        try {
            year.setValue(date.getYear());
            month.setSelectedIndex(date.getMonthValue() - 1);
            previous.setEnabled(date.getYear() > 1 || date.getMonthValue() > 1);
            next.setEnabled(date.getYear() < 9999 || date.getMonthValue() < 12);
            Calendar value = Calendar.getInstance(Locale.CHINA);
            value.set(date.getYear(), date.getMonthValue() - 1, date.getDayOfMonth());
            grid.setCalendar(value);
            grid.setDay(date.getDayOfMonth());
        } finally {
            adjusting = false;
        }
        render();
    }

    void setEvents(List<T> items) {
        events.clear();
        for (T item : items) {
            LocalDate date = dateOf(item);
            if (date != null) events.computeIfAbsent(date, k -> new ArrayList<>()).add(item);
        }
        render();
    }

    private void render() {
        LocalDate today = LocalDate.now();
        int count = events.getOrDefault(selected, Collections.emptyList()).size();
        heading.setText(selected.format(DATE) + "  ·  " + (count == 0 ? "暂无" + noun : count + " " + quantity + noun));
        Component[] cells = grid.getDayPanel().getComponents();
        for (int i = 7; i < cells.length; i++) {
            JButton cell = (JButton) cells[i];
            cell.removeAll();
            if (!cell.isVisible()) continue;
            LocalDate date = selected.withDayOfMonth(Integer.parseInt(cell.getText()));
            boolean current = date.equals(today);
            boolean chosen = date.equals(selected);
            cell.setBackground(current ? new Color(246, 249, 255) :
                    chosen ? new Color(235, 243, 255) : Color.WHITE);
            cell.setForeground(current || chosen ? ACCENT : date.isBefore(today) ? MUTED : INK);
            cell.setFont(font(current || chosen ? Font.BOLD : Font.PLAIN, 15));
            cell.setBorder(current ? BorderFactory.createLineBorder(ACCENT, scale(2), true)
                    : padding(2, 2, 2, 2));
            List<T> items = events.getOrDefault(date, Collections.emptyList());
            cell.getAccessibleContext().setAccessibleName(date + "，" + items.size() + " " + quantity + noun);
            addTags(cell, items, date.isBefore(today));
        }
        grid.revalidate();
        grid.repaint();
    }

    private void addTags(JButton cell, List<T> items, boolean past) {
        // 外层 GridBagLayout 取同一周中最高的首选高度，并把七列填满到相同高度。
        // 空日期也要重设高度，避免切月时沿用上一月的尺寸。
        cell.setPreferredSize(scaledSize(0, MIN_WEEK_HEIGHT));
        if (items.isEmpty()) return;

        JPanel tags = new JPanel(new GridLayout(0, 1, 0, scale(2)));
        tags.setOpaque(false);
        for (T item : items) {
            EventTag label = tagFor(item, past);
            label.setToolTipText(titleTip(label, label.getText()));
            label.addActionListener(e -> cell.doClick(0));
            tags.add(label);
        }

        // 只让标签占用自身所需高度，同周其它列的额外空间留在底部。
        int dateHeight = cell.getFontMetrics(cell.getFont()).getHeight() + scale(4);
        Insets border = cell.getInsets();
        int height = border.top + dateHeight + tags.getPreferredSize().height + scale(6) + border.bottom;
        cell.setPreferredSize(new Dimension(0, Math.max(scale(MIN_WEEK_HEIGHT), height)));
        GridBagConstraints position = new GridBagConstraints();
        position.anchor = GridBagConstraints.NORTH;
        position.fill = GridBagConstraints.HORIZONTAL;
        position.weightx = position.weighty = 1;
        position.insets = new Insets(dateHeight, scale(1), 0, scale(1));
        cell.add(tags, position);
    }

    static final class EventTag extends JButton {
        EventTag(String title, int id, boolean muted) {
            putClientProperty("html.disable", true);
            setText(title);
            setBackground(itemColor(id, muted));
            setForeground(muted ? MUTED : INK);
            setFont(font(Font.PLAIN, 13));
            setBorder(padding(0, 4, 0, 4));
            setHorizontalAlignment(SwingConstants.LEFT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setContentAreaFilled(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setFocusable(false);
        }

        @Override
        public Dimension getPreferredSize() {
            // 列宽由七列网格决定。按实际字体预留行高，长标题仍可悬停查看。
            int height = getFontMetrics(getFont()).getHeight() + scale(3);
            return new Dimension(0, Math.max(scale(22), height));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D pen = (Graphics2D) g.create();
            pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            pen.setColor(getBackground());
            pen.fillRoundRect(0, 0, getWidth(), getHeight(), scale(8), scale(8));
            if (getModel().isRollover()) {
                pen.setColor(ACCENT);
                pen.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, scale(8), scale(8));
            }
            pen.dispose();
            super.paintComponent(g);
        }
    }
}
