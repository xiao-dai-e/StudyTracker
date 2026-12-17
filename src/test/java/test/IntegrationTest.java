package test;

import model.AppData;
import model.StudyTask;
import service.TaskService;
import storage.DataManager;

import java.io.IOException;
import java.io.NotSerializableException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class IntegrationTest {
    public static void main(String[] args) throws IOException, ClassNotFoundException {
        // 每次运行都创建独立的临时目录，不读取或写入应用的正式数据。
        Path testDirectory = Files.createTempDirectory("studytracker-test-");
        Path testFile = testDirectory.resolve("study_data.dat");
        try {
            DataManager dataManager = new DataManager(testDirectory);
            AppData appData = dataManager.load();
            TaskService taskService = new TaskService(appData.getTasks());
            StudyTask added = taskService.addTask(new StudyTask("java项目", "java", java.time.LocalDate.now(), null));

            dataManager.save(appData);
            AppData reloaded = dataManager.load();
            if (reloaded.getTasks().size() != 1) {
                throw new AssertionError("Expected exactly one saved task");
            }
            StudyTask saved = reloaded.getTasks().get(0);
            if (saved.getId() != added.getId() || !added.getTitle().equals(saved.getTitle())) {
                throw new AssertionError("Saved task differs from the test input");
            }
            verifyFailedSaveKeepsOldFile(dataManager, testFile);
            verifyCorruptFileRemainsUntouched(dataManager, testFile);
            System.out.println("Isolated integration check passed.");
        } finally {
            Files.deleteIfExists(testFile);
            Files.delete(testDirectory);
        }
    }

    private static void verifyFailedSaveKeepsOldFile(DataManager dataManager, Path file) throws IOException {
        byte[] valid = Files.readAllBytes(file);
        AppData failingData = new AppData();
        failingData.getTasks().add(new UnwritableTask());
        try {
            dataManager.save(failingData);
            throw new AssertionError("Expected a serialization failure");
        } catch (NotSerializableException expected) {
            if (!Arrays.equals(valid, Files.readAllBytes(file))) {
                throw new AssertionError("The previous save changed after a failed write");
            }
        }
    }

    private static void verifyCorruptFileRemainsUntouched(DataManager dataManager, Path file)
            throws IOException, ClassNotFoundException {
        byte[] damaged = {1, 2, 3, 4};
        Files.write(file, damaged);
        try {
            dataManager.load();
            throw new AssertionError("Expected a corrupted file to be rejected");
        } catch (IOException expected) {
            if (!Arrays.equals(damaged, Files.readAllBytes(file))) {
                throw new AssertionError("The corrupted file changed during loading");
            }
        }
    }

    private static class UnwritableTask extends StudyTask {
        private static final long serialVersionUID = 1L;

        UnwritableTask() {
            super("测试写入失败", "测试", null, null);
        }

        // 模拟序列化途中发生异常，验证已经存在的存档仍可保留。
        private void writeObject(ObjectOutputStream output) throws IOException {
            throw new NotSerializableException("Intentional failure for integration check");
        }
    }
}
