package tr.ortakraf.support;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/** A clock that tests can set to any day. */
@TestConfiguration
public class FixedClock {

	public static final LocalDate TODAY = LocalDate.of(2030, 3, 10);

	@Bean
	@Primary
	MutableClock testClock() {
		return new MutableClock();
	}

	public static class MutableClock extends Clock {
		private LocalDate today = TODAY;

		public void setToday(LocalDate day) {
			today = day;
		}

		@Override
		public ZoneId getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(ZoneId zone) {
			return this;
		}

		@Override
		public Instant instant() {
			return today.atTime(12, 0).toInstant(ZoneOffset.UTC);
		}
	}
}
