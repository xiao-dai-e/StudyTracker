package ui;

import model.AppData;
import service.CountdownService;
import service.StatisticsService;
import service.TaskService;
import service.TimerService;
import storage.DataManager;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        DataManager dataManager = new DataManager();

        AppData appData;
        try {
            appData = dataManager.load();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            // 读取失败时停止启动，避免空数据被自动保存或窗口关闭流程写回原文件。
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    null,
                    "无法读取 data/study_data.dat，原文件已保留。\n" + e.getMessage(),
                    "数据读取失败",
                    JOptionPane.ERROR_MESSAGE
            ));
            return;
        }

        TaskService taskService = new TaskService(appData.getTasks());
        CountdownService countdownService = new CountdownService(appData.getCountdowns());
        TimerService timerService = new TimerService(appData.getStudyRecords());
        StatisticsService statisticsService = new StatisticsService(appData.getStudyRecords());

        // 将创建和显示界面的操作安排到 Swing 事件分发线程（EDT）执行。
        SwingUtilities.invokeLater(() -> {

            UiStyle.install();

            MainFrame frame = new MainFrame(
                    taskService,
                    countdownService,
                    timerService,
                    statisticsService
            );

            // 不直接关闭程序，先执行下面的窗口关闭监听器
            frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

           // 每隔30000毫秒（30秒）自动保存一次数据
            // 四个 Service 使用 AppData 中的集合，因此保存一个 AppData 对象即可。
            Timer autoSaveTimer = new Timer(30000, e -> {
                try {
                    dataManager.save(appData);
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            });

            autoSaveTimer.start();

           // WindowAdapter是窗口事件适配器
           // 我们只需要重写关心的窗口关闭方法
            frame.addWindowListener(new WindowAdapter() {

                // 用户点击窗口右上角的关闭按钮时自动执行
                @Override
                public void windowClosing(WindowEvent e) {

                    try {
                        // 关闭程序之前保存最新数据
                        dataManager.save(appData);

                        // 停止自动保存定时器
                        autoSaveTimer.stop();

                        // 结束整个应用程序
                        System.exit(0);

                    } catch (IOException ex) {
                        ex.printStackTrace();

                        // 保存失败时不关闭窗口，避免直接丢失数据
                        JOptionPane.showMessageDialog(
                                frame,
                                "数据保存失败：" + ex.getMessage(),
                                "保存失败",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            });

            frame.setVisible(true);
        });
    }
}