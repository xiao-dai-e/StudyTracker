package model;

public class FreeMode extends TimerMode {
    public FreeMode(String category) {
        super("FREE", category);
    }

    /**
     * 从 00:00 开始累计。界面定时读取已专注时长，自由计时没有自动结束条件。
     */
    @Override
    public void start() {
        if (!isRunning()) {
            startTiming();
        }
    }

    /** 暂停时保留已专注的时间。 */
    @Override
    public void pause() {
        setRunning(false);
    }

    /** 从暂停时保留的时长继续累计。 */
    @Override
    public void resume() {
        setRunning(true);
    }

    @Override
    public void stop() {
        pause();
        finish();
    }
}
