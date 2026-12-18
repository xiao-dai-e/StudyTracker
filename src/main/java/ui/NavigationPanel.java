package ui;

import javax.swing.*;
import static ui.UiStyle.*;
import java.awt.*;//颜色 尺寸 字体 布局 鼠标指针等
import java.awt.event.ActionListener;//监听用户操作的接口

/*
    1.创建四个导航按钮
    2.统一管理按钮的样式
    3.把用户点击事件交给MainFrame
    4.根据当前页面更新选中状态   */

public class NavigationPanel extends JPanel {
    //页面标识：导航按钮和MainFrame使用相同的名称，避免切换页面时写错
     static final String PAGE_TASKS="tasks";
     static final String PAGE_COUNTDOWNS="countdowns";
     static final String PAGE_TIMER="timer";
     static final String PAGE_STATISTICS="statistics";

    //统一管理导航按钮的颜色
    private static final Color SELECTED_BG=new Color(232,240,255);
    private static final Color SELECTED_TEXT=ACCENT;
    private static final Color NORMAL_TEXT=new Color(65,75,90);

    //保存四个按钮，后面需要根据当前页面修改按钮样式
    private final JButton tasksButton;
    private final JButton countdownsButton;
    private final JButton timerButton;
    private final JButton statisticsButton;

    public NavigationPanel(){
        setLayout(new BoxLayout(this,BoxLayout.Y_AXIS));//this指的是当前的NavigationPanel对象
        setBackground(Color.WHITE);
        setPreferredSize(scaledSize(180, 0));//setPreferredSize设置组件的首选尺寸
        setBorder(padding(24, 16, 24, 16));

        //导航栏标题
        JLabel navTitle=new JLabel("学习空间");
        navTitle.setFont(font(Font.BOLD, 17));
        navTitle.setForeground(new Color(38,50,65));
        navTitle.setAlignmentX(Component.LEFT_ALIGNMENT);// 对齐设置 左对齐

        add(navTitle);
        add(Box.createVerticalStrut(scale(20)));//创建一个固定高度的垂直空白区域防止“功能导航”第一个按钮紧紧挨在一起

        //创建四个导航按钮
        tasksButton=createNavButton("学习任务",PAGE_TASKS);
        countdownsButton=createNavButton("倒计时",PAGE_COUNTDOWNS);
        timerButton=createNavButton("计时器",PAGE_TIMER);
        statisticsButton=createNavButton("学习统计",PAGE_STATISTICS);

        //将按钮依次添加到导航栏
        add(tasksButton);
        add(Box.createVerticalStrut(scale(8)));//创建一个固定的垂直空白区域

        add(countdownsButton);
        add(Box.createVerticalStrut(scale(8)));

        add(timerButton);
        add(Box.createVerticalStrut(scale(8)));

        add(statisticsButton);

        //默认选中学习任务页面
        setSelectedPage(PAGE_TASKS);
    }

    //创建统一样式的导航按钮
    private JButton createNavButton(String text,String pageName){
        JButton button=new JButton(text);

        //设置页面标识，点击时MainFrame根据这个标识切换页面
        button.setIconTextGap(scale(10));
        button.setIcon(new Icon() {
            public int getIconWidth() { return scale(20); }
            public int getIconHeight() { return scale(20); }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D pen = (Graphics2D) g.create();
                pen.translate(x, y);
                pen.scale(getIconWidth()/20.0, getIconHeight()/20.0);
                pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                pen.setColor(c.getForeground());
                pen.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                switch (pageName) {
                    case PAGE_TIMER:
                        pen.drawOval(2,2,16,16);
                        pen.drawPolyline(new int[]{10,10,14}, new int[]{5,10,12},3);
                        break;
                    case PAGE_STATISTICS:
                        for (int i=0;i<3;i++) pen.fillRoundRect(2+6*i,11-4*i,4,7+4*i,2,2);
                        break;
                    case PAGE_TASKS:
                        pen.drawRoundRect(2,2,16,16,5,5);
                        pen.drawPolyline(new int[]{6,9,14}, new int[]{10,13,7},3);
                        break;
                    default:
                        pen.drawRoundRect(2,4,16,14,4,4);
                        pen.drawLine(2,9,18,9);
                        pen.drawLine(6,2,6,6);
                        pen.drawLine(14,2,14,6);
                }
                pen.dispose();
            }
        });
        button.setActionCommand(pageName);

        button.setFont(font(Font.PLAIN, 17));
        button.setHorizontalAlignment(SwingConstants.LEFT);//表示按钮内部的文字靠左显示
        button.setBorder(padding(10, 10, 10, 10));
        button.setFocusPainted(false);//不绘制按钮获得焦点时的提示效果
        button.setBorderPainted(false);//不绘制按钮边框
        button.setContentAreaFilled(true);//不绘制按钮默认的内容区域背景
        button.setOpaque(false);//表示按钮是不透明组件 允许绘制自己的背景

        //让按钮在导航栏中占据合适的宽度和高度
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, scale(48)));//integer.MAX_VALUE表示按钮的最大宽度不受限制，高度按显示缩放计算
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));//设置鼠标指针的样式 HAND_CURSOR表示手型指针，表示按钮可以点击

        return button;
    }

    //让MainFrame给四个按钮统一添加监听器
    public void addNavigationListener(ActionListener listener){
        tasksButton.addActionListener(listener);
        countdownsButton.addActionListener(listener);
        timerButton.addActionListener(listener);
        statisticsButton.addActionListener(listener);
    }

    //根据当前显示的页面，更新对应按钮的选中样式
    public void setSelectedPage(String pageName){
        updateButtonStyle(tasksButton,PAGE_TASKS.equals(pageName));
        updateButtonStyle(countdownsButton,PAGE_COUNTDOWNS.equals(pageName));
        updateButtonStyle(timerButton,PAGE_TIMER.equals(pageName));
        updateButtonStyle(statisticsButton,PAGE_STATISTICS.equals(pageName));
    }

    //设置单个按钮的选中或普通状态
    private void updateButtonStyle(JButton button,boolean selected){
        button.setFont(font(selected ? Font.BOLD : Font.PLAIN, 17));
        if(selected){
            button.setBackground(SELECTED_BG);
            button.setForeground(SELECTED_TEXT);
        }else{
            button.setBackground(Color.WHITE);
            button.setForeground(NORMAL_TEXT);
        }
    }
}
