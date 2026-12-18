package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class AppData implements Serializable {//允许 AppData 对象被序列化
    private static final long serialVersionUID=1L;//序列化版本

    private List<StudyTask> tasks;
    private List<CountdownItem> countdowns;
    private List<StudyRecord> studyRecords;

    public AppData() {
        this.tasks=new ArrayList<>();
        this.countdowns=new ArrayList<>();
        this.studyRecords=new ArrayList<>();
    }

    public List<StudyTask> getTasks() {
        return tasks;
    }

    public List<CountdownItem> getCountdowns() {
        return countdowns;
    }

    public List<StudyRecord> getStudyRecords() {
        return studyRecords;
    }
}