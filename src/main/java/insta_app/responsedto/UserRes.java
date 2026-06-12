package insta_app.responsedto;

import org.springframework.stereotype.Component;

import insta_app.enums.Role;

@Component
public class UserRes {


	private int id;

	private Role role;

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}



}
