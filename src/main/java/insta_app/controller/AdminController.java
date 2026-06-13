package insta_app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import insta_app.requestdto.AdminReq;
import insta_app.responsedto.AdminRes;
import insta_app.service.AdminService;
import insta_app.utility.ResponseStructure;

@RestController
public class AdminController {


	private AdminService service;

	public AdminController(AdminService service) {
		this.service = service;
	}
	
	@PostMapping("/addvideo")
	public ResponseEntity<ResponseStructure<AdminRes>> addVideo(@RequestBody AdminReq adminReq)
	{
		return service.addVideo(adminReq);
	}
	
	
	
}
