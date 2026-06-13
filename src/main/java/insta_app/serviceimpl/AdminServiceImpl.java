package insta_app.serviceimpl;

import java.util.Arrays;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import insta_app.entity.Course;
import insta_app.entity.User;
import insta_app.entity.Video;
import insta_app.exception.InvalidUserIdException;
import insta_app.repo.CourseRepo;
import insta_app.repo.UserRepo;
import insta_app.repo.VideoRepo;
import insta_app.requestdto.AdminReq;
import insta_app.responsedto.AdminRes;
import insta_app.service.AdminService;
import insta_app.utility.ResponseStructure;

@Service
public class AdminServiceImpl implements AdminService{

	private CourseRepo courseRepo;

	private VideoRepo videoRepo;

	private UserRepo userRepo;
	
	private ResponseStructure<AdminRes> responseStructure;



	public AdminServiceImpl(CourseRepo courseRepo, VideoRepo videoRepo, UserRepo userRepo,
			ResponseStructure<AdminRes> responseStructure) {
		this.courseRepo = courseRepo;
		this.videoRepo = videoRepo;
		this.userRepo = userRepo;
		this.responseStructure = responseStructure;
	}


	@Override
	public ResponseEntity<ResponseStructure<AdminRes>> addVideo(AdminReq adminReq) {

		Optional<User> opt = userRepo.findById(adminReq.getUserId());
		User user = opt.get();
		
		
		if(opt.isEmpty() && !user.getRole().equals(adminReq.getRole()))
			throw new InvalidUserIdException("Invalid User Id or Role selected");


		Optional<Course> course1= courseRepo.findByCourseName(adminReq.getCourseName());

		if(course1.isPresent())
		{

			Video video= mapAdminReqToVideo(adminReq, new Video());

			video.setCourse(Arrays.asList(course1.get()));
			videoRepo.save(video);
		}

		else {

			Course course = mapAdminReqToCourse(adminReq, new Course());

			course.setUser(user);

			Course save = courseRepo.save(course);

			Video video= mapAdminReqToVideo(adminReq, new Video());

			video.setCourse(Arrays.asList(save));
			videoRepo.save(video);
		}

		return ResponseEntity.ok(responseStructure.setStatuscode(HttpStatus.CREATED.value())
				.setMessage("Course and Video saved successfully").
				setBody(mapToAdminRes(new AdminRes(),user,adminReq)));

	}


	private AdminRes mapToAdminRes(AdminRes adminRes, User user, AdminReq adminReq) {

		adminRes.setUserId(user.getId());
		adminRes.setConceptName(adminReq.getVideoName());
		adminRes.setCourseName(adminReq.getCourseName());
		
		return adminRes;
	}


	private Video mapAdminReqToVideo(AdminReq adminReq, Video video) {

		video.setConcept(adminReq.getVideoName());
		video.setLink(adminReq.getVideoLink());

		return video;
	}


	private Course mapAdminReqToCourse(AdminReq adminReq, Course course) {

		course.setCourseName(adminReq.getCourseName());

		return course;
	}





}
