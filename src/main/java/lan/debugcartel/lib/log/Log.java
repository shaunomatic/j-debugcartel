package lan.debugcartel.lib.log;

public final class Log {
    
    public static Log Create(String name) {
        return new Log(new ConsoleLog.Context(name));
    }

    private static final ConsoleLog CONSOLE_LOG = new ConsoleLog();

    private final ConsoleLog.Context _context;

    private Log(ConsoleLog.Context context) {
        _context = context;
    }

    public void info(String format, Object... args) {
        CONSOLE_LOG.info(_context, format, args);
    }

    public void warning(String format, Object... args) {
        CONSOLE_LOG.warning(_context, format, args);
    }

    public void failure(String format, Object... args) {
        CONSOLE_LOG.failure(_context, format, args);
    }

    public void failure(Throwable t, String format, Object... args) {
        CONSOLE_LOG.failure(_context, t, format, args);
    }
}
