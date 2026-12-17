package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 保存两种计时模式共享的状态，子类实现启动、暂停、继续和结束的具体行为。
 */
public abstract class TimerMode implements Serializable{
    private static final long serialVersionUID = 1L;

    private String modeName;//计时模式名称，POMODORO或FREE

    private int totalSeconds;

    // 用单调时钟累计每段专注时间，Swing 回调延迟和系统时间调整不影响已专注时长。
    private long elapsedNanos;
    private transient long runningSince;

    private boolean running;//是否正在计时

    private String category;//当前学习类别

    private LocalDateTime startTime;//计时开始时间

    private LocalDateTime endTime;//计时结束时间

    // transient 让序列化跳过运行时回调。
    private transient TimerListener timerListener;

    @FunctionalInterface
    public interface TimerListener {
        void onFinish(TimerMode timerMode, StudyRecord studyRecord);
    }

    protected TimerMode(String modeName, String category) {
        this.modeName = modeName;
        this.category = category;
    }

    //抽象方法：子类必须实现

    /**
     * 开始计时
     * 番茄钟：从设定的时间倒计时
     * 自由计时：从00：00开始计时
     */
    public abstract void start();

    /**
     * 暂停计时
     * 用户点击暂停按钮，计时器停止倒计时，但是记录下当前时间，等用户点击继续按钮，再继续倒计时
     */
    public abstract void pause();

    /**
     * 继续计时
     * 从暂停时记录的时间继续计时
     */
    public abstract void resume();

    /**
     * 结束计时
     * 生成StudyRecord
     */
    public abstract void stop();

    public String getModeName() {
        return modeName;
    }

    public int getTotalSeconds() {
        return totalSeconds;
    }

    public void setTotalSeconds(int totalSeconds) {
        this.totalSeconds = totalSeconds;
    }

    public int getElapsedSeconds() {
        long nanos = elapsedNanos;
        if (running) {
            nanos += System.nanoTime() - runningSince;
        }
        long seconds = TimeUnit.NANOSECONDS.toSeconds(nanos);
        // 界面线程延迟处理番茄钟结束事件时，时长仍以设定的总时长为上限。
        long limit = totalSeconds > 0 ? totalSeconds : Integer.MAX_VALUE;
        return (int) Math.min(seconds, limit);
    }

    public boolean isRunning() {
        return running;
    }

    protected void startTiming() {
        elapsedNanos = 0;
        startTime = LocalDateTime.now();
        endTime = null;
        setRunning(true);
    }

    protected void setRunning(boolean running) {
        if (this.running == running) {
            return;
        }
        long now = System.nanoTime();
        if (running) {
            runningSince = now;
        } else {
            // 暂停时保存这一段的纳秒数，继续后仍保留不足一秒的部分。
            elapsedNanos += now - runningSince;
        }
        this.running = running;
    }

    public void setTimerListener(TimerListener timerListener) {
        this.timerListener = timerListener;
    }

    /**
     * 获取剩余时间（秒）
     */
    public int getRemainingSeconds() {
        if(totalSeconds <= 0){
            return 0;
        }
        return totalSeconds - getElapsedSeconds();
    }

    /**
     * 生成结束记录并交给监听器。TimerService 决定是否记录及最终分钟数。
     */
    protected void finish() {
        if (startTime == null) {
            startTime = LocalDateTime.now();
        }
        endTime = LocalDateTime.now();

        int elapsedSeconds = getElapsedSeconds();
        int minutes = elapsedSeconds / 60;
        if (minutes == 0 && elapsedSeconds > 0) {
            minutes = 1;
        }

        StudyRecord record = new StudyRecord(
                LocalDate.now(), category, minutes, modeName, startTime, endTime
        );
        if (timerListener != null) {
            timerListener.onFinish(this, record);
        }
    }
}
