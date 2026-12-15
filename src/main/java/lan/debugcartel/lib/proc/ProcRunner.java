package lan.debugcartel.lib.proc;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.ProcessBuilder.Redirect;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import lan.debugcartel.lib.log.Log;


public class ProcRunner {
    
    private final static Log LOG = Log.Create(ProcRunner.class.getName());

    private final static String DATE_TIME_PATTERN = "yyyyMMdd-HH:mm:ss.SSS";

    private final File _logDir;
    private final DateTimeFormatter _dtFormatter = DateTimeFormatter.ofPattern(DATE_TIME_PATTERN, Locale.getDefault());

    public ProcRunner(File logDir) {
        _logDir = logDir;
    }

    String createDateTimeString() {
        return LocalDateTime.now(ZoneOffset.UTC).format(_dtFormatter);
    }

    public static boolean validateDirExists(final File dirPath) {
        if (!dirPath.exists()) {
            LOG.warning("No dir path found for: " + dirPath);
            return false;
        }
        if (!dirPath.isDirectory()) {
            LOG.warning("Not a directory path: " + dirPath);
            return false;
        }
        return true;
    }

    public static boolean validateDirCanWrite(final File dirPath) {
        if (!validateDirExists(dirPath)) {
            return false;
        }
        if (!dirPath.canWrite()) {
            LOG.warning("Not writeable directory path: " + dirPath);
            return false;
        }
        return true;
    }

    public static void writeOutput(final File outFile, List<String> lines) throws IOException {
        try (var fileWriter = new PrintWriter(new FileWriter(outFile, true))) {
            for (var line : lines) fileWriter.println(line);
        }
    }

    public static String getPathProviderDetails(final File file) {
        // There is no remote flag on the filesystem provider attributes. 
        // The provider scheme and/or name may provide a clue.
        var path = file.toPath();
        var fsProvider = path.getFileSystem().provider();
        return "File path: " + file + " provider scheme: " + fsProvider.getScheme() + 
                    " provider classname: " + fsProvider.getClass().getName();
    }

    static ProcessBuilder createBuilder(final ProcDefinition procDefinition, final File logFile) {
        ProcessBuilder pb = new ProcessBuilder(procDefinition.command());
        Map<String, String> env = pb.environment();
        if (procDefinition.isCleanEnv()) {
            // Start with a clean env. Everything explicit.
            env.clear();
        }
        env.putAll(procDefinition.env());
        pb.directory(procDefinition.workingDir());
        pb.redirectErrorStream(true);
        pb.redirectOutput(Redirect.appendTo(logFile));
        return pb;
    }

    public ProcResult run(final ProcDefinition procDefinition) throws IOException {
        if (!validateDirCanWrite(_logDir)) {
            throw new IOException("No writeable directory found for path: " + _logDir);
        }
        var uuid = UUID.randomUUID();
        int exitCode = -1;
        var description = "";
        var logFilename = uuid.toString() + ".log";
        var logPath = _logDir.toPath().resolve(logFilename).toFile();
        var logEntries = new ArrayList<String>();
        // Add some prefix details to the log which tests log file update before the external process uses it.
        logEntries.add("--- Pre process execution details start ---");
        logEntries.add("EXECUTION ID: " + uuid);
        logEntries.add("EXECUTION COMMAND: " + procDefinition.command());
        logEntries.add("LOG DIRECTORY: " + getPathProviderDetails(_logDir));
        logEntries.add("WORKING DIRECTORY: " + getPathProviderDetails(procDefinition.workingDir()));
        var startTime = createDateTimeString();
        logEntries.add("UTC START TIME: " + startTime);
        logEntries.add("--- Pre process execution details end ---");
        writeOutput(logPath, logEntries);
        logEntries.clear();
        logEntries.add("--- Post process execution details start ---");

        // ProcessBuilder builder = new ProcessBuilder("ping", "-c", "3", "github.com");
        var builder = createBuilder(procDefinition, _logDir);
        var process = builder.start();
        // Not providing any stdin, so close the stream.
        process.getOutputStream().close();
        var pid = process.pid();
        LOG.info("Starting process pid: " + pid);

        try {
            if (process.waitFor(procDefinition.timeoutSeconds(), TimeUnit.SECONDS)) {
                exitCode = process.exitValue();
                description = "Execution: " + uuid + " pid: " + pid + " ran to completion exitCode: " + exitCode;
                LOG.info(description);
                logEntries.add(description);
            } else {
                description = "Timeout of execution: " + uuid + " pid: " + pid;
                LOG.failure(description);
                logEntries.add(description);
                try {
                    process.destroyForcibly().waitFor();
                } catch (InterruptedException e1) {
                    // Tried our best to terminate.
                }
            }
        } catch (InterruptedException e) {
            // The monitoring thread is interrupted, do best-effort terminate of the external process.
            description = "The monitor thread is interrupted, terminating process pid: " + pid + " for execution: " + uuid;
            LOG.failure(description);
            logEntries.add(description);
            if (process.isAlive()) {
                try {
                    process.destroyForcibly().waitFor();
                } catch (InterruptedException e2) {
                    // Tried our best to terminate.
                }
            }
        }

        var endTime = createDateTimeString();
        logEntries.add("UTC END TIME: " + endTime);
        logEntries.add("--- Post process execution details end ---");
        writeOutput(logPath, logEntries);
        logEntries.clear();

        return new ProcResult(uuid, exitCode, description, startTime, endTime, logPath );
    }
}
