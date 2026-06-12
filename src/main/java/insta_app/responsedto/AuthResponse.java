package insta_app.responsedto;

import insta_app.enums.Role;

public class AuthResponse {
	
private int uesrId;
	
	private String username;
	
	private Role role;
	
	private long accessExpiration;
	
	private long refreshExpiration;

	public int getUesrId() {
		return uesrId;
	}

	public AuthResponse setUesrId(int uesrId) {
		this.uesrId = uesrId;
		return this;
	}

	public String getUsername() {
		return username;
	}

	public AuthResponse setUsername(String username) {
		this.username = username;
		return this;
	}

	public Role getRole() {
		return role;
	}

	public AuthResponse setRole(Role role) {
		this.role = role;
		return this;
	}

	public long getAccessExpiration() {
		return accessExpiration;
	}

	public AuthResponse setAccessExpiration(long accessExpiration) {
		this.accessExpiration = accessExpiration;
		return this;
	}

	public long getRefreshExpiration() {
		return refreshExpiration;
	}

	public AuthResponse setRefreshExpiration(long refreshExpiration) {
		this.refreshExpiration = refreshExpiration;
		return this;
	}
	
	


}
