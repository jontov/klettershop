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
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

/**
 * Implementation of business logic related to {@link Mitglied}s.
 *
 * @author Oliver Gierke
 */
@Service
@Transactional
public class MitgliederManagement {

	public static final Role MITGLIEDER_ROLE = Role.of("MITGLIED");
      public static final Role ADMIN_ROLE = Role.of("ADMIN");
	public static final Role SHOPMANAGER_ROLE = Role.of("SHOPMANAGER");
	public static final Role VERLEIHMANAGER_ROLE = Role.of("VERLEIHMANAGER");
      public static final Role EHRENAMT_ROLE = Role.of("EHRENAMT");
	public static final Role GESCHAEFTSFUEHRUNG_ROLE = Role.of("GESCHAEFTSFUEHRUNG");
	public static final Role GRUPPENMANAGER_ROLE = Role.of("GRUPPENMANAGER");



	private final MitgliederRepository customers;
	private final UserAccountManagement userAccounts;

	/**
	 * Creates a new {@link MitgliederManagement} with the given {@link MitgliederRepository} and
	 * {@link UserAccountManagement}.
	 *
	 * @param customers must not be {@literal null}.
	 * @param userAccounts must not be {@literal null}.
	 */
	MitgliederManagement(MitgliederRepository customers, UserAccountManagement userAccounts) {

		Assert.notNull(customers, "CustomerRepository must not be null!");
		Assert.notNull(userAccounts, "UserAccountManagement must not be null!");

		this.customers = customers;
		this.userAccounts = userAccounts;
	}

      public Mitglied createCustomer(String name, String pwd, Role... rollen) {

		var password = UnencryptedPassword.of(pwd);
		var userAccount = userAccounts.create(name, password, rollen);

		return customers.save(new Mitglied(userAccount, "adresse"));
	}

	/**
	 * Returns all {@link Mitglied}s currently available in the system.
	 *
	 * @return all {@link Mitglied} entities.
	 */
	public Streamable<Mitglied> findAll() {
		return customers.findAll();
	}
}
