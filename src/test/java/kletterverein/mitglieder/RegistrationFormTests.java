package kletterverein.mitglieder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
public class RegistrationFormTests {


	@Test
	void constructorTest() {
		RegistrationForm registrationForm  = new RegistrationForm("firstName","lastName","address",LocalDate.of(2001,1,30),"email","iban");
		assertEquals("firstName" , registrationForm.getFirstName());
		assertEquals("lastName", registrationForm.getLastName());
		assertEquals("address", registrationForm.getAdresse());
		assertEquals(LocalDate.of(2001,1,30), registrationForm.getDateOfBirth());
		assertEquals("email", registrationForm.getEmail());
		assertEquals("iban",registrationForm.getIban());
	}
	@Disabled
	@Test
	void formFirstNameTests() {
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("","lastName","address",LocalDate.of(2001,1,30),"email","iban"),"firstName cannot be empty");
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm(null,"lastName","address",LocalDate.of(2001,1,30),"email","iban"),"firstName cannot be null");
	}
	@Disabled
	@Test
	void formLastNameTests() {
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("firstName","","address",LocalDate.of(2001,1,30),"email","iban"),"lastName cannot be empty");
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("",null,"address",LocalDate.of(2001,1,30),"email","iban"),"lastName cannot be null");
	}
	@Disabled
	@Test
	void formAddressTest() {
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("firstName","lastName","",LocalDate.of(2001,1,30),"email","iban"),"address cannot be empty");
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("firstName","lastName",null,LocalDate.of(2001,1,30),"email","iban"),"address cannot be null");
	}

	@Disabled
	@Test
	void formDateOfBirthTest() {
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("firstName","lastName","address",LocalDate.now().plusDays(1),"","iban"),"date of birth cannot be in the future");
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("firstName","lastName","address",null,"","iban"),"date of birth cannot be null");
	}

	@Disabled
	@Test
	void formEmailTest() {
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("firstName","lastName","address",LocalDate.of(2001,1,30),"","iban"),"email cannot be empty");
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("firstName","lastName","address",LocalDate.of(2001,1,30), null,"iban"),"email cannot be null");
	}

	@Disabled
	@Test
	void formIbanTest() {
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("firstName","lastName","address",LocalDate.of(2001,1,30),"email",""),"iban cannot be empty");
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("firstName","lastName","address",LocalDate.of(2001,1,30),"email",null),"iban cannot be null");
	}

}