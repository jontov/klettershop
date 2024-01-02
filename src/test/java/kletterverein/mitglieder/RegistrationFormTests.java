package kletterverein.mitglieder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

	
	@Test
	void formFirstNameTests() {
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("","lastName","address",LocalDate.of(2001,1,30),"email","iban"),"firstName cannot be empty");
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm(null,"lastName","address",LocalDate.of(2001,1,30),"email","iban"),"firstName cannot be null");
	}


	@Test
	void formLastNameTests() {
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("firstName","","address",LocalDate.of(2001,1,30),"email","iban"),"lastName cannot be empty");
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("",null,"address",LocalDate.of(2001,1,30),"email","iban"),"lastName cannot be null");
	}


	@Test
	void formAddressTest() {
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("firstName","lastName","",LocalDate.of(2001,1,30),"email","iban"),"address cannot be empty");
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("firstName","lastName",null,LocalDate.of(2001,1,30),"email","iban"),"address cannot be null");
	}


	@Test
	void formDateOfBirthTest() {
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("firstName","lastName","address",LocalDate.now().plusDays(1),"","iban"),"date of birth cannot be in the future");
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("firstName","lastName","address",null,"","iban"),"date of birth cannot be null");
	}

	@Test
	void formEmailTest() {
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("firstName","lastName","address",LocalDate.of(2001,1,30),"","iban"),"email cannot be empty");
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("firstName","lastName","address",LocalDate.of(2001,1,30), null,"iban"),"email cannot be null");
	}


	@Test
	void formIbanTest() {
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("firstName","lastName","address",LocalDate.of(2001,1,30),"email",""),"iban cannot be empty");
		assertThrows(IllegalArgumentException.class, () -> new RegistrationForm("firstName","lastName","address",LocalDate.of(2001,1,30),"email",null),"iban cannot be null");
	}

	@Test
	void setFirstNameTest() {
		RegistrationForm registrationForm  = new RegistrationForm("firstName","lastName","address",LocalDate.of(2001,1,30),"email","iban");
		registrationForm.setFirstName("firstName2");
		assertEquals("firstName2", registrationForm.getFirstName());
	}

	@Test
	void setLastNameTest() {
		RegistrationForm registrationForm  = new RegistrationForm("firstName","lastName","address",LocalDate.of(2001,1,30),"email","iban");
		registrationForm.setLastName("lastName2");
		assertEquals("lastName2", registrationForm.getLastName());
	}

	@Test
	void setAddressTest() {
		RegistrationForm registrationForm  = new RegistrationForm("firstName","lastName","address",LocalDate.of(2001,1,30),"email","iban");
		registrationForm.setAdresse("address2");
		assertEquals("address2", registrationForm.getAdresse());
	}

	@Test
	void setDateOfBirthTest() {
		RegistrationForm registrationForm  = new RegistrationForm("firstName","lastName","address",LocalDate.of(2001,1,30),"email","iban");
		registrationForm.setDateOfBirth(LocalDate.of(2002,1,30));
		assertEquals(LocalDate.of(2002,1,30), registrationForm.getDateOfBirth());
	}

	@Test
	void setEmailTest() {
		RegistrationForm registrationForm  = new RegistrationForm("firstName","lastName","address",LocalDate.of(2001,1,30),"email","iban");
		registrationForm.setEmail("email2");
		assertEquals("email2", registrationForm.getEmail());
	}

	@Test
	void setIbanTest() {
		RegistrationForm registrationForm  = new RegistrationForm("firstName","lastName","address",LocalDate.of(2001,1,30),"email","iban");
		registrationForm.setIban("iban2");
		assertEquals("iban2", registrationForm.getIban());
	}

}