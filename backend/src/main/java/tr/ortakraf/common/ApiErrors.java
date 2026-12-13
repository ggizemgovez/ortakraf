package tr.ortakraf.common;

/** Exceptions that the API turns into HTTP error answers (see {@link ApiExceptionHandler}). */
public final class ApiErrors {

	private ApiErrors() {
	}

	/** 404 – the requested resource does not exist. */
	public static class NotFound extends RuntimeException {
		public NotFound(String message) {
			super(message);
		}
	}

	/** 409 – the request conflicts with existing data, for example an e-mail that is already used. */
	public static class Conflict extends RuntimeException {
		public Conflict(String message) {
			super(message);
		}
	}

	/** 400 – the request refers to data that does not exist, for example an unknown home branch. */
	public static class BadRequest extends RuntimeException {
		public BadRequest(String message) {
			super(message);
		}
	}

	/** 401 – wrong e-mail or password. The message never says which of the two was wrong. */
	public static class InvalidCredentials extends RuntimeException {
		public InvalidCredentials() {
			super("Invalid e-mail or password");
		}
	}
}
