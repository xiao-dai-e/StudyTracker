
package ui;

import model.StudyTask;
import service.TaskService;

import javax.swing.*;
import java.awt.*;

import static ui.UiStyle.*;
import java.time.LocalDate;
import java.util.List;


public class TaskPanel extends JPanel {

    private static final Color BG = new Color(245, 247, 250);
    private static final Color TEXT = new Color(38, 50, 65);
    private static final Color SUBTEXT = MUTED;
    private static final Color BLUE = ACCENT;
    private static final Color GREEN = new Color(50, 149, 120);

    // 保存MainFrame传入的Service，所有业务操作都通过它完成
    private final TaskService taskService;

    // 用于存放所有任务卡片，刷新任务时会重新添加卡片
    private final JPanel taskListPanel;

    private final JLabel totalLabel;
    private final JLabel pendingLabel;
    private final JLabel completedLabel;

    // 下拉框用于选择需要展示的任务状态
    private final JComboBox<String> filterBox;

    private final CardLayout viewLayout = new CardLayout();
    private final JPanel views = new JPanel(viewLayout);
    private final JToggleButton dailyButton = new JToggleButton("每日", true);
    private final JToggleButton monthButton = new JToggleButton("月历");
    private final MonthCalendar<StudyTask> calendar = new MonthCalendar<StudyTask>("任务", "项") {
        @Override
        LocalDate dateOf(StudyTask task) {
            return task.getDate();
        }

        @Override
        EventTag tagFor(StudyTask task, boolean past) {
            EventTag tag = new EventTag(task.getTitle(), task.getId(), task.isCompleted());
            if (task.isCompleted()) tag.setFont(completedFont(tag.getFont()));
            return tag;
        }

        @Override
        void openDay(LocalDate date, List<StudyTask> tasks) {
            // 从月历打开时展示当天全部任务，避免之前的状态筛选隐藏部分条目。
            dailyButton.setSelected(true);
            if (filterBox.getSelectedIndex() != 0) filterBox.setSelectedIndex(0);
            viewLayout.show(views, "daily");
            TaskPanel.this.selectDate(date);
        }
    };

    private LocalDate selected = LocalDate.now();
    private final DatePicker picker = new DatePicker(selected, false);
    private final JToggleButton overdue = new JToggleButton();
    private final JLabel rate = new JLabel();
    private final JLabel scope = new JLabel();
    private final JProgressBar progress = new JProgressBar();

    private void selectDate(LocalDate day) {
        if (day == null) return;
        selected = day;
        overdue.setSelected(false);
        if (!day.equals(picker.getDate())) picker.setDate(day);
        taskListPanel.scrollRectToVisible(new Rectangle(0, 0, 1, 1));
        refreshTasks();
    }

