package insta_app.entity;


import java.util.ArrayList;
import java.util.List;

import insta_app.enums.Role;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;

	private String name;

	private String email;

	private String password;

	private boolean login;

	private Role role;

	private boolean isVerify;

	@OneToMany(mappedBy = "user")
	private List<AccessToken> alist=new ArrayList<>();

	@OneToMany(mappedBy = "user")
	private List<RefreshToken> rlist=new ArrayList<>(); 

	public boolean isVerify() {
		return isVerify;
	}


	public List<AccessToken> getAlist() {
		return alist;
	}



	public void setAlist(List<AccessToken> alist) {
		this.alist = alist;
	}



	public List<RefreshToken> getRlist() {
		return rlist;
	}



	public void setRlist(List<RefreshToken> rlist) {
		this.rlist = rlist;
	}



	public void setVerify(boolean isVerify) {
		this.isVerify = isVerify;
	}

	public boolean isLogin() {
		return login;
	}

	public void setLogin(boolean login) {
		this.login = login;
	}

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

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}



}
