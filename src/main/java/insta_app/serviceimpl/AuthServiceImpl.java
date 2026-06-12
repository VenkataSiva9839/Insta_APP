package insta_app.serviceimpl;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import insta_app.cache.CacheStore;
import insta_app.entity.AccessToken;
import insta_app.entity.RefreshToken;
import insta_app.entity.User;
import insta_app.exception.InvalidCredentialsException;
import insta_app.exception.InvalidEmailSpefied;
import insta_app.exception.InvalidTokensAccess;
import insta_app.exception.OtpExpiredException;
import insta_app.exception.RegistrationSessionExpired;
import insta_app.exception.UserAlreadyExistByEmail;
import insta_app.exception.UserAlreadyLoginException;
import insta_app.jwt.JwtService;
import insta_app.mail.MailService;
import insta_app.repo.AccessTokenRepo;
import insta_app.repo.AuthRepo;
import insta_app.repo.RefreshTokenRepo;
import insta_app.requestdto.OtpRequest;
import insta_app.requestdto.UseReq;
import insta_app.requestdto.UserRequest;
import insta_app.responsedto.AuthResponse;
import insta_app.responsedto.UseRes;
import insta_app.responsedto.UserRes;
import insta_app.service.AuthService;
import insta_app.utility.MessageModel;
import insta_app.utility.ResponseStructure;
import jakarta.mail.MessagingException;


@Service
public class AuthServiceImpl implements AuthService{

	@Value("${myapp.jwt.access.expiration}")
	private long accessExpiration;
	@Value("${myapp.jwt.refresh.expiration}")
	private long refreshExpiration;

	
	private AuthRepo authrepo;
	private ResponseStructure<UserRes> structure;
	private CacheStore<String> otpCache;

	private CacheStore<User> userCache;

	private MailService mailService;

	private AccessTokenRepo accessRepo;

	private RefreshTokenRepo refreshRepo;

	private JwtService jwtService;

	private PasswordEncoder passwordEncoder;

	private ResponseStructure<AuthResponse> authStructure;

	private AuthenticationManager authenticationManager;



	public AuthServiceImpl( AuthRepo authrepo,
			ResponseStructure<UserRes> structure, ResponseStructure<UseRes> structureRes, CacheStore<String> otpCache,
			CacheStore<User> userCache, MailService mailService, AccessTokenRepo accessRepo,
			RefreshTokenRepo refreshRepo, JwtService jwtService, PasswordEncoder passwordEncoder,
			ResponseStructure<AuthResponse> authStructure, AuthenticationManager authenticationManager) {

		this.authrepo = authrepo;
		this.structure = structure;
		this.otpCache = otpCache;
		this.userCache = userCache;
		this.mailService = mailService;
		this.accessRepo = accessRepo;
		this.refreshRepo = refreshRepo;
		this.jwtService = jwtService;
		this.passwordEncoder = passwordEncoder;
		this.authStructure = authStructure;
		this.authenticationManager = authenticationManager;
	}


	@Override
	public ResponseEntity<ResponseStructure<UserRes>> save(UserRequest user)  {

		//		Optional<User> check=authrepo.findByEmail(user.getEmail());
		//
		//		if(check.isEmpty())
		//		{
		//			User save = authrepo.save(changeUserRequesttoUser(user, new User()));
		//
		//			return ResponseEntity.ok(structure.setMessage("Data Saved Successfully").setStatuscode(HttpStatus.OK.value()).setBody(changeUsertoUserReq(save, new UserRes())));
		//		}
		//
		//		throw new UserAlreadyExistByEmail("Email Already Exist");

		System.out.println(user.getName());

		if(authrepo.existsByEmail(user.getEmail()))
			throw new  UserAlreadyExistByEmail("Email Already Exist");

		User user2 = changeUserRequesttoUser(user, new User());

		String otp=generateOtp();

		otpCache.add(user.getEmail(), otp);
		userCache.add(user.getEmail(), user2);

		System.out.println(otp);

		try {
			sendOtp(user2, otp);
		} catch (MessagingException e) {

			throw new InvalidEmailSpefied("Invalid Email Specified");
		}

		return ResponseEntity.ok(structure.setMessage("Otp Send to email Please Enter").setStatuscode(HttpStatus.ACCEPTED.value()));

	}


	private void sendOtp(User user, String otp) throws MessagingException
	{
		MessageModel message=new MessageModel(user.getEmail(), "Verify Your Otp",
				"<p> Hi, Thanks for your interest in Crack Coders ,Please Verify  your mail id using  the OTP given below </p> "
						+  "<h1>"+otp +"</h1>"+ "<br>"+"<p> please ignore if its not you  </P>"+"<br>"+"With best Regards"+"<h3> Crack Coders </h3>");

		mailService.sendMailMessage(message);
	}



	private String generateOtp() {

		SecureRandom rand=new SecureRandom();
		int otp=100000 + rand.nextInt(900000);

		return String.valueOf(otp);
	}

	private UserRes changeUsertoUserReq(User save, UserRes userRes) {

		userRes.setId(save.getId());
		userRes.setRole(save.getRole());

		return userRes;
	}

	private User changeUserRequesttoUser(UserRequest user, User use) {

		use.setEmail(user.getEmail());

		use.setName(user.getName());

		use.setPassword(user.getPassword());

		use.setRole(user.getRole());

		use.setLogin(false);

		return use;
	}





//	private UseRes changeTestToUseRes(User test, UseRes useRes) {
//
//		useRes.setId(test.getId());
//
//		return useRes;
//	}

