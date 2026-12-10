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
        log.info(" !!! Expected exceptions for testing are coming ... !!!");
        log.failure("This is an error ");
        log.failure(new Throwable(), "This is an error with exception");
        log.info(" !!! Expected exceptions for testing are done !!!");
        testLogger.failure(loggerCtx, "This is an error");
        log.warning("This is a warning");
        testLogger.warning(loggerCtx, "This is a warning");
        log.info("This is info");
        testLogger.info(loggerCtx, "This is info");

        assertTrue("out stream", outStream.size() > 0);
        assertTrue("err stream", errStream.size() > 0);
    }    
}
