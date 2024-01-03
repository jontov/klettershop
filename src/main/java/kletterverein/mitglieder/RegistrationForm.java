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

      public RegistrationForm(String firstName, String lastName, String adresse, LocalDate dateOfBirth, String email,
                  String iban) {

            /*
             * 
             * if (firstName == null || firstName.isEmpty()) { throw new
             * IllegalArgumentException("firstname cannot be empty");}
             * if(lastName == null || lastName.isEmpty()) {throw new
             * IllegalArgumentException("lastname cannot be empty");}
             * if(adresse == null || adresse.isEmpty()) {throw new
             * IllegalArgumentException("address cannot be empty");}
             * if(dateOfBirth == null || dateOfBirth.isAfter(LocalDate.now())) {throw new
             * IllegalArgumentException("date of birth cannot be in the future");}
             * if(email == null|| email.isEmpty()) {throw new
             * IllegalArgumentException("email cannot be empty");}
             * if(iban == null || iban.isEmpty()) {throw new
             * IllegalArgumentException("iban cannot be empty");}
             * 
             */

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

      public String getIban() {
            return iban;
      }

      public void setFirstName(String firstName) {
            validateNotBlank(firstName, "firstName cannot be empty");
            this.firstName = firstName;
      }

      public void setLastName(String lastName) {
            validateNotBlank(lastName, "lastName cannot be empty");
            this.lastName = lastName;
      }

      public void setAdresse(String adresse) {
            validateNotBlank(adresse, "address cannot be empty");
            this.adresse = adresse;
      }

      public void setDateOfBirth(LocalDate dateOfBirth) {
            validateNotNull(dateOfBirth, "date of birth cannot be null");
            validatePastDate(dateOfBirth, "date of birth must be in the past");
            this.dateOfBirth = dateOfBirth;
      }

      public void setEmail(String email) {
            validateNotBlank(email, "email cannot be empty");
            this.email = email;
      }

      public void setIban(String iban) {
            validateNotBlank(iban, "iban cannot be empty");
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