	@Override
	public ResponseEntity<ResponseStructure<UserRes>> verify_otp(OtpRequest otpReq) {


		if(otpCache.get(otpReq.getEmail())==null)
			throw new OtpExpiredException("OtpExpired");
		if(!otpCache.get(otpReq.getEmail()).equals(otpReq.getOtp()))
			throw new UserAlreadyExistByEmail("Invalid Otp");

		User user = userCache.get(otpReq.getEmail());

		if(user==null)
			throw new RegistrationSessionExpired("Invalid OTP");

		user.setVerify(true);

		user.setPassword(passwordEncoder.encode(user.getPassword()));

		authrepo.save(user);



		return ResponseEntity.ok(structure.setMessage("Details Saved Successfullt").setStatuscode(HttpStatus.OK.value()).setBody(changeUsertoUserReq(user, new UserRes())));
	}

	private void generateRefreshToken(User user, HttpHeaders headers) {


		String token= jwtService.refreshToken(user.getEmail(), user.getRole().name());
		headers.add(HttpHeaders.SET_COOKIE, configureCookie("rt",token,refreshExpiration));

		headers.add(HttpHeaders.SET_COOKIE, configureCookie("rt",token,refreshExpiration));

		RefreshToken rf =new RefreshToken();
		rf.setBlocked(false);
		rf.setExpiration(refreshExpiration);
		rf.setToken(token);
		rf.setUser(user);
		rf.setIssued(LocalDate.now());
		refreshRepo.save(rf);
		user.getRlist().add(rf);
		authrepo.save(user);


	}

	private String configureCookie(String name, String value, long maxAge) {


		return ResponseCookie.from(name,value)
				.domain("localhost")
				.path("/")
				.httpOnly(true)
				.secure(false)
				.maxAge(Duration.ofMillis(maxAge))
				.sameSite("Lax")
				.build().toString();
	}


	private void generateAccessToken(User user, HttpHeaders headers) {	
		//		System.out.println(user.getUsername());



		String token=jwtService.accessToken(user.getName(),user.getRole().name());
		headers.add(HttpHeaders.SET_COOKIE, configureCookie("at",token,accessExpiration));
		AccessToken ac=new AccessToken();
		ac.setBlocked(false);
		ac.setExpiration(accessExpiration);
		ac.setUser(user);
		ac.setToken(token);
		ac.setIssued(LocalDate.now());
		accessRepo.save(ac);
		user.getAlist().add(ac);
		authrepo.save(user);
	}


	@Override
	public ResponseEntity<ResponseStructure<AuthResponse>> login(String at, String rt, UseReq user) {

		if(at==null && rt!=null)
			throw new UserAlreadyLoginException("Please refresh the application");
		if(at!=null && rt!=null)
			return home(at, rt);

		Authentication authenticate = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));

		if(!authenticate.isAuthenticated())
			throw new InvalidCredentialsException("Invalid userName or Password");

		HttpHeaders headers=new HttpHeaders();
		AuthResponse ac=new AuthResponse();
		
		authrepo.findByEmail(user.getEmail()).ifPresent(use->{
			
			generateAccessToken(use, headers);
			generateRefreshToken(use, headers);
			
			ac.setAccessExpiration(new Date().getTime()+accessExpiration).
			setRefreshExpiration(new Date().getTime()+refreshExpiration)
			.setRole(use.getRole())
			.setUesrId(use.getId())
			.setUsername(use.getName());
			
		});
		
		return ResponseEntity.ok().headers(headers).body(authStructure.setMessage("Login Success").setStatuscode(HttpStatus.OK.value()).setBody(ac));
	}


	private ResponseEntity<ResponseStructure<AuthResponse>> home(String accessToken, String refreshToken) {
		if(accessToken==null && refreshToken==null)
			throw new InvalidTokensAccess("Tokens expired");

		HttpHeaders headers=new  HttpHeaders();
		AuthResponse res=new AuthResponse();
		res.setAccessExpiration(accessExpiration);
		res.setRefreshExpiration(refreshExpiration);



		accessRepo.findByToken(accessToken).ifPresent(access->{
			refreshRepo.findByToken(refreshToken).ifPresent(refresh->{

				if(!access.getIssued().isEqual(LocalDate.now()))
				{
					access.setBlocked(true);
					generateAccessToken(access.getUser(), headers);
					accessRepo.save(access); 
					res.setUesrId(access.getUser().getId());
					res.setUsername(access.getUser().getEmail());
					res.setRole(access.getUser().getRole());

				}
				else {
					res.setUesrId(access.getUser().getId());
					res.setUsername(access.getUser().getEmail());
					res.setRole(access.getUser().getRole());
					headers.add(HttpHeaders.SET_COOKIE, configureCookie("at", accessToken, accessExpiration));
				}
				if(!LocalDate.now().isBefore(refresh.getIssued().plusDays(16)))
				{

					if(access.getIssued().isEqual(LocalDate.now()))
					{

						refresh.setBlocked(true);
						generateRefreshToken(refresh.getUser(), headers);
						refreshRepo.save(refresh);
					}
					throw new InvalidTokensAccess("Tokens Expired");


				}
				else {

					headers.add(HttpHeaders.SET_COOKIE, configureCookie("rt", refreshToken, refreshExpiration));
				}		

			}
					);
		}
				);

		return ResponseEntity.ok().headers(headers).body(authStructure.setMessage("user Able to access").setStatuscode(HttpStatus.OK.value()).setBody(res));

	}


}

