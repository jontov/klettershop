package kletterverein.mitglieder;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;
import org.jmolecules.ddd.types.Identifier;
import org.salespointframework.core.AbstractAggregateRoot;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;

@Entity
public class Mitglied extends AbstractAggregateRoot<Mitglied.CustomerIdentifier> {


	@EmbeddedId
	private CustomerIdentifier customerIdentifier = new CustomerIdentifier();

	private String username;
	private String address;
	private String firstName;
	private String lastName;
	private String iban;
	private String email;

	public String getIban() {
		return iban;
	}

	public void setIban(String iban) {
		this.iban = iban;
	}
	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}
	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}


	@OneToOne
	private UserAccount userAccount;

	public Mitglied(UserAccount userAccount, String username, String address, String firstName, String lastName, String iban, String email) {
		this.userAccount = userAccount;
		this.username = username;
		this.address = address;
		this.firstName = firstName;
		this.lastName = lastName;
		this.iban = iban;
		this.email = email;

	}

	public Mitglied() {

	}

	@Override
	public CustomerIdentifier getId() {
		return customerIdentifier;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getFullName() {
		return firstName + " " + lastName;
	}


	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}




	public UserAccount getUserAccount() {
	return  userAccount;}



	@Embeddable
	public static final class CustomerIdentifier implements Identifier, Serializable {

		private static final long serialVersionUID = 7740660930809051850L;
		private final @SuppressWarnings("unused") UUID identifier;

		/**
		 * Creates a new unique identifier for {@link Mitglied}s.
		 */
		CustomerIdentifier() {
			this(UUID.randomUUID());
		}

		/**
		 * Only needed for property editor, shouldn't be used otherwise.
		 *
		 * @param identifier The string representation of the identifier.
		 */
		CustomerIdentifier(UUID identifier) {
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

			if (!(obj instanceof CustomerIdentifier that)) {
				return false;
			}

			return this.identifier.equals(that.identifier);
		}
	}
}
