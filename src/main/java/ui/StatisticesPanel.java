
package ui;

import model.StudyRecord;
import service.StatisticsService;

import javax.swing.*;
import java.awt.*;

import static ui.UiStyle.*;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import org.jfree.chart.annotations.CategoryTextAnnotation;
import org.jfree.chart.ui.TextAnchor;
import org.jfree.chart.ui.RectangleInsets;
import org.jfree.chart.block.BlockBorder;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.RangeType;

import java.text.DecimalFormat;

public class StatisticesPanel extends JPanel {

    private static final Color BG = new Color(245, 247, 250);
    private static final Color TEXT = new Color(38, 50, 65);
    private static final Color SUBTEXT = MUTED;
    private static final Color BLUE = ACCENT;
    private static final Color GREEN = new Color(31, 113, 87);
    private static final Color PURPLE = new Color(98, 75, 146);
    private final Map<String, Integer> categoryColors = new LinkedHashMap<>();

    private final StatisticsService statisticsService;

    private final JComboBox<String> periodBox;

    private final JLabel totalLabel;
    private final JLabel countLabel;
    private final JLabel averageLabel;

    // 这两个面板中的内容需要根据统计结果动态更新
    private final JPanel categoryPanel;
    private final JPanel recordsPanel;

    // 当前选中的统计日期，默认是今天
    private LocalDate selectedDate = LocalDate.now();

    // 显示当前查询日期的标签
    private final JLabel dateLabel = new JLabel();

    // 用于存放每日学习时长的柱状图
    private final JPanel trendPanel =
            surface(new BorderLayout());

