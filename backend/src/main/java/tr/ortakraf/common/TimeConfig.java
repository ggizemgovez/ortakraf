package tr.ortakraf.common;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** "Today" is the date in Türkiye, wherever the server runs. Tests replace the clock with a fixed one. */
@Configuration
public class TimeConfig {

	@Bean
	Clock clock() {
		return Clock.system(ZoneId.of("Europe/Istanbul"));
	}
}
