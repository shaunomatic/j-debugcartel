package lan.debugcartel.lib.http;

import java.net.http.HttpClient;
import java.time.Duration;

public class HttpClientCreator {
   // https://docs.oracle.com/en/java/javase/25/docs/api/java.net.http/java/net/http/HttpClient.Builder.html
   // Create a static, reusable instance of HttpClient
   private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
           .version(HttpClient.Version.HTTP_1_1) // Use HTTP/2 or HTTP/1.1
           .connectTimeout(Duration.ofSeconds(10)) // Set connection timeout
           .build();

   // Method to access the reusable HttpClient instance
   public static HttpClient getHttpClient() {
      return HTTP_CLIENT;
   }
}

