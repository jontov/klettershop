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

	@OneToOne
	private UserAccount userAccount;

	public Mitglied(UserAccount userAccount, String username, String address) {
		this.userAccount = userAccount;
		this.username = username;
		this.address = address;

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
		return userAccount.getFirstname() + " " + userAccount.getLastname();
	}


	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	// New method to get the email
	public String getEmail() {
		return userAccount.getEmail();
	}

	public UserAccount getUserAccount() {
	return  userAccount;}

	@Embeddable
	public static final class CustomerIdentifier implements Identifier, Serializable {

		private static final long serialVersionUID = 7740660930809051850L;
		private final UUID identifier;

		CustomerIdentifier() {
			this(UUID.randomUUID());
		}

		CustomerIdentifier(UUID identifier) {
			this.identifier = identifier;
		}

		@Override
		public int hashCode() {
			return Objects.hash(identifier);
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj) {
				return true;
			}

			if (!(obj instanceof CustomerIdentifier)) {
				return false;
			}

			CustomerIdentifier that = (CustomerIdentifier) obj;
			return Objects.equals(identifier, that.identifier);
		}
	}
}
