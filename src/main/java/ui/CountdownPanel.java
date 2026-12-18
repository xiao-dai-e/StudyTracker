
package ui;

import model.CountdownItem;
import service.CountdownService;

import javax.swing.*;
import java.awt.*;

import static ui.UiStyle.*;
import java.time.LocalDate;
import java.util.List;

public class CountdownPanel extends JPanel {

    private static final Color BG = new Color(245, 247, 250);
    private static final Color TEXT = new Color(38, 50, 65);
    private static final Color SUBTEXT = CARD_DETAIL;
    private static final Color BLUE = ACCENT;
    private static final Color GREEN = new Color(24, 111, 88);
    private static final Color GRAY = MUTED;

    private final CountdownService countdownService;

    // 保存所有倒计时卡片的容器
    private final JPanel cardPanel;
    private final CountdownCalendar calendar;
    private final JToggleButton active = new JToggleButton("进行中", true);
    private final JToggleButton ended = new JToggleButton("已结束");
    private final JToggleButton all = new JToggleButton("全部");
    private final JLabel count = new JLabel();

    public CountdownPanel(CountdownService countdownService) {

        this.countdownService = countdownService;

        setLayout(new BorderLayout(0, scale(12)));
        setBackground(BG);
        setBorder(padding(10, 10, 10, 10));

        // ==================== 顶部区域 ====================

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("重要倒计时");
        title.setFont(font(Font.BOLD, 27));
        title.setForeground(TEXT);

        JButton addButton = createButton(
                "+ 添加倒计时", BLUE, Color.WHITE
        );

        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(addButton, BorderLayout.EAST);

        // ==================== 卡片区域 ====================

        // 行数为0表示根据组件数量自动确定行数
        // 宽窗每行两列，窄窗一列。
        cardPanel = new JPanel(new GridLayout(0, 2, scale(16), scale(16)));
        cardPanel.setBackground(BG);

        // 月历和卡片一起滚动，小窗口中也可以完整查看卡片。
        calendar = new CountdownCalendar(this::showCountdownDialog);
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, scale(6), 0));
        filters.setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        for (JToggleButton button : new JToggleButton[]{active, ended, all}) {
            group.add(button);
            filters.add(button);
            button.putClientProperty("FlatLaf.style",
                    "selectedBackground: #315eb0; selectedForeground: #ffffff");
            button.addActionListener(e -> refreshCountdowns());
        }
        count.setForeground(MUTED);
        filters.add(count);
        JPanel content = new JPanel(new BorderLayout(0, scale(12)));
        content.setOpaque(false);
        content.add(calendar, BorderLayout.NORTH);
        content.add(filters, BorderLayout.CENTER);
        content.add(cardPanel, BorderLayout.SOUTH);
        JPanel wrapper = new ScrollablePanel();
        wrapper.setLayout(new BorderLayout());
        wrapper.setBackground(BG);
        wrapper.add(content, BorderLayout.NORTH);
        wrapper.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent event) {
                GridLayout grid = (GridLayout) cardPanel.getLayout();
                int columns = wrapper.getWidth() < scale(660) ? 1 : 2;
                if (grid.getColumns() != columns) {
                    grid.setColumns(columns);
                    cardPanel.revalidate();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(wrapper);
        scrollPane.setBorder(null);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.getVerticalScrollBar().setUnitIncrement(scale(16));

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        addButton.addActionListener(e -> showCountdownDialog(null));

        refreshCountdowns();
    }

    // ==================== 刷新倒计时 ====================

    public void refreshCountdowns() {

        cardPanel.removeAll();

        List<CountdownItem> countdowns =
                countdownService.getAllCountdowns();

        // 月历始终显示所有日期的事件，筛选仅作用于下方卡片。
        calendar.setEvents(countdowns);
        LocalDate today = LocalDate.now();
        if (!all.isSelected()) {
            countdowns.removeIf(item -> item.getTargetDate().isBefore(today) != ended.isSelected());
        }
        count.setText("共 " + countdowns.size() + " 项");

        // 按目标日期升序排列，使日期较近的事件显示在前面
        // 排序的是Service返回的副本集合，不影响真实数据
        countdowns.sort(java.util.Comparator.comparing(CountdownItem::getTargetDate));
        if (ended.isSelected()) java.util.Collections.reverse(countdowns);

        for (CountdownItem item : countdowns) {
            cardPanel.add(createCountdownCard(item));
        }

        if (countdowns.isEmpty()) {
            JLabel emptyLabel = new JLabel(ended.isSelected() ? "暂无已结束的倒计时" :
                    active.isSelected() ? "暂无进行中的倒计时" : "添加倒计时，记录重要日期");
            emptyLabel.setForeground(SUBTEXT);
            cardPanel.add(emptyLabel);
        }

        cardPanel.revalidate();
        cardPanel.repaint();
    }

    // ==================== 创建单个倒计时卡片 ====================

    private JPanel createCountdownCard(CountdownItem item) {

        JPanel card = surface(new BorderLayout(0, scale(6)));
        card.setBorder(padding(14, 16, 10, 16));

        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(item.getTitle());
        titleLabel.setToolTipText(titleTip(titleLabel, item.getTitle()));
        titleLabel.setFont(font(Font.BOLD, 20));
        titleLabel.setForeground(TEXT);

        // 不在GUI中重复编写日期计算逻辑
        // 直接使用CountdownService中已经实现的方法
        long days = countdownService.calculateRemainingDays(
                item.getTargetDate()
        );
        card.setBackground(itemColor(item.getId(), days < 0));

        JLabel daysLabel = new JLabel();

        daysLabel.setFont(font(Font.BOLD, 44));

        if (days > 0) {

            daysLabel.setText(days + " 天");
            daysLabel.setForeground(BLUE);

        } else if (days == 0) {

            daysLabel.setText("就是今天");
            daysLabel.setForeground(GREEN);

        } else {

            // Math.abs()取绝对值，将负数转换为正数显示
            titleLabel.setForeground(MUTED);
            daysLabel.setFont(font(Font.BOLD, 30));
            daysLabel.setText("已过 " + Math.abs(days) + " 天");
            daysLabel.setForeground(GRAY);
        }

        JLabel dateLabel = new JLabel(
                "目标日期：" + item.getTargetDate()
        );

        dateLabel.setForeground(SUBTEXT);
        dateLabel.setFont(font(Font.PLAIN, 16));

        infoPanel.add(titleLabel);
        infoPanel.add(Box.createVerticalStrut(scale(6)));
        infoPanel.add(daysLabel);
        infoPanel.add(Box.createVerticalStrut(scale(6)));
        infoPanel.add(dateLabel);

        if (item.getRemark() != null
                && !item.getRemark().trim().isEmpty()) {

            JLabel remarkLabel = new JLabel(item.getRemark());
            remarkLabel.setToolTipText(item.getRemark());
            remarkLabel.setForeground(SUBTEXT);

            infoPanel.add(Box.createVerticalStrut(scale(6)));
            infoPanel.add(remarkLabel);
        }

        // ==================== 操作区域 ====================

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setOpaque(false);

        JButton editButton = cardAction("修改", BLUE);
        JButton deleteButton = cardAction("删除", new Color(171, 57, 69));

        actionPanel.add(editButton);
        actionPanel.add(deleteButton);

        card.add(infoPanel, BorderLayout.CENTER);
        card.add(actionPanel, BorderLayout.SOUTH);

        editButton.addActionListener(e ->
                showCountdownDialog(item)
        );

        deleteButton.addActionListener(e -> {

            if (DeleteConfirmation.confirm(this, "确定删除倒计时：" + item.getTitle() + "？")) {

                if (countdownService.deleteCountdown(item.getId())) {
                    refreshCountdowns();
                } else {
                    showError("倒计时不存在");
                }
            }
        });

        return card;
    }

    // ==================== 添加和修改弹窗 ====================

    private void showCountdownDialog(CountdownItem oldItem) {

        boolean editing = oldItem != null;

        JTextField titleField = new JTextField(
                editing ? oldItem.getTitle() : "", 16
        );

        // false表示不提供清空日期的按钮
        DatePicker dateField = new DatePicker(
                editing ? oldItem.getTargetDate() : calendar.getSelectedDate(),
                false
        );

        JTextField remarkField = new JTextField(
                editing ? oldItem.getRemark() : "", 16
        );

        JPanel form = new JPanel(new GridLayout(3, 2, scale(10), scale(10)));

        form.add(new JLabel("事件名称："));
        form.add(titleField);

        form.add(new JLabel("目标日期："));
        form.add(dateField);

        form.add(new JLabel("备注："));
        form.add(remarkField);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                editing ? "修改倒计时" : "添加倒计时",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String title = titleField.getText().trim();

            // 直接获取日期选择器返回的LocalDate对象
            LocalDate targetDate = dateField.getDate();

            // 倒计时必须有目标日期
            if (targetDate == null) {
                showError("请选择目标日期");
                return;
            }

            String remark = remarkField.getText().trim();

            CountdownItem item = new CountdownItem(
                    title, targetDate, remark
            );

            if (editing) {

                // 保留原ID，使Service能够找到需要修改的倒计时
                item.setId(oldItem.getId());

                if (!countdownService.updateCountdown(item)) {
                    showError("倒计时不存在");
                    return;
                }

            } else {

                countdownService.addCountdown(item);
            }

            calendar.selectDate(targetDate);
            if (!all.isSelected()) {
                (targetDate.isBefore(LocalDate.now()) ? ended : active).setSelected(true);
            }
            refreshCountdowns();

        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private JButton createButton(String text, Color bg, Color fg) {

        JButton button = new JButton(text);

        button.setFont(font(Font.PLAIN, 16));
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(false);
        button.setBorder(padding(9, 14, 9, 14));

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "操作失败",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
