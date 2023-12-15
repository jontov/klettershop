/*
 * Copyright 2017-2019 the original author or authors.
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
package kletterverein.mitglieder;

import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.Optional;

/**
 * Implementation of business logic related to {@link Mitglied}s.
 *
 * @author Oliver Gierke
 */

@Service
@Transactional
public class MitgliederManagement {

	public static final Role MITGLIED_ROLE = Role.of("MITGLIED");
	public static final Role ADMIN_ROLE = Role.of("ADMIN");
	public static final Role SHOPMANAGER_ROLE = Role.of("SHOPMANAGER");
	public static final Role VERLEIHMANAGER_ROLE = Role.of("VERLEIHMANAGER");
	public static final Role EHRENAMT_ROLE = Role.of("EHRENAMT");
	public static final Role GESCHAEFTSFUEHRUNG_ROLE = Role.of("GESCHAEFTSFUEHRUNG");
	public static final Role GRUPPENMANAGER_ROLE = Role.of("GRUPPENMANAGER");

	private final MitgliederRepository customers;
	private final UserAccountManagement userAccounts;

	@Autowired
	public MitgliederManagement(MitgliederRepository customers, UserAccountManagement userAccounts) {
		Assert.notNull(customers, "CustomerRepository must not be null!");
		Assert.notNull(userAccounts, "UserAccountManagement must not be null!");

		this.customers = customers;
		this.userAccounts = userAccounts;
	}

	public void createCustomer(RegistrationForm registrationForm) {
		Assert.notNull(registrationForm, "RegistrationForm must not be null");

		String firstName = registrationForm.getFirstName();
		String lastName = registrationForm.getLastName();
		String username = registrationForm.getUsername();
		String pwd = registrationForm.getPassword();
		String iban = registrationForm.getIban();

		Assert.hasText(firstName, "First name must not be empty or null");
		Assert.hasText(lastName, "Last name must not be empty or null");
		Assert.hasText(username, "Username must not be empty or null");
		Assert.hasText(pwd, "Password must not be empty or null");

		String fullName = firstName + " " + lastName;
		var password = UnencryptedPassword.of(pwd);
		Role role = determineDefaultRole(registrationForm);

		// Create UserAccount
		var userAccount = userAccounts.create(username, password, role);
		userAccount.setFirstname(firstName);
		userAccount.setLastname(lastName);

		// Create Mitglied
		var mitglied = new Mitglied(userAccount, username, registrationForm.getAddress(),
			registrationForm.getFirstName(), registrationForm.getLastName(), registrationForm.getIban(), registrationForm.getEmail());
		mitglied.setFirstName(firstName);
		mitglied.setLastName(lastName);
		mitglied.setIban(iban);

		// Save Mitglied
		customers.save(mitglied);
	}



	public Streamable<Mitglied> findAll() {
		return customers.findAll();
	}

	public Mitglied findById(UserAccount.UserAccountIdentifier userId) {
		return customers.findById(userId).orElseThrow(() -> new IllegalArgumentException("Member not found"));
	}

	public void save(Mitglied mitglied) {
		customers.save(mitglied);
	}

	private Role determineDefaultRole(RegistrationForm registrationForm) {
		// You can implement custom logic to determine the default role based on conditions.
		// For now, returning MITGLIED_ROLE as the default.
		return MITGLIED_ROLE;
	}

	public void deleteUser(UserAccount.UserAccountIdentifier userId) {
		Optional<Mitglied> customer = customers.findById(userId);

		if (customer.isPresent()) {
			customers.deleteById(userId);
		} else {
			throw new IllegalStateException("User with ID " + userId + " was not found.");
		}
	}

}

