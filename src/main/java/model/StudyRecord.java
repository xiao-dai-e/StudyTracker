package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class StudyRecord implements Serializable {
    // 反序列化时检查版本号。保留同一版本号时，类的结构也要保持兼容。
    private static final long serialVersionUID = 1L;

    private int id;//记录ID
    private LocalDate date;//学习日期
    private String category;//学习分类
    private  int durationMinutes;//学习时长（分钟为单位）
    private String mode;//计时模式：POMODORO / FREE
    private LocalDateTime startTime;//开始学习时间
    private LocalDateTime endTime;//结束学习时间

    public StudyRecord(LocalDate date, String category, int durationMinutes, String mode, LocalDateTime startTime, LocalDateTime endTime) {
        this.date = date;
        this.category = category;
        this.durationMinutes = durationMinutes;
        this.mode = mode;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getCategory() {
        return category;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getMode() {
        return mode;
    }

    /**
     * 校验当前记录是否合法
     * 日期、类别及模式必填，学习时长必须大于 0。
     */
    public boolean isValid() {
        return date != null
                && category != null
                && !category.trim().isEmpty()
                && durationMinutes > 0
                && mode != null
                && !mode.trim().isEmpty();
        //其中trim()是String自带的方法，作用是去掉字符串首尾的空白字符
    }

    @Override
    public String toString() {
        return "StudyRecord{" +
                "id=" + id +
                ", date=" + date +
                ", category='" + category + '\'' +
                ", durationMinutes=" + durationMinutes +
                ", mode='" + mode + '\'' +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                '}';
    }
}
