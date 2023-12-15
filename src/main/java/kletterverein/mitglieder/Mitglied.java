package kletterverein.mitglieder;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;
import org.jmolecules.ddd.types.Identifier;
import org.salespointframework.core.AbstractAggregateRoot;
import org.salespointframework.useraccount.UserAccount;

@Entity
public class Mitglied extends AbstractAggregateRoot<Mitglied.Mitgliedsnummer> {

	@EmbeddedId
	private Mitgliedsnummer mitgliedsnummer;
      @OneToOne
	private UserAccount userAccount;
	private String address;
	private String iban;
      private LocalDate dateOfBirth;
      private Mitgliedsstatus mitgliedsstatus = Mitgliedsstatus.UNBESTAETIGT;
	

	public Mitglied(UserAccount userAccount, LocalDate dateOfBirth, String address, String iban) {
		this.userAccount = userAccount;
		this.address = address;
            if(iban != null){
                  this.iban = iban;
            }
            this.mitgliedsnummer = new Mitgliedsnummer();
            this.dateOfBirth = dateOfBirth;
	}

      public Mitglied(UserAccount userAccount, LocalDate dateOfBirth, String address){
            this(userAccount, dateOfBirth, address, null);
      }

	public Mitglied() {
	}

	@Override
	public Mitgliedsnummer getId() {
		return mitgliedsnummer;
	}

      public UserAccount getUserAccount() {
	      return userAccount;
      }

      public String getIban() {
		return iban;
	}

	public void setIban(String iban) {
		this.iban = iban;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

      public Mitgliedsstatus getMitgliedsstatus(){
            return mitgliedsstatus;
      }

      public void setMitgliedsstatus(Mitgliedsstatus mitgliedsstatus){
            this.mitgliedsstatus = mitgliedsstatus;
      }
      
      public LocalDate getDateOfBirth() {
            return dateOfBirth;
      }

      public void setDateOfBirth(LocalDate dateOfBirth) {
            this.dateOfBirth = dateOfBirth;
      }

      public String getUsername(){
            return userAccount.getUsername();
      }

      public String getFullName(){
            return userAccount.getFirstname()+" "+userAccount.getLastname();
      }

	@Embeddable
	public static final class Mitgliedsnummer implements Identifier, Serializable {

		private static final long serialVersionUID = 7740660930809051850L;
		private final @SuppressWarnings("unused") UUID identifier;

		/**
		 * Creates a new unique identifier for {@link Mitglied}s.
		 */
		Mitgliedsnummer() {
			this(UUID.randomUUID());
		}

		/**
		 * Only needed for property editor, shouldn't be used otherwise.
		 *
		 * @param identifier The string representation of the identifier.
		 */
		Mitgliedsnummer(UUID identifier) {
			this.identifier = identifier;
		}

		/*
		 * (non-Javadoc)
		 *
		 * @see java.lang.Object#hashCode()
		 */
		@Override
		public int hashCode() {

			final int prime = 31;
			int result = 1;

			result = prime * result + (identifier == null ? 0 : identifier.hashCode());

			return result;
		}

		/*
		 * (non-Javadoc)
		 *
		 * @see java.lang.Object#equals(java.lang.Object)
		 */
		@Override
		public boolean equals(Object obj) {

			if (obj == this) {
				return true;
			}

			if (!(obj instanceof Mitgliedsnummer that)) {
				return false;
			}

			return this.identifier.equals(that.identifier);
		}
	}
}