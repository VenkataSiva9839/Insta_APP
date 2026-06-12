package insta_app.exception;


@SuppressWarnings("serial")
public class UserAlreadyLoginException extends RuntimeException {

	private String message;

	public UserAlreadyLoginException(String message) {
		this.message = message;
	}

	public String getMessage() {
		return message;
	}
	
	
}
