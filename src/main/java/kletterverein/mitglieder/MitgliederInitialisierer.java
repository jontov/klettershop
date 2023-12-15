package kletterverein.mitglieder;


import org.salespointframework.core.DataInitializer;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

/**
 * Initializes default user accounts and customers. The following are created:
 * <ul>
 * <li>An admin user named "boss".</li>
 * <li>The customers "hans", "dextermorgan", "earlhickey", "mclovinfogell" backed by user accounts with the same
 * name.</li>
 * </ul>
 *
 * @author Oliver Gierke
 */
@Component
@Order(10)
class MitgliederInitialisierer implements DataInitializer {



	private final UserAccountManagement userAccountManagement;
	private final MitgliederManagement customerManagement;
	private static final Logger LOG = LoggerFactory.getLogger(MitgliederInitialisierer.class);



	/**
	 * Creates a new {@link MitgliederInitialisierer} with the given {@link UserAccountManagement} and
	 * {@link MitgliederRepository}.
	 *
	 * @param userAccountManagement must not be {@literal null}.
	 * @param customerManagement must not be {@literal null}.
	 */
	MitgliederInitialisierer(UserAccountManagement userAccountManagement, MitgliederManagement customerManagement) {
		Assert.notNull(userAccountManagement, "UserAccountManagement must not be null!");
		Assert.notNull(customerManagement, "MitgliederManagement must not be null!");

		this.userAccountManagement = userAccountManagement;
		this.customerManagement = customerManagement;
	}

	/*
	 * (non-Javadoc)
	 * @see org.salespointframework.core.DataInitializer#initialize()
	 */
	@Override
	public void initialize() {

		// Skip creation if the database was already populated
		if (userAccountManagement.findByUsername("admin").isPresent()) {
			return;
		}

		LOG.info("Erzeuge dummy-Mitglieder");

		String password = "123";

		customerManagement.createCustomer(createRegistrationForm("admin1", password, "test 1", "User", "Admin Address", "DE89370400440532013000"));
		customerManagement.createCustomer(createRegistrationForm("verleih", password, "Verleih", "User", "Verleih Address", "DE89370400440532013001"));
		customerManagement.createCustomer(createRegistrationForm("shop", password, "Shop", "User", "Shop Address", "DE89370400440532013002"));
		customerManagement.createCustomer(createRegistrationForm("gruppen", password, "Gruppen", "User", "Gruppen Address", "DE89370400440532013003"));
		customerManagement.createCustomer(createRegistrationForm("mitglied1", password, "Mitglied", "One", "Address1", "DE89370400440532013004"));
		customerManagement.createCustomer(createRegistrationForm("mitglied2", password, "Mitglied", "Two", "Address2", "DE89370400440532013005"));
		customerManagement.createCustomer(createRegistrationForm("mitglied3", password, "Mitglied", "Three", "Address3", "DE89370400440532013006"));
		customerManagement.createCustomer(createRegistrationForm("ehrenamt", password, "Ehrenamt", "User", "Ehrenamt Address", "DE89370400440532013007"));}

	private RegistrationForm createRegistrationForm(String username, String password, String firstName,
													String lastName, String address,String iban) {
		RegistrationFormImpl registrationForm = new RegistrationFormImpl();
		registrationForm.setUsername(username);
		registrationForm.setPassword(password);
		registrationForm.setFirstName(firstName);
		registrationForm.setLastName(lastName);
		registrationForm.setAddress(address);
		registrationForm.setIban(iban);
		registrationForm.setRole(MitgliederManagement.MITGLIED_ROLE); // default role

		return registrationForm;
	}
}
