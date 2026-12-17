package service;

import model.StudyRecord;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatisticsService {

    //内部保存所有学习记录
    private final List<StudyRecord> studyRecords;

    /**
     * 带初始记录列表的构造方法
     * 适合程序启动时，把DataManager读取出来的数据直接传进来
     */
    public StatisticsService(List<StudyRecord> studyRecords) {

        if(studyRecords == null) {
            throw new IllegalArgumentException("学习记录集合不能为null");
        }
        this.studyRecords = studyRecords;
    }

    /**
     * 获取某一天的所有学习记录
     */
    private List<StudyRecord> getRecordsByDate(LocalDate date) {
        List<StudyRecord> result = new ArrayList<>();

        for(StudyRecord record : studyRecords) {
            if(record.getDate() != null && record.getDate().equals(date)) {
                result.add(record);
            }
        }
        return result;
    }

    /**
     * 获取某一周的所有的学习记录
     * 规定：一周从周一到周日
     */
    private List<StudyRecord> getRecordsByWeek(LocalDate date) {
        LocalDate startOfWeek = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        // previousOrSame 从所选日期回溯到周一。如果当天是周一，就保留该日期。
        LocalDate endOfWeek = startOfWeek.plusDays(6);//周一往后加六天即周末
        return getRecordsByRange(startOfWeek, endOfWeek);
    }

    /**
     * 获取某一个月的所有学习记录
     */
    private List<StudyRecord> getRecordsByMonth(int year, int month) {
        LocalDate firstDay = LocalDate.of(year, month, 1);
        LocalDate lastDay = firstDay.with(TemporalAdjusters.lastDayOfMonth());//调整到最后一天
        return getRecordsByRange(firstDay, lastDay);
    }

    /** 获取起止日期之间的记录，包含两端。返回新列表，供界面独立排序。 */
    public List<StudyRecord> getRecordsByRange(LocalDate startDate, LocalDate endDate) {
        List<StudyRecord> result = new ArrayList<>();

        for(StudyRecord record : studyRecords) {
            if (record.getDate() == null) {
                continue;
            }

            LocalDate recordDate = record.getDate();
            if(!recordDate.isBefore(startDate) && !recordDate.isAfter(endDate)) {
                result.add(record);
            }
        }
        return result;
    }

    /**
     * 统计某一天的总学习时长（分钟）
     */
    public int getTotalMinutesByDay(LocalDate date) {
        return totalMinutes(getRecordsByDate(date));
    }

    /**
     * 统计某一天不同类别的学习时间
     */
    public Map<String, Integer> getCategoryMinutesByDay(LocalDate date) {
        return categoryMinutes(getRecordsByDate(date));
    }

    /**
     * 统计某天的学习次数
     */
    public int getStudyCountByDay(LocalDate date) {
        return getRecordsByDate(date).size();
    }

    /**
     * 统计某天的平均每次学习时长
     */
    public double getAverageMinutesByDay(LocalDate date) {
        return averageMinutes(getRecordsByDate(date));
    }

    /**
     * 统计某一周的总学习时长
     * 按周计算：从Monday到Sunday
     */
    public int getTotalMinutesByWeek(LocalDate date) {
        return totalMinutes(getRecordsByWeek(date));
    }

    /**
     * 统计某一周内，按学习类别分组的学习时间
     */
    public Map<String, Integer> getCategoryMinutesByWeek(LocalDate date) {
        return categoryMinutes(getRecordsByWeek(date));
    }

    /**
     * 统计某一周的学习次数
     */
    public int getStudyCountByWeek(LocalDate date) {
        return getRecordsByWeek(date).size();
    }

    /**
     * 统计某一周平均每次学习时长
     */
    public double getAverageMinutesByWeek(LocalDate date) {
        return averageMinutes(getRecordsByWeek(date));
    }

    /**
     * 统计某月的总学习时长
     */
    public int getTotalMinutesByMonth(int year, int month) {
        return totalMinutes(getRecordsByMonth(year, month));
    }

    /**
     * 统计某月按类别分组的学习时长
     */
    public Map<String, Integer> getCategoryMinutesByMonth(int year, int month) {
        return categoryMinutes(getRecordsByMonth(year, month));
    }

    /**
     * 统计某月平均每次学习时长
     */
    public double getAverageMinutesByMonth(int year, int month) {
        return averageMinutes(getRecordsByMonth(year, month));
    }
    /**
     * 统计某月学习次数
     */
    public int getStudyCountByMonth(int year, int month) {
        return getRecordsByMonth(year, month).size();
    }

    private int totalMinutes(List<StudyRecord> records) {
        int total = 0;
        for (StudyRecord record : records) {
            total += record.getDurationMinutes();
        }
        return total;
    }

    private double averageMinutes(List<StudyRecord> records) {
        if (records.isEmpty()) {
            return 0;
        }
        return (double) totalMinutes(records) / records.size();
    }

    private Map<String, Integer> categoryMinutes(List<StudyRecord> records) {
        Map<String, Integer> result = new HashMap<>();
        for (StudyRecord record : records) {
            String category = record.getCategory();
            // 空类别仍参与总时长和次数统计，只从类别分布中跳过。
            if (category == null || category.trim().isEmpty()) {
                continue;
            }

            int oldValue = result.getOrDefault(category, 0);
            result.put(category, oldValue + record.getDurationMinutes());
        }
        return result;
    }
}
