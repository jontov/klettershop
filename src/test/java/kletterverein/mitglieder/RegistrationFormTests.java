package kletterverein.mitglieder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
public class RegistrationFormTests {
	RegistrationForm registrationForm = new RegistrationForm("firstName", "lastName", "address", LocalDate.of(2001, 1, 30), "email", "iban");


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


	
	@Test
	void formFirstNameTests() {
		assertThrows(IllegalArgumentException.class, () -> registrationForm.setFirstName(null), "firstname cannot be null");
		assertThrows(IllegalArgumentException.class, () -> registrationForm.setFirstName(""), "firstname cannot be empty");
	}


	@Test
	void formLastNameTests() {
		assertThrows(IllegalArgumentException.class, () -> registrationForm.setLastName(null), "lastname cannot be null");
		assertThrows(IllegalArgumentException.class, () -> registrationForm.setLastName(""), "lastname cannot be empty");
	}


	@Test
	void formAddressTest() {
		assertThrows(IllegalArgumentException.class, () -> registrationForm.setAdresse(null), "address cannot be null");
		assertThrows(IllegalArgumentException.class, () -> registrationForm.setAdresse(""), "address cannot be empty");
	}


	@Test
	void formDateOfBirthTest() {
		assertThrows(IllegalArgumentException.class, () -> registrationForm.setDateOfBirth(null), "date of birth cannot be null");
		assertThrows(IllegalArgumentException.class, () -> registrationForm.setDateOfBirth(LocalDate.now().plusDays(1)), "date of birth must be in the past");
	}

	@Test
	void formEmailTest() {
		assertThrows(IllegalArgumentException.class, () -> registrationForm.setEmail(null), "email cannot be null");
		assertThrows(IllegalArgumentException.class, () -> registrationForm.setEmail(""), "email cannot be empty");
	}


	@Test
	void formIbanTest() {
		assertThrows(IllegalArgumentException.class, () -> registrationForm.setIban(null), "iban cannot be null");
		assertThrows(IllegalArgumentException.class, () -> registrationForm.setIban(""), "iban cannot be empty");
	}

	@Test
	void setFirstNameTest() {
		registrationForm.setFirstName("firstName2");
		assertEquals("firstName2", registrationForm.getFirstName());
	}

	@Test
	void setLastNameTest() {
		registrationForm.setLastName("lastName2");
		assertEquals("lastName2", registrationForm.getLastName());
	}

	@Test
	void setAddressTest() {
		registrationForm.setAdresse("address2");
		assertEquals("address2", registrationForm.getAdresse());
	}

	@Test
	void setDateOfBirthTest() {
		registrationForm.setDateOfBirth(LocalDate.of(2002,1,30));
		assertEquals(LocalDate.of(2002,1,30), registrationForm.getDateOfBirth());
	}

	@Test
	void setEmailTest() {
		registrationForm.setEmail("email2");
		assertEquals("email2", registrationForm.getEmail());
	}

	@Test
	void setIbanTest() {
		registrationForm.setIban("iban2");
		assertEquals("iban2", registrationForm.getIban());
	}

}