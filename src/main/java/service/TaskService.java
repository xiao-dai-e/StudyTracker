package service;

import model.StudyTask;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TaskService{
    private final List<StudyTask> tasks;
    private int nextId;//用来记录下一个 ID

    //TaskService类的有参构造
    public TaskService(List<StudyTask> tasks){//外部传入集合
        if(tasks==null){
            throw new IllegalArgumentException("任务集合不能为null");
        }

        //共用外部传入的任务集合，让Service的增删改同步反映到该集合中
        this.tasks=tasks;

        //找出最大Id
        //根据已有任务的最大id确定下一个id，避免新增任务与已有任务的id重复
        int maxId=0;
        for(StudyTask task:tasks){
            if(task==null){
                throw new IllegalArgumentException("任务列表中不能包含null");
            }

            if(task.getId() > maxId){
                maxId=task.getId();
            }
        }

        nextId=maxId+1;
    }

    public StudyTask addTask(StudyTask task){//返回对象只是为了让调用者拿到添加后的任务信息
        if(task==null){
            throw new IllegalArgumentException("任务不能为null");
        }

        if(task.getTitle()==null||task.getTitle().trim().isEmpty()){
            throw new IllegalArgumentException("任务标题不能为空");
        }

        if(task.getDate()==null){
            throw new IllegalArgumentException("任务日期不能为空");
        }

        //复制传入的任务，避免调用者之后修改原对象时影响内部任务
        StudyTask taskCopyInter=copyTask(task);

        taskCopyInter.setId(nextId);

        tasks.add(taskCopyInter);

        nextId++;

        // 返回任务副本，避免调用者通过返回对象修改内部任务。
        return copyTask(taskCopyInter);
    }

    //按id查找任务并更新其他字段，保留原id；找到返回true，找不到返回false
    public boolean updateTask(StudyTask updateTask){
         if(updateTask==null){
             throw new IllegalArgumentException("更新的任务不能为null");
         }

         if(updateTask.getTitle()==null||
            updateTask.getTitle().trim().isEmpty()){
             throw new IllegalArgumentException("更新的任务标题不能为空");
         }

        if(updateTask.getDate() == null){
            throw new IllegalArgumentException("任务日期不能为空");
        }

         //for-each遍历更新 id不用更新
         for(StudyTask task:tasks){
             if(updateTask.getId()==task.getId()){
                 task.setTitle(updateTask.getTitle());
                 task.setCategory(updateTask.getCategory());
                 task.setDate(updateTask.getDate());
                 task.setRemark(updateTask.getRemark());
                 task.setCompleted(updateTask.isCompleted());
                 return true;
             }
         }
        return false;
    }

    //按id查找并删除任务；删除成功返回true，找不到返回false
    public boolean deleteTask(int id){
        //for循环
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId() == id) {
                tasks.remove(i);
                return true;
            }
        }

        return false;
    }

    //创建独立的任务副本；String和LocalDate都不可变，可以安全共享它们的引用
    private StudyTask copyTask(StudyTask source){
        StudyTask copy=new StudyTask(
                source.getTitle(),
                source.getCategory(),
                source.getDate(),
                source.getRemark()
        );

        //id和completed属性需要单独设置 因为有参构造中没有传入这两个属性
        copy.setId(source.getId());
        copy.setCompleted(source.isCompleted());

        return copy;
    }

    //使用深拷贝 防止外部通过对象修改
    public List<StudyTask> getAllTasks(){
        List<StudyTask> result=new ArrayList<>();

        for(StudyTask task:tasks){

            result.add(copyTask(task));
        }

        return result;
    }

    public List<StudyTask> getTasksByDate(LocalDate date){
        if(date==null){
            throw new IllegalArgumentException("查询日期不能为空");
        }

        List<StudyTask> result=new ArrayList<>();

        for(StudyTask task:tasks){
            if(date.equals(task.getDate())){
                result.add(copyTask(task));
            }
        }

        return result;
    }

    public int getCompletedCount(LocalDate date){
        if(date == null){
            throw new IllegalArgumentException("查询日期不能为空");
        }

        int count=0;
        for(StudyTask task:tasks){
            if(task.isCompleted()&&date.equals(task.getDate())){
                count++;
            }
        }
        return count;
    }

    public int getPendingCount(LocalDate date){
        if(date == null){
            throw new IllegalArgumentException("查询日期不能为空");
        }

        int count=0;
        for(StudyTask task:tasks){
            if(date.equals(task.getDate())&&!task.isCompleted()){
                count++;
            }
        }

        return count;
    }

    public List<StudyTask> getOverdueTasks(){
        List<StudyTask> result=new ArrayList<>();

        LocalDate today=LocalDate.now();

        for(StudyTask task:tasks){
            if(!task.isCompleted()
               &&task.getDate()!=null
               &&task.getDate().isBefore(today)
               ){
                result.add(copyTask(task));
            }
        }

        return result;
    }
}