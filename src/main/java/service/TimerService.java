package service;

import model.FreeMode;
import model.PomodoroMode;
import model.StudyRecord;
import model.TimerMode;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TimerService {
    // 使用 AppData 传入的列表，新增记录会同步反映到 AppData 和统计服务中。
    private final List<StudyRecord> studyRecords;
    private TimerMode currentTimer;
    private int nextId;

    public TimerService(List<StudyRecord> studyRecords) {

        if(studyRecords == null) {
            throw new IllegalArgumentException("学习记录集合不能为null");
        }

        this.studyRecords = studyRecords;
        this.nextId = calculateNextId(this.studyRecords);
    }

    private int calculateNextId(List<StudyRecord> records) {
        int maxId = 0;
        for(StudyRecord record : records) {
            if(record != null && record.getId() > maxId) {
                maxId = record.getId();
            }
        }
        return maxId + 1;
    }

    /**
     * 开始番茄计时
     */
    public void startPomodoro(String category) {
        startPomodoro(category, PomodoroMode.DEFAULT_MINUTES);
    }

    /**
     * 按指定分钟数开始番茄计时，沿用两种模式共用的启动和记录流程。
     */
    public void startPomodoro(String category, int minutes) {
        startTimer(new PomodoroMode(category, minutes));
    }

    /**
     * 开始自由计时
     */
    public void startFreeMode(String category) {
        startTimer(new FreeMode(category));
    }

    private void startTimer(TimerMode timerMode) {
        // 正在计时或暂停中的专注都必须先结束。
        if (currentTimer != null) {
            return;
        }
        currentTimer = timerMode;
        // 两种计时模式结束时都调用 finishStudy 处理学习记录。
        currentTimer.setTimerListener(this::finishStudy);
        currentTimer.start();
    }

    /**
     * 暂停当前计时器
     */
    public void pauseCurrentTimer() {
        if (currentTimer != null) {
            currentTimer.pause();
        }
    }

    /**
     * 继续当前计时器
     */
    public void resumeCurrentTimer() {
        if(currentTimer != null){
            currentTimer.resume();
        }
    }

    /**
     * 结束当前计时器，返回以最终冻结时长换算的分钟数，供界面显示。
     */
    public int stopCurrentTimer() {
        TimerMode timer = currentTimer;
        if (timer == null) {
            return 0;
        }
        timer.stop();
        return getRecordedMinutes(timer.getElapsedSeconds());
    }

    // 统一处理番茄钟和自由计时结束后的学习记录
    private void finishStudy(TimerMode timerMode, StudyRecord record) {
        // 已结束的计时器再次回调时，不新增记录，也不影响下一轮计时。
        if (timerMode != currentTimer) {
            return;
        }

        // 清除结束的计时器，允许开始下一轮。
        currentTimer = null;

        int minutes = getRecordedMinutes(timerMode.getElapsedSeconds());
        if (minutes == 0 || record == null) {
            return;
        }

        record.setDurationMinutes(minutes);
        // 计时器生成的记录尚未分配 ID。
        record.setId(nextId++);
        if (record.isValid()) {
            studyRecords.add(record);
        }
    }

    /**
     * 不足 30 秒返回 0，否则换算成分钟并向上取整。
     */
    public static int getRecordedMinutes(int seconds) {
        if (seconds < 30) {
            return 0;
        }
        // 浮点数除法保留不足一分钟的部分，供 Math.ceil 向上取整。
        return (int) Math.ceil(seconds / 60.0);
    }

    /**
     * 根据日期获取某一天的学习记录
     */
    private List<StudyRecord> getStudyRecordsByDate(LocalDate date) {
        List<StudyRecord> result = new ArrayList<>();

        for(StudyRecord record : studyRecords) {
            if (date != null && date.equals(record.getDate())) {
                result.add(record);
            }
        }
        return result;
    }

    /**
     * 获取某一天总学习时长（分钟）
     */
    public int getTotalMinutesByDate(LocalDate date) {
        int total = 0;

        for(StudyRecord record: getStudyRecordsByDate(date)) {
            total += record.getDurationMinutes();
        }
        return total;
    }

    /**
     * 获取某天学习记录的条数
     * 完成了几次学习
     */
    public int getStudyCountByDate(LocalDate date) {
        return getStudyRecordsByDate(date).size();
    }

    /**
     * 获取当前计时器对象
     * 主要供UI层获取状态
     */
    public TimerMode getCurrentTimer() {
        return currentTimer;
    }
}
