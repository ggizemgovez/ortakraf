package tr.ortakraf;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * OrtakRaf REST API.
 *
 * <p>Sprint 1 scope: registration and login for members and employees (US-08, US-09, US-10)
 * and the item catalogue with category filter, search and item details (US-01 – US-04).
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class OrtakrafApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(OrtakrafApiApplication.class, args);
	}
}
