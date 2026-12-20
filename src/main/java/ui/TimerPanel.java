
package ui;

import model.PomodoroMode;
import model.TimerMode;
import service.TimerService;

import javax.swing.*;
import javax.swing.text.DefaultFormatter;
import javax.swing.text.DefaultFormatterFactory;
import java.awt.*;

import static ui.UiStyle.*;
import java.text.ParseException;
import java.time.LocalDate;

public class TimerPanel extends JPanel {

    private static final Color BG = new Color(245, 247, 250);
    private static final Color TEXT = new Color(38, 50, 65);
    private static final Color BLUE = ACCENT;
    private static final Color GREEN = new Color(24, 105, 85);
    private static final Color AMBER = new Color(126, 82, 24);
    private static final Color PURPLE = new Color(91, 66, 140);

    // 使用室友已经完成的TimerService处理计时业务
    private final TimerService timerService;

    private final JToggleButton pomodoroButton;
    private final JToggleButton freeButton;
    private final JSpinner pomodoroMinutes;
    private final JTextField categoryField;

    // 这些组件需要在多个方法中更新，因此声明为成员变量
    private final JLabel timeLabel;
    private final JLabel statusLabel;
    private final JPanel statusBadge;
    private final JLabel todayMinutesLabel;
    private final JLabel todayCountLabel;

    private final JButton startButton;
    private final JButton pauseButton;
    private final JButton stopButton;