    public TaskPanel(TaskService taskService) {

        this.taskService = taskService;

        setLayout(new BorderLayout(0, scale(12)));
        setBackground(BG);
        setBorder(padding(10, 10, 10, 10));

        // ==================== 顶部区域 ====================

        JPanel topPanel = new JPanel();
        topPanel.setOpaque(false);
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("学习任务");
        titleLabel.setFont(font(Font.BOLD, 27));
        titleLabel.setForeground(TEXT);

        JButton addButton = createButton("+ 添加任务", BLUE, Color.WHITE);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(addButton, BorderLayout.EAST);

        JPanel switcher = new JPanel(new FlowLayout(FlowLayout.CENTER, scale(4), 0));
        switcher.setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        for (JToggleButton button : new JToggleButton[]{dailyButton, monthButton}) {
            group.add(button);
            switcher.add(button);
            button.putClientProperty("FlatLaf.style",
                    "selectedBackground: #315eb0; selectedForeground: #ffffff");
        }
        headerPanel.add(switcher, BorderLayout.CENTER);
        add(headerPanel, BorderLayout.NORTH);

        JPanel dates = new JPanel(new FlowLayout(FlowLayout.LEFT, scale(4), 0));
        dates.setOpaque(false);
        JButton back = dateArrow(false, "上一日");
        JButton forward = dateArrow(true, "下一日");
        JButton today = new JButton("今天");
        dates.add(back);
        dates.add(picker);
        dates.add(forward);
        dates.add(today);
        back.addActionListener(e -> selectDate(selected.minusDays(1)));
        forward.addActionListener(e -> selectDate(selected.plusDays(1)));
        today.addActionListener(e -> selectDate(LocalDate.now()));
        picker.onChange(() -> {
            LocalDate date = picker.getDate();
            if (!selected.equals(date)) selectDate(date);
        });
        topPanel.add(dates);
        topPanel.add(Box.createVerticalStrut(scale(12)));

        // ==================== 统计区域 ====================

        totalLabel = new JLabel("0");
        pendingLabel = new JLabel("0");
        completedLabel = new JLabel("0");

        // GridLayout将统计区域划分为1行4列，每列间隔16像素
        JPanel summaryPanel = new JPanel(new GridLayout(1, 4, scale(10), 0));
        summaryPanel.setOpaque(false);

        summaryPanel.add(createSummaryCard("全部任务", totalLabel, BLUE));
        summaryPanel.add(createSummaryCard("待完成", pendingLabel, new Color(197, 140, 56)));
        summaryPanel.add(createSummaryCard("已完成", completedLabel, GREEN));

        summaryPanel.add(createSummaryCard("完成率", rate, GREEN));
        topPanel.add(summaryPanel);
        progress.setForeground(GREEN);
        progress.setPreferredSize(scaledSize(0, 6));
        topPanel.add(Box.createVerticalStrut(scale(6)));
        topPanel.add(progress);
        topPanel.add(Box.createVerticalStrut(scale(16)));

        // ==================== 筛选区域 ====================

        JPanel filterPanel = new JPanel(new BorderLayout(scale(10), 0));
        filterPanel.setOpaque(false);

        // JComboBox：下拉选择框，数组中的元素就是可供选择的选项
        filterBox = new JComboBox<>(new String[]{
                "全部任务", "待完成", "已完成"
        });

        filterBox.setFont(font(Font.PLAIN, 16));

        filterPanel.add(filterBox, BorderLayout.WEST);
        scope.setForeground(TEXT);
        filterPanel.add(scope);
        overdue.addActionListener(e -> refreshTasks());
        filterPanel.add(overdue, BorderLayout.EAST);
        topPanel.add(filterPanel);

        // ==================== 任务卡片区域 ====================

        taskListPanel = new ScrollablePanel();
        taskListPanel.setBackground(BG);

        // 所有任务卡片按照从上到下的顺序排列
        taskListPanel.setLayout(
                new BoxLayout(taskListPanel, BoxLayout.Y_AXIS)
        );

        // 将任务卡片面板放进滚动容器，任务较多时可以上下滚动
        JScrollPane scrollPane = new JScrollPane(taskListPanel);

        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BG);

        // 禁止出现水平滚动条
        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        // 设置鼠标滚轮每次滚动的距离
        scrollPane.getVerticalScrollBar().setUnitIncrement(scale(16));

        JPanel dailyView = new JPanel(new BorderLayout(0, scale(12)));
        dailyView.setOpaque(false);
        dailyView.add(topPanel, BorderLayout.NORTH);
        dailyView.add(scrollPane, BorderLayout.CENTER);

        JPanel monthView = new ScrollablePanel();
        monthView.setLayout(new BorderLayout());
        monthView.setBackground(BG);
        monthView.add(calendar, BorderLayout.NORTH);
        JScrollPane monthScroll = new JScrollPane(monthView);
        monthScroll.setBorder(null);
        monthScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        views.setOpaque(false);
        views.add(dailyView, "daily");
        views.add(monthScroll, "month");
        add(views, BorderLayout.CENTER);
        monthButton.addActionListener(e -> {
            if (monthScroll.isVisible()) return;
            calendar.selectDate(selected);
            viewLayout.show(views, "month");
            monthScroll.getViewport().setViewPosition(new Point());
        });
        dailyButton.addActionListener(e -> {
            if (dailyView.isVisible()) return;
            viewLayout.show(views, "daily");
            selectDate(calendar.getSelectedDate());
        });

        // 传入null表示当前不是修改已有任务，而是添加新任务
        addButton.addActionListener(e -> showTaskDialog(null));

        // 用户改变筛选条件时，重新刷新任务列表
        filterBox.addActionListener(e -> refreshTasks());

