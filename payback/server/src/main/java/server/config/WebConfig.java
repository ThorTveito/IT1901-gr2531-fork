
 /**
  * Spring configuration class for web-related settings.
  * 
  * <p>Configures global CORS (Cross-Origin Resource Sharing) settings for the application.
  */

 package server.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


/**
 * Web configuration for the Payback REST server.
 * 
 * <p>Enables CORS for all endpoints and common HTTP methods.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * Configures CORS mappings to allow all origins and common HTTP methods for all endpoints.
     *
     * @param registry the CorsRegistry to configure
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE");
    }
}