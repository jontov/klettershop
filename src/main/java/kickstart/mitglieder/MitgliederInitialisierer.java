/*
q * Copyright 2017-2019 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package kickstart.mitglieder;

import org.salespointframework.core.DataInitializer;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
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

	private static final Logger LOG = LoggerFactory.getLogger(MitgliederInitialisierer.class);

      public static final Role MITGLIEDER_ROLE = Role.of("MITGLIED");
      public static final Role ADMIN_ROLE = Role.of("ADMIN");
	public static final Role SHOPMANAGER_ROLE = Role.of("SHOPMANAGER");
	public static final Role VERLEIHMANAGER_ROLE = Role.of("VERLEIHMANAGER");
      public static final Role EHRENAMT_ROLE = Role.of("EHRENAMT");
	public static final Role GESCHAEFTSFUEHRUNG_ROLE = Role.of("GESCHAEFTSFUEHRUNG");
	public static final Role GRUPPENMANAGER_ROLE = Role.of("GRUPPENMANAGER");


	private final UserAccountManagement userAccountManagement;
	private final MitgliederManagement customerManagement;

	/**
	 * Creates a new {@link MitgliederInitialisierer} with the given {@link UserAccountManagement} and
	 * {@link MitgliederRepository}.
	 *
	 * @param userAccountManagement must not be {@literal null}.
	 * @param customerManagement must not be {@literal null}.
	 */
	MitgliederInitialisierer(UserAccountManagement userAccountManagement, MitgliederManagement customerManagement) {

		Assert.notNull(userAccountManagement, "UserAccountManagement must not be null!");
		Assert.notNull(customerManagement, "CustomerRepository must not be null!");

		this.userAccountManagement = userAccountManagement;
		this.customerManagement = customerManagement;
	}

	/*
	 * (non-Javadoc)
	 * @see org.salespointframework.core.DataInitializer#initialize()
	 */
	@Override
	public void initialize() {

		// Skip creation if database was already populated
		if (userAccountManagement.findByUsername("boss").isPresent()) {
			return;
		}

		LOG.info("Creating default users and customers.");

		userAccountManagement.create("boss", UnencryptedPassword.of("123"), Role.of("BOSS"));

		var password = "123";

		customerManagement.createCustomer("admin", password, MITGLIEDER_ROLE, ADMIN_ROLE);
            customerManagement.createCustomer("verleih", password, MITGLIEDER_ROLE, VERLEIHMANAGER_ROLE);
            customerManagement.createCustomer("shop", password, MITGLIEDER_ROLE, SHOPMANAGER_ROLE);
            customerManagement.createCustomer("gruppen", password, MITGLIEDER_ROLE, GRUPPENMANAGER_ROLE);
			customerManagement.createCustomer("mitglied1", password, MITGLIEDER_ROLE);
            customerManagement.createCustomer("mitglied2", password, MITGLIEDER_ROLE);
            customerManagement.createCustomer("mitglied3", password, MITGLIEDER_ROLE);
			customerManagement.createCustomer("ehrenamt1", password, EHRENAMT_ROLE);
			customerManagement.createCustomer("ehrenamt2", password, EHRENAMT_ROLE);
			customerManagement.createCustomer("ehrenamt3", password, EHRENAMT_ROLE);


	}
}

