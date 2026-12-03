package lan.debugcartel.lib.http;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class HttpClientCreatorTest {

    private HttpClient httpClient;

    @Before
    public void setUp() throws Exception {
      	httpClient = HttpClientCreator.getHttpClient();
    }

	@Test
	public void testConnection() throws Exception {
        // Create an HttpRequest
        HttpRequest request = HttpRequest.newBuilder()
                 .uri(URI.create("https://github.com"))
                 .GET()
                 .build();

         // Send the request and handle the response
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        System.out.println("Response status code: " + response.statusCode());
        System.out.println("Response body: " + response.body());

        assertEquals("Response succeeded", response.statusCode(), 200);
        
    }
}


