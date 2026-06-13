package insta_app.exception;

@SuppressWarnings("serial")
public class InvalidUserIdException extends RuntimeException {

	private String message;

	public String getMessage() {
		return message;
	}

	public InvalidUserIdException(String message) {
		this.message = message;
	}


}
