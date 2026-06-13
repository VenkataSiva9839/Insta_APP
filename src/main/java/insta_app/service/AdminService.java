package insta_app.service;

import org.springframework.http.ResponseEntity;

import insta_app.requestdto.AdminReq;
import insta_app.responsedto.AdminRes;
import insta_app.utility.ResponseStructure;

public interface AdminService {

	ResponseEntity<ResponseStructure<AdminRes>> addVideo(AdminReq adminReq);

}
