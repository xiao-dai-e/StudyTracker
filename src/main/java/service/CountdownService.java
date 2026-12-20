package service;

import model.CountdownItem;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class CountdownService{
    private final List<CountdownItem> countdowns;
    private int nextId;//用来记录下个id

    public CountdownService(List<CountdownItem> countdowns){//外部传入集合
        if(countdowns==null){
            throw new IllegalArgumentException("倒计时集合不能为null");
        }

        this.countdowns=countdowns;

        int maxId=0;
        for(CountdownItem countdown:countdowns){
            if(countdown==null){
                throw new IllegalArgumentException("倒计时集合中的元素不能为null");
            }

            if(countdown.getId()>maxId){
                maxId=countdown.getId();
            }

        }

        nextId=maxId+1;

    }

    public CountdownItem addCountdown(CountdownItem item){
        if(item==null){
            throw new IllegalArgumentException("要添加的倒计时不能为null");
        }

        if(item.getTitle()==null||item.getTitle().trim().isEmpty()){
            throw new IllegalArgumentException("倒计时标题不能为空");
        }

        if(item.getTargetDate()==null){
            throw new IllegalArgumentException("倒计时目标日期不能为空");
        }

        //复制传入对象，避免外部之后修改原对象时影响内部数据
        CountdownItem interItem=copyCountdownItem(item);

        interItem.setId(nextId);

        countdowns.add(interItem);
        nextId++;

        //返回副本，让调用者获取分配后的id，同时避免暴露内部对象
        return copyCountdownItem(interItem);
    }

    public boolean updateCountdown(CountdownItem updateItem){
        if(updateItem==null){
            throw new IllegalArgumentException("更新的倒计时不能为null");
        }

        if(updateItem.getTitle()==null||updateItem.getTitle().trim().isEmpty()){
            throw new IllegalArgumentException("更新的倒计时标题不能为空");
        }

        if(updateItem.getTargetDate()==null){
            throw new IllegalArgumentException("更新的倒计时目标日期不能为空");
        }

        for(CountdownItem countdown:countdowns){
            if(countdown.getId()==updateItem.getId()){
                countdown.setTitle(updateItem.getTitle());
                countdown.setTargetDate(updateItem.getTargetDate());
                countdown.setRemark(updateItem.getRemark());
                return true;
            }
        }
        return false;
    }

    public boolean deleteCountdown(int id){
        for (int i = 0; i < countdowns.size(); i++) {
            if(countdowns.get(i).getId()==id){
                countdowns.remove(i);
                return true;
            }
        }
        return false;
    }

    //返回新集合及每个倒计时的副本，避免外部通过查询结果修改内部结果
    public List<CountdownItem> getAllCountdowns(){
        List<CountdownItem> result=new ArrayList<>();

        for(CountdownItem countdown:countdowns){
            result.add(copyCountdownItem(countdown));
        }
        return result;
    }

    //计算今天距离目标日期相差的天数：未来为正数，今天为0，过去为负数
    public long calculateRemainingDays(LocalDate targetDate){
        if(targetDate==null){
            throw new IllegalArgumentException("目标日期不能为空");
        }

        return ChronoUnit.DAYS.between(LocalDate.now(),targetDate);//ChronoUnit.DAYS表示以天为单位
                                                                  //between（开始日期，结束日期）计算两个日期相差的天数
    }

    //创建独立的倒计时副本；String和LocalDate不可变，可以安全共享引用
    private CountdownItem copyCountdownItem(CountdownItem source){
        CountdownItem copy=new CountdownItem(
                source.getTitle(),
                source.getTargetDate(),
                source.getRemark()
        );
        copy.setId(source.getId());
        return copy;
    }

}