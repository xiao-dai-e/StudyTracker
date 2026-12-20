package ui;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import static ui.UiStyle.*;
import service.TaskService;
import service.CountdownService;
import service.TimerService;
import service.StatisticsService;

public class MainFrame extends JFrame {
    private static final Color BACKGROUND=new Color(245,247,250);
    private static final Color WHITE=Color.WHITE;
    private static final Color TEXT=new Color(38,50,65);

    public MainFrame(TaskService taskService,
                     CountdownService countdownService,
                     TimerService timerService,
                     StatisticsService statisticsService){
        setTitle("拾光 StudyTracker");//设置窗口标题
        setAppIcons();
        Rectangle workArea = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        // 按显示缩放计算窗口尺寸，给任务栏和小屏幕保留空间。
        int availableWidth = Math.max(1, workArea.width - scale(16));
        int availableHeight = Math.max(1, workArea.height - scale(16));
        setSize(Math.min(scale(1080), availableWidth), Math.min(scale(740), availableHeight));
        setMinimumSize(new Dimension(Math.min(scale(820), availableWidth),
                Math.min(scale(540), availableHeight)));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);//设置关闭窗口是的行为 JFrame.EXIT_ON_CLOSE表示关闭这个窗口，结束这个应用程序
        setLocationRelativeTo(null);//让窗口显示在屏幕中央

        //设置主窗口布局
        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND);//设置窗口整体背景颜色
        //getContentPane()获取JFrame内部实际放置组件的内部区域

        //创建三个面板
        JPanel headerPanel=new JPanel(new BorderLayout());
        NavigationPanel navigationPanel=new NavigationPanel();//使用创建的导航栏类
        CardLayout cardLayout=new CardLayout();
        JPanel contentPanel=new JPanel(cardLayout);

        //设置顶部面板样式
        headerPanel.setBackground(WHITE);
        headerPanel.setBorder(padding(12, 22, 12, 22));

        //设置左侧导航面板样式
        navigationPanel.setBackground(WHITE);

        //设置右侧内容面板样式
        contentPanel.setBackground(BACKGROUND);
        contentPanel.setBorder(padding(12, 14, 12, 14));

        //创建顶部标题并设置字体和颜色
        JLabel headerTitle=new JLabel("拾光 StudyTracker");
        headerTitle.setFont(font(Font.BOLD, 23));
        headerTitle.setForeground(TEXT);

        //将标题放在顶部区域左侧
        headerPanel.add(headerTitle,BorderLayout.WEST);
        headerPanel.setPreferredSize(scaledSize(0, 56));

        TaskPanel taskPanel = new TaskPanel(taskService);
        contentPanel.add(
                taskPanel,
                NavigationPanel.PAGE_TASKS
        );

        CountdownPanel countdownPanel =
                new CountdownPanel(countdownService);

        contentPanel.add(
                countdownPanel,
                NavigationPanel.PAGE_COUNTDOWNS
        );

        TimerPanel timerPanel = new TimerPanel(timerService);

        contentPanel.add(
                centerPage(timerPanel, 880),
                NavigationPanel.PAGE_TIMER
        );

        StatisticesPanel statisticsPanel =
                new StatisticesPanel(statisticsService);

        contentPanel.add(
                statisticsPanel,
                NavigationPanel.PAGE_STATISTICS
        );

        //将三个面板加到主窗口
        add(headerPanel,BorderLayout.NORTH);
        add(navigationPanel,BorderLayout.WEST);
        add(centerPage(contentPanel, 1120), BorderLayout.CENTER);

        //监听导航栏按钮点击，根据按钮的页面标识切换右侧内容
        navigationPanel.addNavigationListener(e -> {

            String pageName = e.getActionCommand();

            // 返回任务页面时，从共享集合读取最新任务状态。
            if (NavigationPanel.PAGE_TASKS.equals(pageName)) {
                taskPanel.refreshTasks();
            }

            // 进入倒计时页面时，重新计算剩余天数
            if (NavigationPanel.PAGE_COUNTDOWNS.equals(pageName)) {
                countdownPanel.refreshCountdowns();
            }

            // 进入学习统计页面时，读取最新的学习记录
            if (NavigationPanel.PAGE_STATISTICS.equals(pageName)) {
                statisticsPanel.refreshStatistics();
            }

            cardLayout.show(contentPanel, pageName);

            navigationPanel.setSelectedPage(pageName);
        });
    }

    private void setAppIcons() {
        // Windows 根据显示缩放选择合适的位图，用于标题栏和运行中的任务栏按钮。
        List<Image> icons = new ArrayList<>();
        for (int size : new int[]{16, 20, 24, 32, 40, 48, 64, 96, 128, 256}) {
            URL resource = MainFrame.class.getResource("/icons/studytracker-" + size + ".png");
            if (resource != null) {
                icons.add(new ImageIcon(resource).getImage());
            }
        }
        setIconImages(icons);
    }

    private JPanel centerPage(JPanel content, int maxWidth) {
        // 页面占满可用高度。宽屏上限制卡片和图表的宽度，并水平居中。
        JPanel column = new JPanel(null) {
            @Override
            public void doLayout() {
                int width = Math.min(getWidth(), scale(maxWidth));
                content.setBounds((getWidth() - width) / 2, 0, width, getHeight());
            }
        };
        column.setBackground(BACKGROUND);
        column.add(content);
        return column;
    }
}
