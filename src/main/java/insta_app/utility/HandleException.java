package insta_app.utility;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import insta_app.exception.InvalidEmailSpefied;
import insta_app.exception.InvalidTokensAccess;
import insta_app.exception.InvalidUserIdException;
import insta_app.exception.InvalidUserRoleException;
import insta_app.exception.OtpExpiredException;
import insta_app.exception.RegistrationSessionExpired;
import insta_app.exception.TokenExpiredException;
import insta_app.exception.UserAlreadyExistByEmail;
import insta_app.exception.UserAlreadyLogin;
import insta_app.exception.UserAlreadyLoginException;
import insta_app.exception.UserNotExistByEmail;
import insta_app.exception.UserPasswordNotExist;
import insta_app.exception.UserRoleNotValid;

@RestControllerAdvice
public class HandleException {

	private ErrorStructure errorStructure;

	public HandleException(ErrorStructure errorStructure) {
		this.errorStructure = errorStructure;
	}

	@ExceptionHandler
	public ResponseEntity<ErrorStructure> handleUserAlreadyExistByEmail(UserAlreadyExistByEmail ex)
	{

		return ResponseEntity.badRequest().body(errorStructure.setMessage(ex.getMessage()).setStatuscode(HttpStatus.BAD_REQUEST.value()));
	}
	
	
	@ExceptionHandler
	public ResponseEntity<ErrorStructure> handleUserNotExistByEmail(UserNotExistByEmail ex)
	{

		return ResponseEntity.badRequest().body(errorStructure.setMessage(ex.getMessage()).setStatuscode(HttpStatus.BAD_REQUEST.value()));
	}

	@ExceptionHandler
	public ResponseEntity<ErrorStructure> handleUserPasswordNotExist(UserPasswordNotExist ex)
	{

		return ResponseEntity.badRequest().body(errorStructure.setMessage(ex.getMessage()).setStatuscode(HttpStatus.BAD_REQUEST.value()));
	}
	
	@ExceptionHandler
	public ResponseEntity<ErrorStructure> handleUserRoleNotValid(UserRoleNotValid ex)
	{

		return ResponseEntity.badRequest().body(errorStructure.setMessage(ex.getMessage()).setStatuscode(HttpStatus.BAD_REQUEST.value()));
	}

	@ExceptionHandler
	public ResponseEntity<ErrorStructure> handleUserAlreadyLogin(UserAlreadyLogin ex)
	{

		return ResponseEntity.badRequest().body(errorStructure.setMessage(ex.getMessage()).setStatuscode(HttpStatus.BAD_REQUEST.value()));
	}
	
	@ExceptionHandler
	public ResponseEntity<ErrorStructure> handleInvalidEmailSpecified(InvalidEmailSpefied ex)
	{

		return ResponseEntity.badRequest().body(errorStructure.setMessage(ex.getMessage()).setStatuscode(HttpStatus.BAD_REQUEST.value()));
	}

	@ExceptionHandler
	public ResponseEntity<ErrorStructure> handleOtpExpiredException(OtpExpiredException ex)
	{

		return ResponseEntity.badRequest().body(errorStructure.setMessage(ex.getMessage()).setStatuscode(HttpStatus.BAD_REQUEST.value()));
	}
	

	@ExceptionHandler
	public ResponseEntity<ErrorStructure> handleRegistrationExpiredException (RegistrationSessionExpired ex)
	{

		return ResponseEntity.badRequest().body(errorStructure.setMessage(ex.getMessage()).setStatuscode(HttpStatus.BAD_REQUEST.value()));
	}
	
	@ExceptionHandler
	public ResponseEntity<ErrorStructure> handleTokenExpiredException (TokenExpiredException ex)
	{

		return ResponseEntity.badRequest().body(errorStructure.setMessage(ex.getMessage()).setStatuscode(HttpStatus.BAD_REQUEST.value()));
	}
	
	@ExceptionHandler
	public ResponseEntity<ErrorStructure> handleUserAlreadyLoginException (UserAlreadyLoginException ex)
	{

		return ResponseEntity.badRequest().body(errorStructure.setMessage(ex.getMessage()).setStatuscode(HttpStatus.BAD_REQUEST.value()));
	}
	
	@ExceptionHandler
	public ResponseEntity<ErrorStructure> handleInvalidTokensAccess (InvalidTokensAccess ex)
	{

		return ResponseEntity.badRequest().body(errorStructure.setMessage(ex.getMessage()).setStatuscode(HttpStatus.BAD_REQUEST.value()));
	}
	
	@ExceptionHandler
	public ResponseEntity<ErrorStructure> handleInvalidUserIdException (InvalidUserIdException ex)
	{

		return ResponseEntity.badRequest().body(errorStructure.setMessage(ex.getMessage()).setStatuscode(HttpStatus.BAD_REQUEST.value()));
	}
	
	@ExceptionHandler
	public ResponseEntity<ErrorStructure> handleInvalidUserRoleException (InvalidUserRoleException ex)
	{

		return ResponseEntity.badRequest().body(errorStructure.setMessage(ex.getMessage()).setStatuscode(HttpStatus.BAD_REQUEST.value()));
	}
}

