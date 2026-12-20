package model;

import java.io.Serializable;
import java.time.LocalDate;

public class CountdownItem implements Serializable{//允许倒计时对象被序列化
    private static final long serialVersionUID=1L;//序列化版本号

    private int id;//倒计时的唯一标识
    private String title;//标题
    private LocalDate targetDate;//目标日期  保存目标日期；剩余天数由CountdownService根据当天日期动态计算
    private String remark;//备注

    //CountdownItem类的有参构造 id不用传入（CountdownService类会自动分配id）
    public CountdownItem(String title, LocalDate targetDate, String remark) {
        this.title = title;
        this.targetDate = targetDate;
        this.remark = remark;
    }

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

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