    public TimerPanel(TimerService timerService) {

        this.timerService = timerService;

        setLayout(new BorderLayout(0, scale(12)));
        setBackground(BG);
        setBorder(padding(10, 10, 10, 10));

        JLabel title = new JLabel("专注计时");
        title.setFont(font(Font.BOLD, 27));
        title.setForeground(TEXT);

        add(title, BorderLayout.NORTH);

        // ==================== 计时卡片 ====================

        JPanel timerCard = surface(new FlowLayout());
        timerCard.setBackground(Color.WHITE);
        // 计时卡片保持内容所需的高度。缩小时整个内容区域可以滚动。
        timerCard.setBorder(padding(20, 16, 20, 16));
        timerCard.setLayout(
                new BoxLayout(timerCard, BoxLayout.Y_AXIS)
        );

        // 模式互斥，开始或暂停计时后锁定两个选项。
        pomodoroButton = createModeButton("番茄钟", pastel(0), BLUE);
        freeButton = createModeButton("自由计时", pastel(6), GREEN);
        ButtonGroup modes = new ButtonGroup();
        modes.add(pomodoroButton);
        modes.add(freeButton);
        pomodoroButton.setSelected(true);
        JPanel modeButtons = surface(new GridLayout(1, 2, scale(4), 0));
        modeButtons.setBackground(BG);
        modeButtons.setBorder(padding(3, 3, 3, 3));
        modeButtons.add(pomodoroButton);
        modeButtons.add(freeButton);

        JPanel modePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, scale(8), 0));
        modePanel.setOpaque(false);
        modePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        pomodoroMinutes = createPomodoroMinutesSpinner();
        pomodoroMinutes.setPreferredSize(scaledSize(96, 36));
        JLabel minutesLabel = new JLabel("时长（分钟）");
        minutesLabel.setForeground(CARD_DETAIL);
        minutesLabel.setLabelFor(pomodoroMinutes);
        modePanel.add(modeButtons);
        modePanel.add(minutesLabel);
        modePanel.add(pomodoroMinutes);
        modePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, modePanel.getPreferredSize().height));

        timerCard.add(modePanel);
        timerCard.add(Box.createVerticalStrut(scale(16)));

        statusLabel = new JLabel("准备开始", SwingConstants.CENTER);
        statusLabel.setFont(font(Font.BOLD, 15));
        statusBadge = surface(new BorderLayout());
        statusBadge.setBorder(padding(5, 18, 5, 18));
        statusBadge.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusBadge.setMaximumSize(scaledSize(126, 36));
        statusBadge.add(statusLabel);
        timerCard.add(statusBadge);
        timerCard.add(Box.createVerticalStrut(scale(6)));

        // 用大号字体突出当前计时时间
        timeLabel = new JLabel(formatSeconds(PomodoroMode.DEFAULT_MINUTES * 60));
        timeLabel.setFont(new Font("SansSerif", Font.BOLD, scale(82)));
        timeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        timerCard.add(timeLabel);
        timerCard.add(Box.createVerticalStrut(scale(10)));

        // ==================== 学习类别 ====================

        JPanel categoryPanel = new JPanel(new FlowLayout());
        categoryPanel.setOpaque(false);

        categoryField = new JTextField("Java", 15);

        // 第二个参数15表示输入框的首选列数
        // 并不是最多只能输入15个字符
        JLabel categoryLabel = new JLabel("学习类别");
        categoryLabel.setForeground(CARD_DETAIL);
        categoryLabel.setLabelFor(categoryField);
        categoryPanel.add(categoryLabel);
        categoryPanel.add(categoryField);

        timerCard.add(categoryPanel);
        timerCard.add(Box.createVerticalStrut(scale(14)));

        // ==================== 操作按钮 ====================

        JPanel buttonPanel = new JPanel(new FlowLayout(
                FlowLayout.CENTER, scale(15), 0
        ));
        buttonPanel.setOpaque(false);

        startButton = createButton(
                "开始专注", BLUE, Color.WHITE
        );

        pauseButton = createButton(
                "暂停", pastel(3), AMBER
        );

        stopButton = createButton(
                "结束", pastel(4), new Color(145, 49, 70)
        );

        buttonPanel.add(startButton);
        buttonPanel.add(pauseButton);
        buttonPanel.add(stopButton);

        timerCard.add(buttonPanel);

        // ==================== 今日统计 ====================

        todayMinutesLabel = new JLabel("0 分钟");
        todayCountLabel = new JLabel("0 次");

        JPanel summaryPanel = new JPanel(
                new GridLayout(1, 2, scale(16), 0)
        );

        summaryPanel.setOpaque(false);

        summaryPanel.add(createSummaryCard(
                "今日学习时长", todayMinutesLabel, pastel(0), BLUE
        ));

        summaryPanel.add(createSummaryCard(
                "今日学习次数", todayCountLabel, pastel(1), GREEN
        ));

        // 今日统计紧贴操作区。最大化时白色卡片不再占满窗口。
        JPanel cards = new JPanel(new BorderLayout(0, scale(16)));
        cards.setOpaque(false);
        cards.add(timerCard, BorderLayout.NORTH);
        cards.add(summaryPanel, BorderLayout.SOUTH);
        JPanel body = new ScrollablePanel();
        body.setLayout(new BorderLayout());
        body.setOpaque(false);
        body.add(cards, BorderLayout.NORTH);

        JScrollPane timerScrollPane = new JScrollPane(body);
        timerScrollPane.setBorder(null);
        timerScrollPane.setOpaque(false);
        timerScrollPane.getViewport().setOpaque(false);
        timerScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        add(timerScrollPane, BorderLayout.CENTER);

        // ==================== 事件监听 ====================

        // 用户改变计时模式时，更新初始显示时间
        pomodoroButton.addActionListener(e -> refreshDisplay());
        freeButton.addActionListener(e -> refreshDisplay());
        pomodoroMinutes.addChangeListener(e -> refreshDisplay());

        startButton.addActionListener(e -> startTimer());

        pauseButton.addActionListener(e -> pauseOrResume());

        stopButton.addActionListener(e -> stopTimer());

        // javax.swing.Timer每隔指定的毫秒数执行一次监听器
        // 每250毫秒读取一次TimerService的当前状态并刷新界面
        // 注意：真正的秒数仍由FreeMode和PomodoroMode负责计算
        Timer refreshTimer = new Timer(250, e -> refreshDisplay());

        refreshTimer.start();

        refreshDisplay();
    }

    private JSpinner createPomodoroMinutesSpinner() {
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(
                PomodoroMode.DEFAULT_MINUTES, 1, PomodoroMode.MAX_MINUTES, 1
        ));
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(spinner, "0");
        spinner.setEditor(editor);

        // 合法输入立即更新模型。无法解析的文字保留到点击开始时提示。
        DefaultFormatter formatter = new DefaultFormatter() {
            @Override
            public Object stringToValue(String text) throws ParseException {
                try {
                    int minutes = Integer.parseInt(text.trim());
                    if (minutes >= 1 && minutes <= PomodoroMode.MAX_MINUTES) {
                        return minutes;
                    }
                } catch (NumberFormatException ignored) {
                    // 空值、非整数和超出 int 容量的输入统一提示。
                }
                throw new ParseException("无效的番茄钟时长", 0);
            }
        };
        formatter.setOverwriteMode(false);
        formatter.setCommitsOnValidEdit(true);
        JFormattedTextField field = editor.getTextField();
        field.setFormatterFactory(new DefaultFormatterFactory(formatter));
        field.setFocusLostBehavior(JFormattedTextField.PERSIST);
        return spinner;
    }

    // ==================== 开始计时 ====================

    private void startTimer() {

        // currentTimer不为null说明已有一轮计时
        // 即使处于暂停状态，也不能重复创建计时器
        if (timerService.getCurrentTimer() != null) {
            return;
        }

        String category = categoryField.getText().trim();

        if (category.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "请输入学习类别",
                    "提示",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (pomodoroButton.isSelected()) {

            try {
                // 开始前再检查输入框里的文字，避免误用上一次有效的分钟数。
                pomodoroMinutes.commitEdit();
            } catch (ParseException e) {
                JOptionPane.showMessageDialog(
                        this,
                        "请输入 1 到 " + PomodoroMode.MAX_MINUTES + " 之间的整数分钟。",
                        "提示",
                        JOptionPane.WARNING_MESSAGE
                );
                ((JSpinner.DefaultEditor) pomodoroMinutes.getEditor()).getTextField().requestFocusInWindow();
                return;
            }
            timerService.startPomodoro(category, (Integer) pomodoroMinutes.getValue());

        } else {

            timerService.startFreeMode(category);
        }

        refreshDisplay();
    }

    // ==================== 暂停或继续 ====================

    private void pauseOrResume() {

        // TimerMode是FreeMode和PomodoroMode共同的父类
        // 使用父类引用，可以统一处理两种计时模式
        TimerMode currentTimer = timerService.getCurrentTimer();

        if (currentTimer == null) {
            return;
        }

        // 根据当前计时器的运行状态决定暂停还是继续
        if (currentTimer.isRunning()) {

            timerService.pauseCurrentTimer();

        } else {

            timerService.resumeCurrentTimer();
        }

        refreshDisplay();
    }

    // ==================== 结束计时 ====================

    private void stopTimer() {

        if (timerService.getCurrentTimer() == null) {
            return;
        }

        // 使用结束时冻结的专注时长生成提示，与保存的分钟数一致。
        int minutes = timerService.stopCurrentTimer();

        refreshDisplay();

        // 根据本次专注时间显示不同的结束提示
        String message;

        if (minutes == 0) {

            message = "本次专注不足30秒，不计入学习记录。";

        } else {


            message = "本次专注结束，预计记录 "
                    + minutes + " 分钟学习时间。";
        }

        JOptionPane.showMessageDialog(
                this,
                message,
                "学习结束",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ==================== 刷新界面 ====================

    private void refreshDisplay() {

        TimerMode currentTimer = timerService.getCurrentTimer();

        // active表示是否存在尚未结束的计时任务
        boolean active = currentTimer != null;

        // setEnabled控制组件是否可以被用户操作
        // 计时期间禁止重新开始、修改模式和学习类别
        startButton.setEnabled(!active);
        pomodoroButton.setEnabled(!active);
        freeButton.setEnabled(!active);
        categoryField.setEnabled(!active);
        pomodoroMinutes.setEnabled(!active && pomodoroButton.isSelected());
        timeLabel.setForeground(pomodoroButton.isSelected() ? BLUE : GREEN);

        pauseButton.setEnabled(active);
        stopButton.setEnabled(active);

        if (!active) {

            // 没有正在进行的计时时，显示初始时间
            timeLabel.setText(
                    pomodoroButton.isSelected()
                            ? formatSeconds((Integer) pomodoroMinutes.getValue() * 60)
                            : "00:00:00"
            );

            showStatus("准备开始", pastel(2), PURPLE);
            pauseButton.setText("暂停");

        } else {

            int seconds;

            // 番茄钟显示剩余秒数，自由计时显示累计秒数
            if ("POMODORO".equals(currentTimer.getModeName())) {

                seconds = currentTimer.getRemainingSeconds();

            } else {

                seconds = currentTimer.getElapsedSeconds();
            }

            timeLabel.setText(formatSeconds(seconds));

            // 根据当前状态改变提示文字和暂停按钮的名称
            if (currentTimer.isRunning()) {

                showStatus("专注学习中", pastel(1), GREEN);
                pauseButton.setText("暂停");

            } else {

                showStatus("计时已暂停", pastel(3), AMBER);
                pauseButton.setText("继续");
            }
        }

        // 从Service读取今天的真实学习记录
        LocalDate today = LocalDate.now();

        todayMinutesLabel.setText(
                timerService.getTotalMinutesByDate(today) + " 分钟"
        );

        todayCountLabel.setText(
                timerService.getStudyCountByDate(today) + " 次"
        );
    }

    // 将总秒数转换成时:分:秒的字符串
    private String formatSeconds(int seconds) {

        seconds = Math.max(0, seconds);

        int hours = seconds / 3600;
        int minutes = seconds % 3600 / 60;
        int remainingSeconds = seconds % 60;

        // %02d表示至少显示两位整数，不足两位时在前面补0
        return String.format(
                "%02d:%02d:%02d",
                hours, minutes, remainingSeconds
        );
    }

    // ==================== 样式辅助方法 ====================

    private void showStatus(String text, Color background, Color foreground) {
        statusLabel.setText(text);
        statusLabel.setForeground(foreground);
        statusBadge.setBackground(background);
    }

    private JToggleButton createModeButton(String text, Color background, Color foreground) {
        JToggleButton button = new JToggleButton(text);
        button.setPreferredSize(scaledSize(106, 36));
        button.setMargin(new Insets(0, 0, 0, 0));
        button.setBackground(BG);
        button.setForeground(CARD_DETAIL);
        button.setBorderPainted(false);
        button.putClientProperty("FlatLaf.style", String.format(
                "selectedBackground: #%06x; selectedForeground: #%06x",
                background.getRGB() & 0xffffff, foreground.getRGB() & 0xffffff));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JPanel createSummaryCard(
            String title, JLabel number, Color background, Color color) {

        JPanel panel = surface(new FlowLayout());
        panel.setBackground(background);
        panel.setBorder(padding(16, 20, 16, 20));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(CARD_DETAIL);
        titleLabel.setFont(font(Font.PLAIN, 16));

        number.setForeground(color);
        number.setFont(font(Font.BOLD, 28));

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(scale(10)));
        panel.add(number);

        return panel;
    }

    private JButton createButton(String text, Color bg, Color fg) {

        JButton button = new JButton(text);

        button.setFont(font(Font.PLAIN, 16));
        button.setBackground(bg);
        button.setForeground(fg);
        button.setBorderPainted(false);
        button.setMargin(new Insets(8, 24, 8, 24));

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return button;
    }
}
