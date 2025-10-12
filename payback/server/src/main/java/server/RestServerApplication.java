package server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication // scans server.** by default
public class RestServerApplication {
  public static void main(String[] args) {
    SpringApplication.run(RestServerApplication.class, args);
  }
}
