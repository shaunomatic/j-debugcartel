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

    public void info(String text) {
        CONSOLE_LOG.info(_context, text);
    }

    public void warning(String text) {
        CONSOLE_LOG.warning(_context, text);
    }

    public void failure(String text) {
        CONSOLE_LOG.failure(_context, text);
    }

    public void failure(Throwable t, String text) {
        CONSOLE_LOG.failure(t, _context, text);
    }
}
