package kletterverein.mitglieder;

import java.time.LocalDate;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import org.jmolecules.ddd.annotation.Service;

public class RegistrationForm {

      private String firstName;
      private String lastName;
      private String adresse;
      private LocalDate dateOfBirth;
      private String email;
      private String iban;

      public RegistrationForm(String firstName, String lastName, String adresse, LocalDate dateOfBirth, String email, String iban) {


            this.firstName = firstName;
            this.lastName = lastName;
            this.adresse = adresse;
            this.dateOfBirth = dateOfBirth;
            this.email = email;
            this.iban = iban;
      }

      public String getFirstName() {
            return firstName;
      }

      public String getLastName() {
            return lastName;
      }

      public String getAdresse() {
            return adresse;
      }

      public LocalDate getDateOfBirth() {
            return dateOfBirth;
      }

      public String getEmail() {
            return email;
      }

      public String getIban(){
            return iban;
      }

      public void setFirstName(String firstName) {
		  validateNotBlank(firstName, "First name cannot be null or empty");
		  validateNotBlank(iban, "First name cannot be null or empty");
		  this.firstName = firstName;
      }

      public void setLastName(String lastName) {
		  validateNotBlank(lastName, "Last name cannot be null or empty");
		  validateNotNull(lastName, "Last name cannot be null or empty");
		  this.lastName = lastName;
      }

      public void setAdresse(String adresse) {
		  validateNotBlank(adresse, "Address cannot be null or empty");
		  validateNotNull(adresse, "Adress cannot be null or empty");
		  this.adresse = adresse;
      }

      public void setDateOfBirth(LocalDate dateOfBirth) {
		  validateNotNull(dateOfBirth, "Date of birth cannot be null");
		  validatePastDate(dateOfBirth, "Date of birth must be in the past");
		  this.dateOfBirth = dateOfBirth;
      }

      public void setEmail(String email) {
		  validateNotBlank(email, "Email cannot be null or empty");
		  validateNotNull(email, "Email cannot be null or empty");
		  this.email = email;
      }

      public void setIban(String iban) {
		  validateNotBlank(iban, "IBAN cannot be null or empty");
		  validateNotNull(iban, "IBAN cannot be null or empty");
		  this.iban = iban;
      }
	private void validateNotBlank(String value, String message) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(message);
		}
	}

	private void validateNotNull(Object value, String message) {
		if (value == null) {
			throw new IllegalArgumentException(message);
		}
	}

	private void validatePastDate(LocalDate date, String message) {
		if (date.isAfter(LocalDate.now())) {
			throw new IllegalArgumentException(message);
		}
	}


}