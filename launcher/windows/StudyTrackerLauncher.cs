using System;
using System.Diagnostics;
using System.IO;
using System.Reflection;
using System.Text;
using System.Windows.Forms;

[assembly: AssemblyTitle("拾光 StudyTracker")]
[assembly: AssemblyProduct("拾光 StudyTracker")]

internal static class StudyTrackerLauncher
{
    [STAThread]
    private static int Main()
    {
        string folder = AppDomain.CurrentDomain.BaseDirectory;
        string logPath = Path.Combine(folder, "logs", "StudyTracker.log");

        try
        {
            Directory.CreateDirectory(Path.GetDirectoryName(logPath));
            using (var file = new StreamWriter(new FileStream(logPath, FileMode.Append,
                FileAccess.Write, FileShare.ReadWrite), new UTF8Encoding(false)))
            {
                file.AutoFlush = true;
                TextWriter log = TextWriter.Synchronized(file);
                log.WriteLine("\n[" + DateTimeOffset.Now.ToString("yyyy-MM-dd HH:mm:ss zzz") + "] 拾光启动");
                try
                {
                    return Launch(folder, log, logPath);
                }
                catch (Exception error)
                {
                    log.WriteLine(error);
                    throw;
                }
            }
        }
        catch (Exception error)
        {
            ShowError("无法启动拾光。\n" + error.Message, logPath);
            return 1;
        }
    }

    private static int Launch(string folder, TextWriter log, string logPath)
    {
        string java = Path.Combine(folder, "jre", "bin", "javaw.exe");
        if (!File.Exists(java))
            throw new FileNotFoundException("缺少 jre\\bin\\javaw.exe，请完整解压便携包。");
        if (!File.Exists(Path.Combine(folder, "StudyTracker.jar")))
            throw new FileNotFoundException("缺少 StudyTracker.jar，请完整解压便携包。");

        var settings = new ProcessStartInfo
        {
            FileName = java,
            Arguments = "-Dfile.encoding=UTF-8 -jar \"StudyTracker.jar\"",
            // 从桌面快捷方式或其他目录启动时，依然使用应用目录里的存档。
            WorkingDirectory = folder,
            UseShellExecute = false,
            CreateNoWindow = true,
            RedirectStandardOutput = true,
            RedirectStandardError = true,
            StandardOutputEncoding = Encoding.UTF8,
            StandardErrorEncoding = Encoding.UTF8
        };

        using (var process = new Process { StartInfo = settings })
        {
            process.OutputDataReceived += (sender, line) => { if (line.Data != null) log.WriteLine(line.Data); };
            process.ErrorDataReceived += (sender, line) => { if (line.Data != null) log.WriteLine(line.Data); };
            process.Start();
            process.BeginOutputReadLine();
            process.BeginErrorReadLine();
            // 无超时的等待同时确保异步输出已经写入日志。
            process.WaitForExit();
            int code = process.ExitCode;
            log.WriteLine("应用退出代码 " + code);
            if (code != 0)
                ShowError("拾光异常退出，退出代码为 " + code + "。", logPath);
            return code;
        }
    }

    private static void ShowError(string message, string logPath)
    {
        MessageBox.Show(message + "\n\n日志位置：\n" + logPath,
            "拾光 StudyTracker 启动提示", MessageBoxButtons.OK, MessageBoxIcon.Error);
    }
}
