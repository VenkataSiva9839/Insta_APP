package insta_app.service;

import org.springframework.http.ResponseEntity;

import insta_app.requestdto.OtpRequest;
import insta_app.requestdto.UseReq;
import insta_app.requestdto.UserRequest;
import insta_app.responsedto.AuthResponse;
import insta_app.responsedto.UserRes;
import insta_app.utility.ResponseStructure;

public interface AuthService {

	ResponseEntity<ResponseStructure<UserRes>> save(UserRequest user);

	ResponseEntity<ResponseStructure<UserRes>> verify_otp(OtpRequest otpReq);

	ResponseEntity<ResponseStructure<AuthResponse>> login(String at, String rt, UseReq user);


}
