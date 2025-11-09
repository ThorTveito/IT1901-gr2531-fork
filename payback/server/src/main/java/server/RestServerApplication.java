
/**
 * Entry point for the Payback REST server application.
 *
 * <p>This class bootstraps the Spring Boot application,
 * enabling component scanning and auto-configuration.
 * The application will scan the {@code server} package and its subpackages for Spring components.
 */

package server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


/**
 * Main application class for the Payback REST server.
 */
@SpringBootApplication // scans server.** by default
public class RestServerApplication {

  /**
   * Starts the Spring Boot application.
   *
   * @param args command-line arguments passed to the application
   */
  public static void main(String[] args) {
    SpringApplication.run(RestServerApplication.class, args);
  }
}