    public StatisticesPanel(StatisticsService statisticsService) {

        this.statisticsService = statisticsService;

        setLayout(new BorderLayout(0, scale(20)));
        setBackground(BG);
        setBorder(padding(10, 10, 10, 10));

        // ==================== 顶部区域 ====================

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("学习统计");
        title.setFont(font(Font.BOLD, 27));
        title.setForeground(TEXT);

        periodBox = new JComboBox<>(
                new String[]{"单日", "本周", "本月"}
        );

        periodBox.setFont(font(Font.PLAIN, 16));
        periodBox.setPreferredSize(scaledSize(134, 36));

        header.add(title, BorderLayout.WEST);
        header.add(periodBox, BorderLayout.EAST);

        // 创建顶部容器，包含原来的标题栏和日期切换栏
        JPanel topPanel = new JPanel(new BorderLayout(0, scale(16)));
        topPanel.setOpaque(false);

        topPanel.add(header, BorderLayout.NORTH);
        topPanel.add(createDatePanel(), BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        // ==================== 主内容容器 ====================

        JPanel body = new ScrollablePanel();
        body.setBackground(BG);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        totalLabel = new JLabel("0 分钟");
        countLabel = new JLabel("0 次");
        averageLabel = new JLabel("0 分钟");

        JPanel summary = new JPanel(
                new GridLayout(1, 3, scale(16), 0)
        );

        summary.setOpaque(false);

        summary.add(createSummaryCard(
                "学习时长", totalLabel, BLUE, pastel(0)
        ));

        summary.add(createSummaryCard(
                "学习次数", countLabel, GREEN, pastel(1)
        ));

        summary.add(createSummaryCard(
                "平均每次时长", averageLabel, PURPLE, pastel(2)
        ));

        summary.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(summary);
        body.add(Box.createVerticalStrut(scale(18)));

        // ==================== 类别分布区域 ====================

        categoryPanel = surface(new FlowLayout());
        categoryPanel.setBackground(Color.WHITE);
        categoryPanel.setBorder(padding(20, 24, 20, 24));

        categoryPanel.setLayout(
                new BoxLayout(categoryPanel, BoxLayout.Y_AXIS)
        );

        // 每日学习趋势区域
        trendPanel.setBackground(Color.WHITE);
        trendPanel.setBorder(padding(20, 24, 20, 24));

        trendPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(trendPanel);
        body.add(Box.createVerticalStrut(scale(18)));

        categoryPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(categoryPanel);
        body.add(Box.createVerticalStrut(scale(18)));

        // ==================== 学习记录区域 ====================

        recordsPanel = surface(new FlowLayout());
        recordsPanel.setBackground(Color.WHITE);
        recordsPanel.setBorder(padding(20, 24, 20, 24));

        recordsPanel.setLayout(
                new BoxLayout(recordsPanel, BoxLayout.Y_AXIS)
        );

        recordsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(recordsPanel);

        // 防止内容较少时，统计卡片在垂直方向被拉得过高
        body.add(Box.createVerticalGlue());

        JScrollPane scrollPane = new JScrollPane(body);

        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(scale(16));

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        add(scrollPane, BorderLayout.CENTER);

        // 用户切换今日、本周、本月时重新读取统计结果
        periodBox.addActionListener(e -> refreshStatistics());

        refreshStatistics();
    }

    // 创建日期切换区域
    private JPanel createDatePanel() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, scale(10), 0)
        );

        panel.setOpaque(false);

        JButton previousButton = dateArrow(false, "上一日");
        JButton nextButton = dateArrow(true, "下一日");
        JButton todayButton = new JButton("今天");
        JButton chooseButton = new JButton("选择日期");

        dateLabel.setText(selectedDate.toString());
        dateLabel.setFont(
                font(Font.BOLD, 18)
        );

        // minusDays(1)：在当前日期的基础上减去一天
        previousButton.addActionListener(e -> {

            selectedDate = selectedDate.minusDays(1);

            refreshStatistics();
        });

        // plusDays(1)：在当前日期的基础上增加一天
        nextButton.addActionListener(e -> {

            selectedDate = selectedDate.plusDays(1);

            refreshStatistics();
        });

        todayButton.addActionListener(e -> {

            selectedDate = LocalDate.now();

            refreshStatistics();
        });

        chooseButton.addActionListener(e -> {

            // 直接复用之前已经封装好的日期选择器
            DatePicker picker = new DatePicker(
                    selectedDate, false
            );

            int result = JOptionPane.showConfirmDialog(
                    this,
                    picker,
                    "选择统计日期",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION
                    && picker.getDate() != null) {

                selectedDate = picker.getDate();

                refreshStatistics();
            }
        });

        panel.add(previousButton);
        panel.add(dateLabel);
        panel.add(nextButton);
        panel.add(chooseButton);
        panel.add(todayButton);

        return panel;
    }

    // ==================== 刷新统计数据 ====================

    public void refreshStatistics() {

        // 不再固定查询今天的数据，而是根据用户选择的日期查询
        // 原有的日、周、月统计方法都以这个日期为基准
        LocalDate today = selectedDate;

        dateLabel.setText(selectedDate.toString());

        int total;
        int count;
        double average;

        // Map中的键为学习类别，值为该类别的学习分钟数
        Map<String, Integer> categoryData;

        LocalDate startDate;
        LocalDate endDate;

        int period = periodBox.getSelectedIndex();

        if (period == 0) {

            // 使用已有Service的方法计算今日统计数据
            total = statisticsService.getTotalMinutesByDay(today);
            count = statisticsService.getStudyCountByDay(today);
            average = statisticsService.getAverageMinutesByDay(today);

            categoryData =
                    statisticsService.getCategoryMinutesByDay(today);

            startDate = today;
            endDate = today;

        } else if (period == 1) {

            total = statisticsService.getTotalMinutesByWeek(today);
            count = statisticsService.getStudyCountByWeek(today);
            average = statisticsService.getAverageMinutesByWeek(today);

            categoryData =
                    statisticsService.getCategoryMinutesByWeek(today);

            // previousOrSame：获取当天或之前最近的星期一
            // nextOrSame：获取当天或之后最近的星期日
            startDate = today.with(
                    TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)
            );

            endDate = today.with(
                    TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)
            );

        } else {

            int year = today.getYear();
            int month = today.getMonthValue();

            total = statisticsService.getTotalMinutesByMonth(year, month);

            count = statisticsService.getStudyCountByMonth(year, month);

            average =
                    statisticsService.getAverageMinutesByMonth(year, month);

            categoryData =
                    statisticsService.getCategoryMinutesByMonth(year, month);

            // 获取当前月份的第一天和最后一天
            startDate = today.withDayOfMonth(1);

            endDate = today.withDayOfMonth(today.lengthOfMonth());
        }

        totalLabel.setText(total + " 分钟");
        countLabel.setText(count + " 次");

        // %.1f表示浮点数保留一位小数
        averageLabel.setText(
                String.format("%.1f 分钟", average)
        );

        // 按存档中类别首次出现的次序分配颜色，与当前选择的周期及 Map 的遍历顺序无关。
        for (StudyRecord record : statisticsService.getRecordsByRange(LocalDate.MIN, LocalDate.MAX)) {
            String key = categoryName(record);
            categoryColors.computeIfAbsent(key, k -> categoryColors.size());
        }
        refreshCategoryChart(categoryData, total);

        refreshRecords(startDate, endDate);

        refreshTrendChart();
    }

    // ==================== 学习类别占比 ====================


    private void refreshCategoryChart(
            Map<String, Integer> data, int total) {

        // 清除上一次统计生成的图表
        categoryPanel.removeAll();

        JLabel heading = new JLabel("学习类别分布");
        heading.setFont(
                font(Font.BOLD, 19)
        );

        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        categoryPanel.add(heading);
        categoryPanel.add(Box.createVerticalStrut(scale(16)));

        if (data.isEmpty() || total <= 0) {

            categoryPanel.add(new JLabel("暂无学习数据"));

        } else {

            // DefaultPieDataset是饼图的数据集合
            // String表示类别名称，数值表示该类别的学习时长
            DefaultPieDataset<String> dataset =
                    new DefaultPieDataset<>();

            for (String key : categoryColors.keySet()) {
                if (data.containsKey(key)) dataset.setValue(key, data.get(key));
            }

            // 根据数据集合创建饼状图
            JFreeChart chart = ChartFactory.createPieChart(
                    null,      // 图表标题，外部已有标题，因此设为null
                    dataset,   // 用于绘制饼图的数据
                    false,     // 标签已显示类别名称
                    true,      // 鼠标悬停时显示数据提示
                    false      // 不生成网页链接
            );

            chart.setBackgroundPaint(Color.WHITE);

            // PiePlot负责控制饼图本身的显示样式
            PiePlot<?> plot = (PiePlot<?>) chart.getPlot();

            plot.setBackgroundPaint(Color.WHITE);
            plot.setOutlineVisible(false);
            plot.setShadowPaint(null);
            plot.setCircular(true);
            plot.setInteriorGap(0.06);
            plot.setSectionOutlinesVisible(true);
            plot.setDefaultSectionOutlinePaint(Color.WHITE);
            plot.setDefaultSectionOutlineStroke(new BasicStroke(scale(2)));
            plot.setLabelLinkPaint(new Color(176, 187, 202));
            plot.setLabelLinkStroke(new BasicStroke(scale(1)));
            plot.setLabelPaint(CARD_DETAIL);
            plot.setLabelBackgroundPaint(Color.WHITE);
            plot.setLabelShadowPaint(null);
            plot.setLabelOutlinePaint(null);

            plot.setLabelFont(
                    font(Font.PLAIN, 14)
            );

            // {0}表示类别名称，{1}表示数值，{2}表示占比
            plot.setLabelGenerator(
                    new StandardPieSectionLabelGenerator(
                            "{0}\n{1}分钟  {2}",
                            new DecimalFormat("0"),
                            new DecimalFormat("0.0%")
                    )
            );

            for (String category : dataset.getKeys()) {
                plot.setSectionPaint(category, chartColor(categoryColors.get(category)));
            }

            // ChartPanel是用于在Swing界面中显示图表的容器
            ChartPanel chartPanel = createChartPanel(chart);

            chartPanel.setPreferredSize(scaledSize(600, 280));
            chartPanel.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, scale(285))
            );

            // 让图表组件在统计卡片内部水平居中
            chartPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

            categoryPanel.add(chartPanel);
        }

        categoryPanel.revalidate();
        categoryPanel.repaint();
    }


    // ==================== 学习记录 ====================

    private String categoryName(StudyRecord record) {
        String name = record.getCategory();
        return name == null || name.trim().isEmpty() ? "未分类" : name;
    }

    private void refreshRecords(
            LocalDate startDate, LocalDate endDate) {

        recordsPanel.removeAll();

        JLabel heading = new JLabel("学习记录");
        heading.setFont(font(Font.BOLD, 19));
        heading.setForeground(TEXT);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        recordsPanel.add(heading);
        recordsPanel.add(Box.createVerticalStrut(scale(16)));

        List<StudyRecord> records = statisticsService.getRecordsByRange(startDate, endDate);
        records.sort((a, b) -> b.getDate().compareTo(a.getDate()));

        if (records.isEmpty()) {

            JLabel emptyLabel = new JLabel("所选时段暂无学习记录");
            emptyLabel.setForeground(SUBTEXT);

            recordsPanel.add(emptyLabel);

        } else {

            for (StudyRecord record : records) {

                JPanel row = new JPanel(new BorderLayout(scale(15), 0));

                row.setOpaque(false);
                row.setBorder(padding(9, 0, 9, 0));
                String name = categoryName(record);
                int index = categoryColors.get(name);
                JPanel badge = surface(new BorderLayout(scale(5), 0));
                badge.setBackground(pastel(index));
                badge.setBorder(padding(4, 10, 4, 10));
                JLabel dot = new JLabel("●");
                dot.setForeground(chartColor(index));
                dot.setFont(font(Font.PLAIN, 12));
                badge.add(dot, BorderLayout.WEST);
                JLabel category = new JLabel(name);
                category.setToolTipText(titleTip(category, name));
                category.setForeground(TEXT);
                category.setFont(font(Font.BOLD, 15));
                badge.add(category);
                badge.setPreferredSize(new Dimension(Math.min(scale(153), badge.getPreferredSize().width),
                        badge.getPreferredSize().height));

                String mode = "POMODORO".equals(record.getMode())
                        ? "番茄钟" : "自由计时";

                JLabel detail = new JLabel(
                        record.getDate() + "  |  " + mode
                );

                detail.setForeground(SUBTEXT);

                row.add(badge, BorderLayout.WEST);
                row.add(detail, BorderLayout.CENTER);
                JLabel duration = new JLabel(
                        record.getDurationMinutes() + " 分钟"
                );

                duration.setForeground(BLUE);

                duration.setFont(font(Font.BOLD, 16));
                row.add(duration, BorderLayout.EAST);

                row.setAlignmentX(Component.LEFT_ALIGNMENT);

                row.setMaximumSize(new Dimension(
                        Integer.MAX_VALUE,
                        row.getPreferredSize().height
                ));

                recordsPanel.add(row);

                // JSeparator用于绘制分隔线
                JSeparator separator = new JSeparator();
                separator.setMaximumSize(
                        new Dimension(Integer.MAX_VALUE, 1)
                );
                separator.setAlignmentX(Component.LEFT_ALIGNMENT);

                recordsPanel.add(separator);
            }
        }

        recordsPanel.revalidate();
        recordsPanel.repaint();
    }

    // ==================== 创建统计卡片 ====================

    private JPanel createSummaryCard(
            String title, JLabel number, Color color, Color background) {

        JPanel panel = surface(new FlowLayout());
        panel.setBackground(background);
        panel.setBorder(padding(14, 12, 14, 12));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(CARD_DETAIL);

        number.setForeground(color);
        number.setFont(font(Font.BOLD, 23));

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(scale(6)));
        panel.add(number);

        return panel;
    }

    // 展示以当前所选日期为终点的最近七天学习时长
    private void refreshTrendChart() {

        trendPanel.removeAll();

        // 保留七天合计，用每个类别的分钟数堆叠出当天的柱子。
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        Map<String, Integer> totals = new LinkedHashMap<>();
        Map<String, Map<String, Integer>> daily = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = selectedDate.minusDays(i);
            String key = date.toString().substring(5);
            int minutes = statisticsService.getTotalMinutesByDay(date);
            Map<String, Integer> parts = statisticsService.getCategoryMinutesByDay(date);
            // Service 的总时长包含空类别，分类统计会跳过它们。
            int missing = minutes - parts.values().stream().mapToInt(Integer::intValue).sum();
            if (missing > 0) parts.merge("未分类", missing, Integer::sum);
            totals.put(key, minutes);
            daily.put(key, parts);
        }
        for (String category : categoryColors.keySet()) {
            if (daily.values().stream().noneMatch(parts -> parts.containsKey(category))) continue;
            daily.forEach((day, parts) -> dataset.addValue(
                    parts.getOrDefault(category, 0), category, day));
        }
        boolean empty = dataset.getRowCount() == 0;
        if (empty) totals.forEach((day, value) -> dataset.addValue(value, "学习时长", day));

        JFreeChart chart = ChartFactory.createStackedBarChart(
                "最近七天学习趋势", null, "分钟", dataset);
        chart.setBackgroundPaint(Color.WHITE);

        Font font = font(Font.PLAIN, 14);

        chart.getTitle().setFont(
                font(Font.BOLD, 19)
        );

        chart.getCategoryPlot().setBackgroundPaint(Color.WHITE);
        chart.getCategoryPlot().setOutlineVisible(false);

        chart.getCategoryPlot()
                .getDomainAxis().setTickLabelFont(font);

        NumberAxis minutesAxis = (NumberAxis) chart.getCategoryPlot().getRangeAxis();
        chart.getCategoryPlot().setRangeGridlinePaint(new Color(222, 230, 241));
        BarRenderer bars = (BarRenderer) chart.getCategoryPlot().getRenderer();
        bars.setBarPainter(new StandardBarPainter());
        bars.setShadowVisible(false);
        bars.setMaximumBarWidth(0.09);
        bars.setDefaultLegendShape(new java.awt.geom.RoundRectangle2D.Double(
                -scale(6), -scale(6), scale(12), scale(12), scale(4), scale(4)));
        minutesAxis.setLabelFont(font);
        minutesAxis.setTickLabelFont(font);
        // 学习时长按整数分钟统计。全为零时也使用非负的、可读的刻度范围。
        minutesAxis.setRangeType(RangeType.POSITIVE);
        minutesAxis.setAutoRangeMinimumSize(1);
        minutesAxis.setStandardTickUnits(NumberAxis.createIntegerTickUnits());

        minutesAxis.setUpperMargin(0.17);
        for (int row = 0; row < dataset.getRowCount(); row++) {
            String category = dataset.getRowKey(row).toString();
            bars.setSeriesPaint(row, empty ? BLUE : chartColor(categoryColors.get(category)));
        }
        bars.setDefaultToolTipGenerator((data, row, column) -> data.getColumnKey(column)
                + "  " + data.getRowKey(row) + "  " + data.getValue(row, column) + " 分钟");
        totals.forEach((date, value) -> {
            if (value <= 0) return;
            CategoryTextAnnotation text = new CategoryTextAnnotation(value.toString(), date, value);
            text.setFont(font(Font.BOLD, 13));
            text.setTextAnchor(TextAnchor.BOTTOM_CENTER);
            text.setPaint(CARD_DETAIL);
            chart.getCategoryPlot().addAnnotation(text);
        });
        if (empty) {
            chart.removeLegend();
        } else {
            chart.getLegend().setFrame(BlockBorder.NONE);
            chart.getLegend().setLegendItemGraphicPadding(
                    new RectangleInsets(scale(3), scale(7), scale(3), scale(4)));
            chart.getLegend().setItemLabelPadding(
                    new RectangleInsets(scale(2), 0, scale(2), scale(5)));
            chart.getLegend().setItemFont(font(Font.PLAIN, 14));
            chart.getLegend().setItemPaint(CARD_DETAIL);
        }
        ChartPanel chartPanel = createChartPanel(chart);
        chartPanel.setPreferredSize(scaledSize(600, 280));

        trendPanel.add(chartPanel, BorderLayout.CENTER);

        trendPanel.revalidate();
        trendPanel.repaint();
    }

    private ChartPanel createChartPanel(JFreeChart chart) {
        // 字体尺寸已按 DPI 调整，让图表按真实组件尺寸绘制，避免画布二次拉伸。
        ChartPanel panel = new ChartPanel(chart);
        panel.setMinimumDrawWidth(1);
        panel.setMinimumDrawHeight(1);
        panel.setMaximumDrawWidth(Integer.MAX_VALUE);
        panel.setMaximumDrawHeight(Integer.MAX_VALUE);
        return panel;
    }
}
