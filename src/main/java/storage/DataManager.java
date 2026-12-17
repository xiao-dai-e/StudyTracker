package storage;

import model.AppData;
import model.CountdownItem;
import model.StudyRecord;
import model.StudyTask;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

// 序列化和反序列化负责在 AppData 对象与文件中的字节之间转换。
public class DataManager {
    private final Path dataDirectory;
    private final Path dataFile;

    public DataManager() {
        this(Paths.get("data"));
    }

    // 测试传入独立目录，与应用默认使用的 data 目录隔离。
    public DataManager(Path dataDirectory) {
        this.dataDirectory = dataDirectory;
        this.dataFile = dataDirectory.resolve("study_data.dat");
    }

    public AppData load() throws IOException, ClassNotFoundException {
        // 只有确认文件不存在时才创建空数据。无法读取的存档会向调用者报告错误。
        if (Files.notExists(dataFile, LinkOption.NOFOLLOW_LINKS)) {
            return new AppData();
        }

        // try-with-resources 在正常返回或发生异常时都会关闭输入流。
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(dataFile))) {
            Object stored = input.readObject();
            if (!(stored instanceof AppData)) {
                throw new IOException("存档内容不是 AppData");
            }
            AppData data = (AppData) stored;
            if (!containsOnly(data.getTasks(), StudyTask.class)
                    || !containsOnly(data.getCountdowns(), CountdownItem.class)
                    || !containsOnly(data.getStudyRecords(), StudyRecord.class)) {
                throw new IOException("存档中的任务、倒计时或学习记录集合无效");
            }
            return data;
        }
    }

    // 反序列化后仍需检查元素类型，泛型不会在读取 List 时逐个校验。
    private boolean containsOnly(List<?> entries, Class<?> type) {
        if (entries == null) {
            return false;
        }
        for (Object entry : entries) {
            if (!type.isInstance(entry)) {
                return false;
            }
        }
        return true;
    }

    public void save(AppData appData) throws IOException {
        if (appData == null) {
            throw new IllegalArgumentException("appData cannot be null");
        }
        Files.createDirectories(dataDirectory);

        // 先在同一目录写完临时文件，再原子替换正式文件，避免写到一半破坏旧存档。
        Path pendingFile = Files.createTempFile(dataDirectory, "study_data-", ".tmp");
        try {
            try (FileOutputStream file = new FileOutputStream(pendingFile.toFile());
                 ObjectOutputStream output = new ObjectOutputStream(file)) {
                output.writeObject(appData);
                output.flush();
                file.getFD().sync();
            }
            Files.move(pendingFile, dataFile,
                    StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(pendingFile);
        }
    }
}
