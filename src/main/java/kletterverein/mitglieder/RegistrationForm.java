package kletterverein.mitglieder;

import java.time.LocalDate;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

public class RegistrationForm {
      
      @NotEmpty
      private String firstName;
      @NotEmpty
      private String lastName;
      @NotEmpty
      private String adresse;
      @NotNull @Past
      private LocalDate dateOfBirth;
      @NotEmpty
      private String email;
      private String iban;

      public RegistrationForm(String firstName, String lastName, String adresse, LocalDate dateOfBirth, String email, String iban) {
		  /*

		  if (firstName == null || firstName.isEmpty()) { throw new IllegalArgumentException("firstname cannot be null or empty");}
		  if(lastName == null || lastName.isEmpty()) {throw new IllegalArgumentException("lastname cannot be null or empty");}
		  if(adresse == null || adresse.isEmpty()) {throw new IllegalArgumentException("adresse cannot be null or empty");}
		  if(dateOfBirth == null || dateOfBirth.isAfter(LocalDate.now())) {throw new IllegalArgumentException("date cannot be null or future");}
		  if(email == null|| email.isEmpty()) {throw new IllegalArgumentException("email cannot be null or empty");}
		  if(iban == null || iban.isEmpty()) {throw new IllegalArgumentException("iban cannot be null or empty");}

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

      public String getIban(){
            return iban;
      }

      public void setFirstName(String firstName) {
            this.firstName = firstName;
      }

      public void setLastName(String lastName) {
            this.lastName = lastName;
      }

      public void setAdresse(String adresse) {
            this.adresse = adresse;
      }

      public void setDateOfBirth(LocalDate dateOfBirth) {
            this.dateOfBirth = dateOfBirth;
      }

      public void setEmail(String email) {
            this.email = email;
      }

      public void setIban(String iban) {
            this.iban = iban;
      }
}