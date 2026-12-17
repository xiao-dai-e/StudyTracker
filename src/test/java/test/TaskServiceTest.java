package test;

import model.StudyTask;
import service.TaskService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class TaskServiceTest {
    public static void main(String[] args) {
        List<StudyTask> tasks=new ArrayList<>();

        StudyTask task1=new StudyTask("java复习",null, LocalDate.now(),null);
        StudyTask task2=new StudyTask("数据结构复习",null, LocalDate.now(),null);
        StudyTask task3=new StudyTask("C语言复习",null, LocalDate.now().minusDays(1),null);
        StudyTask task4=new StudyTask("java复习",null, LocalDate.now().plusDays(1),null);

        task1.setCompleted(true);

        TaskService taskService=new TaskService(tasks);

        taskService.addTask(task1);
        taskService.addTask(task2);
        taskService.addTask(task3);
        taskService.addTask(task4);

        int num1=taskService.getTasksByDate(LocalDate.now()).size();
        int num2=taskService.getCompletedCount(LocalDate.now());
        int num3=taskService.getPendingCount(LocalDate.now());
        int num4=taskService.getTasksByDate(LocalDate.now().minusDays(1)).size();
        int num5=taskService.getTasksByDate(LocalDate.now().plusDays(1)).size();
        int num6=taskService.getPendingCount(LocalDate.now());
        int num7=taskService.getAllTasks().size();

        System.out.println(num1);
        System.out.println(num2);
        System.out.println(num3);
        System.out.println(num4);
        System.out.println(num5);
        System.out.println(num6);
        System.out.println(num7);


    }
}
