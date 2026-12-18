package model;

import java.io.Serializable;
import java.time.LocalDate;

//序列化
//序列化是为了保存对象做准备，当你创建一个任务时这个对象存在于内存里，如果没有保存操作，关闭程序后下次启动就找不到这个任务了。
//如果要想找到需要把数据保存到文件中，序列化就是把对象转换成可以保存的数据。
//序列化：把对象转换成字节数据，可以写入文件。 反序列化：从字节数据恢复出对象，可以继续调用它的方法。
//序列化负责转换，文件读写负责保存和读取，它们通常配合使用。

public class StudyTask implements Serializable {//允许该类的对象被序列化
    private static final long serialVersionUID=1L;//序列化版本号，用于反序列化时检查类版本是否兼容

    private int id;//任务唯一标识
    private String title;//标题
    private String category;//任务类别
    private LocalDate date;//日期
    private String remark;//备注
    private boolean completed;//是否完成

    public StudyTask(String title, String category, LocalDate date, String remark) {
        this.title = title;
        this.category = category;
        this.date = date;
        this.remark = remark;
        this.completed = false;
    }//有参构造 1.id不用传入（TaskService类会自动分配id）2.completed不用传入，初始化为false（在updateTask方法中会更新）
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}