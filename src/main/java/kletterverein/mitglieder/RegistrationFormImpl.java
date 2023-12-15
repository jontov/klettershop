package kletterverein.mitglieder;

import org.salespointframework.useraccount.Role;

public class RegistrationFormImpl implements RegistrationForm {

	private String username;
	private String password;
	private String firstName;
	private String lastName;
	private String iban;
	private String address;
	private Role role;
	private String email;



	@Override
	public String getFirstName() {
		return firstName;
	}

	@Override
	public String getLastName() {
		return lastName;
	}

	@Override
	public String getPassword() {
		return password;
	}

	@Override
	public String getIban() {
		return iban;
	}

	@Override
	public String getAddress() {
		return address;
	}

	@Override
	public String getUsername() {
		return username;
	}

	@Override
	public Role getRole() {
		return role;
	}

	@Override
	public String getEmail() {
		return email;
	}



	public void setUsername(String username) {
		this.username = username;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public void setIban(String iban) {
		this.iban = iban;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public void setRole(Role role) {
		this.role = role;
	}
	public void setEmail(String email) {
		this.email = email;
	}
}
