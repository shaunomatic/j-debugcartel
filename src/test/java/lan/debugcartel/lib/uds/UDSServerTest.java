package lan.debugcartel.lib.uds;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.util.concurrent.Executors;

public class UDSServerTest {

    private UDSRequestHandler requestHandler;

    @Before
    public void setUp() throws Exception {
        requestHandler = new UDSRequestHandler() {
            @Override public void handle(BufferedReader in, BufferedWriter out) throws IOException {
                String request;
                while ((request = in.readLine()) != null) {
                    out.write("Received: " + request);
                    out.newLine();
                    out.flush();
                }
            }
        };
    }

	@Test
	public void testServer() throws Exception {

        var server = new UDSServer("test", requestHandler);
        var executorService = Executors.newSingleThreadExecutor();
        System.out.println("Starting server");
        var thread = Thread.ofPlatform()
            .daemon()
            .start(() ->  {
                try {
                    server.runServer(executorService);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
        
        System.out.println("Wait to start client");
        Thread.sleep(3000);
        System.out.println("Starting client ...");

        assertTrue("server is still alive", thread.isAlive());

        //assertEquals("Response succeeded", response.statusCode(), 200);
        
    }
}


