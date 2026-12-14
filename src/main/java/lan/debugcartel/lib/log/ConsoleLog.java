package lan.debugcartel.lib.log;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Locale;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public final class ConsoleLog {

    record Context(String name) {}

    private final static char SEPARATOR_CHAR = '|';
    private final static String INFO_PREFIX = "INFO" + SEPARATOR_CHAR;
    private final static String WARN_PREFIX = "WARN" + SEPARATOR_CHAR;
    private final static String FAIL_PREFIX = "FAIL" + SEPARATOR_CHAR;
    private final static String DATE_TIME_PATTERN = "yyyyMMdd" + SEPARATOR_CHAR + "HH:mm:ss.SSS";

    private final PrintStream _outStream;
    private final PrintStream _errStream;
    private final Locale _locale;
    private final DateTimeFormatter _dtFormatter;

    public ConsoleLog(Locale locale, PrintStream outStream, PrintStream errStream) {
        if (outStream == null) {
            _outStream = new PrintStream(OutputStream.nullOutputStream());
        } else {
            _outStream = outStream;
        }
        if (errStream == null) {
            _errStream = new PrintStream(OutputStream.nullOutputStream());
        } else {
            _errStream = errStream;
        }
        if (locale == null) {
            _locale = Locale.getDefault();
        } else {
            _locale = locale;
        }
        _dtFormatter = DateTimeFormatter.ofPattern(DATE_TIME_PATTERN, _locale);
    }

    public ConsoleLog(PrintStream outStream, PrintStream errStream) {
        this(Locale.getDefault(), outStream, errStream);
    }

    public ConsoleLog() {
        this(Locale.getDefault(), System.out, System.err);
    }

    public void info(Context context, String text) {
        log(_outStream, INFO_PREFIX, createDateTimeString(), context, text);
    }

    public void warning(Context context, String text) {
        log(_outStream, WARN_PREFIX, createDateTimeString(), context, text);
    }

    public void failure(Context context, String text) {
        log(_errStream, FAIL_PREFIX, createDateTimeString(), context, text);
    }

    public void failure(Throwable t, Context context, String text) {
        log(_errStream, FAIL_PREFIX, createDateTimeString(), context, text);
        if (t != null) {
            t.printStackTrace(_errStream);
            _errStream.flush();
            final var tCause = t.getCause();
            if (tCause != null) {
                _errStream.println("EXCEPTION CAUSE");
                tCause.printStackTrace(_errStream);
                _errStream.flush();
            }
        }
    }

    void log(PrintStream pStream, String level, String dateTime, Context context, String text) {
        final var f = level + dateTime + SEPARATOR_CHAR +  Thread.currentThread().getName() + 
                    SEPARATOR_CHAR + context.name + SEPARATOR_CHAR + text;
        pStream.println(f);
        pStream.flush();
    }

    String createDateTimeString() {
        return LocalDateTime.now(ZoneOffset.UTC).format(_dtFormatter);
    }
}
