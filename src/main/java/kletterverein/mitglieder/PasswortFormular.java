package kletterverein.mitglieder;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.Errors;


class PasswortFormular {

	@NotEmpty @Pattern(regexp = "(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9]).{8,}", message = "Das Passwort muss min. 8 Zeichen lang sein, ein Sonderzeichen, eine Zahl, einen Klein- und einen Großbuchstaben besitzen")
	private final String password;
	private final @NotEmpty String matchingPassword;

	public PasswortFormular(String password, String matchingPassword) {
		if (password == null || password.isEmpty()) {
			throw new IllegalArgumentException("Password must not be null or empty!");
		}
		if (matchingPassword == null || matchingPassword.isEmpty()) {
			throw new IllegalArgumentException("Matching password must not be null or empty!");
		}
		this.password = password;
		this.matchingPassword = matchingPassword;
	}

	public String getPassword() {
		return password;
	}

	public String getMatchingPassword() {
		return matchingPassword;
	}

	public void validate(Errors errors) {
		


		if(!password.equals(matchingPassword)){
			errors.rejectValue("matchingPassword", "die Passwoerter stimmen nich ueberein");
		}
	}
}