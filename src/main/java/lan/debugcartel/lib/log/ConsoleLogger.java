package lan.debugcartel.lib.log;

import java.io.Console;
import java.util.Locale;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class ConsoleLogger {

    private final static String INFO_PREFIX = "INFO:";
    private final static String DATE_TIME_PATTERN = "yyyyMMddhhmmss";

    private final Console _cons;
    private final Locale _locale;

    public ConsoleLogger(Console cons, Locale locale) {
        _cons = cons;
        _locale = locale;
    }

    public ConsoleLogger() {
        _cons = System.console();
        _locale = Locale.ENGLISH;
    }

    public void info(String format, Object... args) {
        _cons.format(_locale, format, args);
    }

    static String createDateTimeString(Locale locale) {
        return LocalDateTime.now(ZoneOffset.UTC).format(
            DateTimeFormatter.ofPattern(DATE_TIME_PATTERN, locale)
        );
    }
}
