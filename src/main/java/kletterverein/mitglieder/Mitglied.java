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
public class Mitglied extends AbstractAggregateRoot<Mitglied.MitgliedIdentifier> {

	@EmbeddedId
	private MitgliedIdentifier mitgliedIdentifier;
      @OneToOne
	private UserAccount userAccount;
	private String address;
	private String iban;
      private LocalDate dateOfBirth;
      private Mitgliedsstatus mitgliedsstatus = Mitgliedsstatus.UNBESTAETIGT;
	

	public Mitglied(UserAccount userAccount, LocalDate dateOfBirth, String address, String iban) {
		if (userAccount == null) {
			throw new IllegalArgumentException("UserAccount must not be null!");
		}
		if (address == null || address.isEmpty()) {
			throw new IllegalArgumentException("Address must not be null!");
		}
		if (dateOfBirth == null || dateOfBirth.isBefore(LocalDate.of(1900, 1, 1)) || dateOfBirth.isAfter(LocalDate.now())) {
			throw new IllegalArgumentException("Date of birth must not be null!");
		}

		this.userAccount = userAccount;
		this.address = address;
            if(iban != null){
                  this.iban = iban;
            }
            this.mitgliedIdentifier = new MitgliedIdentifier();
            this.dateOfBirth = dateOfBirth;
	}

      public Mitglied(UserAccount userAccount, LocalDate dateOfBirth, String address){
            this(userAccount, dateOfBirth, address, null);
      }

	public Mitglied() {
	}

	@Override
	public MitgliedIdentifier getId() {
		return mitgliedIdentifier;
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
	public static final class MitgliedIdentifier implements Identifier, Serializable {

		private static final long serialVersionUID = 7740660930809051850L;
		private final @SuppressWarnings("unused") UUID identifier;

		/**
		 * Creates a new unique identifier for {@link Mitglied}s.
		 */
		MitgliedIdentifier() {
			this(UUID.randomUUID());
		}

		/**
		 * Only needed for property editor, shouldn't be used otherwise.
		 *
		 * @param identifier The string representation of the identifier.
		 */
		MitgliedIdentifier(UUID identifier) {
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

			if (!(obj instanceof MitgliedIdentifier that)) {
				return false;
			}

			return this.identifier.equals(that.identifier);
		}
	}
}