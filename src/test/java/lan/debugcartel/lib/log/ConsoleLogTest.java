package lan.debugcartel.lib.log;

import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Locale;

import org.junit.Before;
import org.junit.Test;


public class ConsoleLogTest {
    private Log log;
    private ConsoleLog testLogger;
    private ConsoleLog.Context loggerCtx;
    private ByteArrayOutputStream outStream = new ByteArrayOutputStream();
    private ByteArrayOutputStream errStream = new ByteArrayOutputStream();

    @Before
    public void setUp() throws Exception {
        testLogger = new ConsoleLog(Locale.ENGLISH, new PrintStream(outStream), new PrintStream(errStream));
        log = Log.Create("ConsoleLogTest");
        loggerCtx = new  ConsoleLog.Context("ConsoleLoggerTest");
    }

	@Test
	public void testConnection() throws Exception {
        var name = "Bob";
        log.info(" !!! Expected exceptions for testing are coming ... !!!");
        log.failure("%s, this is an error", name);
        log.failure(new Throwable(), "%s, this is an error with exception", name);
        log.info(" !!! Expected exceptions for testing are done !!!");
        testLogger.failure(loggerCtx, "This is an error");
        log.warning("%s, this is a warning", name);
        testLogger.warning(loggerCtx, "This is a warning");
        log.info("%s, this is info", name);
        testLogger.info(loggerCtx, "This is info");

        assertTrue("out stream", outStream.size() > 0);
        assertTrue("err stream", errStream.size() > 0);
    }    
}
