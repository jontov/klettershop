package kletterverein.mitglieder;
import org.salespointframework.useraccount.Role;


public interface RegistrationForm {
	String getFirstName();
	String getLastName();
	String getPassword();
	String getIban();
	String getAddress();
	String getUsername();
	Role getRole();
	String getEmail();
}
