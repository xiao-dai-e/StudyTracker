package model;

import javax.swing.Timer;

public class PomodoroMode extends TimerMode{

    public static final int DEFAULT_MINUTES = 25;
    public static final int MAX_MINUTES = 24 * 60;
    private static final int DEFAULT_SECONDS = DEFAULT_MINUTES * 60;

    private Timer swingTimer;

    // 构造方法重载集中设置番茄钟的默认时长。
    public PomodoroMode(String category) {
        this(category, DEFAULT_MINUTES);
    }

    public PomodoroMode(String category, int minutes) {
        super("POMODORO", category);

        // 界面和构造方法共用同一范围，避免其他调用传入无效时长。
        if (minutes < 1 || minutes > MAX_MINUTES) {
            throw new IllegalArgumentException("番茄钟时长必须为 1 到 " + MAX_MINUTES + " 分钟");
        }
        this.setTotalSeconds(minutes * 60);
    }

    /**
     * 开始番茄钟
     * 从设定的总时间开始倒计时
     */
    @Override
    public void start() {
        if(this.isRunning()) {
            return;
        }
        if(this.getTotalSeconds() <=0) {
            this.setTotalSeconds(DEFAULT_SECONDS);
        }

        startTiming();

        startSwingTimer();
    }

    /**
     * 结束计时
     * 计时结束时生成 StudyRecord
     */
    @Override
    public void stop() {
        if (swingTimer != null) {
            swingTimer.stop();
        }
        this.setRunning(false);

        finish();
    }

    /**
     * 暂停计时
     * 停止计时器，保留当前时间
     */
    @Override
    public void pause() {
        if (!this.isRunning()) {
            return;
        }

        this.setRunning(false);

        if(swingTimer != null) {
            swingTimer.stop();
        }
    }

    /**
     * 继续计时
     * 从暂停前的状态继续计时
     */
    @Override
    public void resume() {
        if(this.isRunning()) {
            return;
        }

        this.setRunning(true);

        startSwingTimer();
    }

    private void startSwingTimer() {
        if (swingTimer == null) {
            // Swing 定时器只检查是否到点，实际专注时长由 TimerMode 累计。
            swingTimer = new Timer(1000, e -> {
                if (isRunning() && getRemainingSeconds() == 0) {
                    stop();
                }
            });
        }
        swingTimer.start();
    }
}
