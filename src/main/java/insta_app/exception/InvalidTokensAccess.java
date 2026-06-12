package insta_app.exception;

@SuppressWarnings("serial")
public class InvalidTokensAccess extends RuntimeException {

	private String message;

	public String getMessage() {
		return message;
	}

	public InvalidTokensAccess(String message) {
		this.message = message;
	}
	
	
}