        refreshTasks();
    }

    // ==================== 创建统计卡片 ====================

    private JPanel createSummaryCard(String title, JLabel number, Color color) {

        JPanel panel = surface(new FlowLayout());
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(padding(12, 14, 12, 14));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(font(Font.PLAIN, 16));
        titleLabel.setForeground(SUBTEXT);

        number.setFont(font(Font.BOLD, 30));
        number.setForeground(color);

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(scale(8)));
        panel.add(number);

        return panel;
    }

    // ==================== 刷新任务列表 ====================

    void refreshTasks() {

        // 删除面板中的所有组件，即旧的任务卡片
        // 这里只删除GUI组件，不会删除Service中的真实任务数据
        taskListPanel.removeAll();

        calendar.setEvents(taskService.getAllTasks());
        List<StudyTask> daily = taskService.getTasksByDate(selected);
        List<StudyTask> late = taskService.getOverdueTasks();
        int completed = taskService.getCompletedCount(selected);
        int percent = daily.isEmpty() ? 0 : Math.round(100f * completed / daily.size());
        totalLabel.setText(String.valueOf(daily.size()));
        pendingLabel.setText(String.valueOf(taskService.getPendingCount(selected)));
        completedLabel.setText(String.valueOf(completed));
        rate.setText(percent + "%");
        progress.setValue(percent);
        boolean showLate = overdue.isSelected();
        overdue.setText(showLate ? "返回当日" : "逾期任务 (" + late.size() + ")");
        scope.setText(showLate ? "全部逾期 · " + late.size() + " 项" :
                (selected.equals(LocalDate.now()) ? "今天" : selected.toString()) + " · " +
                selected.format(java.time.format.DateTimeFormatter.ofPattern("EEEE", java.util.Locale.CHINA)));
        filterBox.setVisible(!showLate);
        List<StudyTask> tasks = showLate ? late : daily;
        String filter = showLate ? "" : (String) filterBox.getSelectedItem();

        int visibleCount = 0;

        for (StudyTask task : tasks) {

            // 如果只展示待完成任务，就跳过已经完成的任务
            if ("待完成".equals(filter) && task.isCompleted()) {
                continue;
            }

            // 如果只展示已完成任务，就跳过未完成的任务
            if ("已完成".equals(filter) && !task.isCompleted()) {
                continue;
            }

            // 每个StudyTask对象对应一个任务卡片
            taskListPanel.add(createTaskCard(task));
            taskListPanel.add(Box.createVerticalStrut(scale(12)));

            visibleCount++;
        }

        if (visibleCount == 0) {
            JLabel emptyLabel = new JLabel(showLate ? "没有逾期任务" : daily.isEmpty() ? "这一天还没有安排，点击右上角添加任务" : "没有符合筛选条件的任务");
            emptyLabel.setForeground(SUBTEXT);
            emptyLabel.setBorder(padding(30, 20, 30, 20));
            taskListPanel.add(emptyLabel);
        }

        // revalidate：组件数量发生变化后，重新计算布局
        // repaint：重新绘制面板，使修改后的内容显示出来
        taskListPanel.revalidate();
        taskListPanel.repaint();
    }

    // ==================== 创建单个任务卡片 ====================

    private JPanel createTaskCard(StudyTask task) {

        JPanel card = surface(new BorderLayout(scale(16), 0));
        card.setBackground(itemColor(task.getId(), task.isCompleted()));
        card.setBorder(padding(12, 14, 12, 14));

        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        // JCheckBox是复选框，第二个参数决定初始是否被选中
        JCheckBox completedBox = new JCheckBox("", task.isCompleted());

        completedBox.setOpaque(false);
        completedBox.setFocusPainted(false);

        // ==================== 任务文字信息 ====================

        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(task.getTitle());
        titleLabel.setFont(font(Font.BOLD, 19));

        // 根据任务的完成状态设置文字样式
        if (task.isCompleted()) {

            // 已完成任务使用灰色文字
            titleLabel.setForeground(SUBTEXT);

            titleLabel.setFont(completedFont(titleLabel.getFont()));

        } else {

            // 未完成任务保持原来的文字颜色
            titleLabel.setForeground(TEXT);
        }

        // 部分旧任务可能没有设置日期，因此需要判断是否为null
        String date = task.getDate() == null
                ? "未设置日期"
                : task.getDate().toString();

        String category = task.getCategory() == null
                || task.getCategory().trim().isEmpty()
                ? "未分类"
                : task.getCategory();

        JLabel detailLabel = new JLabel(category + "    |    " + date);
        detailLabel.setFont(font(Font.PLAIN, 14));
        detailLabel.setForeground(CARD_DETAIL);
        detailLabel.setToolTipText(detailLabel.getText());

        titleLabel.setToolTipText(titleTip(titleLabel, task.getTitle()));
        infoPanel.add(titleLabel);
        infoPanel.add(Box.createVerticalStrut(scale(6)));
        infoPanel.add(detailLabel);

        if (task.getRemark() != null
                && !task.getRemark().trim().isEmpty()) {

            JLabel remarkLabel = new JLabel(task.getRemark());
            remarkLabel.setForeground(CARD_DETAIL);

            infoPanel.add(Box.createVerticalStrut(scale(6)));
            remarkLabel.setToolTipText(task.getRemark());
            infoPanel.add(remarkLabel);
        }

        // ==================== 操作按钮 ====================

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setOpaque(false);

        JButton editButton = cardAction("修改", BLUE);
        JButton deleteButton = cardAction("删除", new Color(171, 57, 69));

        actionPanel.add(editButton);
        actionPanel.add(deleteButton);

        card.add(completedBox, BorderLayout.WEST);
        card.add(infoPanel, BorderLayout.CENTER);
        card.add(actionPanel, BorderLayout.EAST);

        // 卡片可以随窗口变宽，但高度保持为内容所需的高度
        int height = card.getPreferredSize().height;
        card.setMinimumSize(new Dimension(0, height));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));

        // ==================== 事件监听 ====================

        completedBox.addActionListener(e -> {

            // isSelected()获取复选框当前是否被选中
            task.setCompleted(completedBox.isSelected());

            // 日期查询返回的是任务副本
            // 因此只修改task对象不会影响Service内部的数据
            // 必须调用updateTask将修改同步到真实任务中
            if (!taskService.updateTask(task)) {
                showError("任务不存在");
            }

            refreshTasks();
        });

        // 将当前任务传入弹窗，用于修改任务
        editButton.addActionListener(e -> showTaskDialog(task));

        deleteButton.addActionListener(e -> {

            // 删除前弹出确认窗口，防止用户误操作
            if (DeleteConfirmation.confirm(this, "确定删除任务：" + task.getTitle() + "？")) {

                if (taskService.deleteTask(task.getId())) {
                    refreshTasks();
                } else {
                    showError("任务不存在");
                }
            }
        });

        return card;
    }

    // ==================== 添加和修改任务 ====================

    // oldTask为null：添加任务
    // oldTask不为null：修改已有任务
    // 两种操作共用一个弹窗，避免重复编写输入框等界面代码
    private void showTaskDialog(StudyTask oldTask) {

        boolean editing = oldTask != null;

        // 修改任务时，将原有信息填入输入框
        // 指定显示列数，避免长标题把编辑窗口撑出屏幕。
        JTextField titleField = new JTextField(
                editing ? oldTask.getTitle() : "", 16
        );

        JTextField categoryField = new JTextField(
                editing ? oldTask.getCategory() : "", 16
        );

        LocalDate defaultDate = monthButton.isSelected() ? calendar.getSelectedDate() : selected;
        DatePicker dateField = new DatePicker(editing ? oldTask.getDate() : defaultDate, false);

        JTextField remarkField = new JTextField(
                editing ? oldTask.getRemark() : "", 16
        );

        JPanel formPanel = new JPanel(new GridLayout(4, 2, scale(10), scale(10)));

        formPanel.add(new JLabel("任务名称："));
        formPanel.add(titleField);

        formPanel.add(new JLabel("任务类别："));
        formPanel.add(categoryField);

        formPanel.add(new JLabel("日期："));
        formPanel.add(dateField);

        formPanel.add(new JLabel("备注："));
        formPanel.add(remarkField);

        int result = JOptionPane.showConfirmDialog(
                this,
                formPanel,
                editing ? "修改任务" : "添加任务",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String title = titleField.getText().trim();
            String category = categoryField.getText().trim();
            String remark = remarkField.getText().trim();

            // 直接获取日期选择器返回的LocalDate对象
            LocalDate date = dateField.getDate();

            StudyTask task = new StudyTask(
                    title, category, date, remark
            );

            if (editing) {

                // 修改任务必须保留原来的ID
                // Service通过ID查找需要修改的任务
                task.setId(oldTask.getId());

                // 修改其他信息时保留原来的完成状态
                task.setCompleted(oldTask.isCompleted());

                if (!taskService.updateTask(task)) {
                    showError("任务不存在");
                    return;
                }

            } else {

                // 添加任务时由Service自动分配ID
                taskService.addTask(task);
                if (monthButton.isSelected()) calendar.selectDate(date);
            }

            refreshTasks();

        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    // ==================== 通用辅助方法 ====================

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
