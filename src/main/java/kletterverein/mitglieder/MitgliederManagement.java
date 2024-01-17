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
import org.salespointframework.useraccount.UserAccount.UserAccountIdentifier;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import kletterverein.mitglieder.Mitglied.MitgliedIdentifier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Implementation of business logic related to {@link Mitglied}s.
 *
 * @author Oliver Gierke
 */

@Service
@Transactional
public class MitgliederManagement {

	public static final Role MITGLIED_Role = Role.of("MITGLIED");
	public static final Role ADMIN_Role = Role.of("ADMIN");
	public static final Role SHOP_Role = Role.of("SHOPMANAGER");
	public static final Role VERLEIHMANAGER_Role = Role.of("VERLEIHMANAGER");
	public static final Role EHRENAMT_Role = Role.of("EHRENAMT");
	public static final Role GESCHAEFTSFUEHRUNG_Role = Role.of("GESCHAEFTSFUEHRUNG");
	public static final Role GRUPPEN_Role = Role.of("GRUPPENMANAGER");
	public static final Role POST_Role = Role.of("POSTMANAGER");
	public static final Role MITGLIEDERMANAGER_Role = Role.of("MITGLIEDERMANAGER");

	private double nextFreeId = 23000000001.0;
	private SortedSet<Double> listOfHoles = new TreeSet<>();

	private final Map<UserAccount.UserAccountIdentifier, Mitglied.MitgliedIdentifier> idDatabase = new HashMap<>();

	private final MitgliederRepository mitglieder;
	@Autowired
	private final UserAccountManagement userAccounts;

	// @Autowired
	public MitgliederManagement(MitgliederRepository mitglieder, UserAccountManagement userAccounts) {
		Assert.notNull(mitglieder, "MitgliederRepository must not be null!");
		Assert.notNull(userAccounts, "UserAccountManagement must not be null!");

		this.mitglieder = mitglieder;
		this.userAccounts = userAccounts;
	}

	public UsernameAndPassword createMitglied(RegistrationForm registrationForm) {
		Assert.notNull(registrationForm, "RegistrationForm must not be null");

		String firstName = registrationForm.getFirstName();
		String lastName = registrationForm.getLastName();
		String iban = registrationForm.getIban();
		// String adresse = registrationForm.getAdresse();
		LocalDate dateOfBirth = registrationForm.getDateOfBirth();
		// String email = registrationForm.getEmail();
		// String iban = registrationForm.getIban();

		// Assert.hasText(firstName, "First name must not be empty or null");
		// Assert.hasText(lastName, "Last name must not be empty or null");
		// Assert.hasText(username, "Username must not be empty or null");

		String pwd = "Start" + lastName + firstName + dateOfBirth.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
		// String fullName = firstName + " " + lastName;
		UnencryptedPassword password = UnencryptedPassword.of(pwd);
		// Role role = MITGLIED_Role;

		String username = getFirstFreeId();

		// Create UserAccount
		UserAccount userAccount = userAccounts.create(username, password, MITGLIED_Role);
		userAccount.setFirstname(firstName);
		userAccount.setLastname(lastName);
		userAccount.setEmail(registrationForm.getEmail());
		userAccounts.save(userAccount);

		// Create Mitglied
		Mitglied mitglied = new Mitglied(userAccount, dateOfBirth, registrationForm.getAdresse());

		if (iban != null) {
			mitglied.setIban(iban);
		}

		// Save Mitglied
		mitglieder.save(mitglied);

		// muss später aktiviert werden, damit nicht jedes neue Mitglied sich sofort
		// anmelden kann
		userAccounts.disable(userAccount.getId());

		idDatabase.put(userAccount.getId(), mitglied.getId());

		return new UsernameAndPassword(username, pwd);
	}

	public Streamable<Mitglied> findAll() {
		return mitglieder.findAll();
	}

	public Optional<Mitglied> findById(MitgliedIdentifier id) {
		Assert.notNull(id, "MitgliederIdentifier darf nicht null sein");
		return mitglieder.findById(id);
	}

	// private Role determineDefaultRole(RegistrationForm registrationForm) {
	// // You can implement custom logic to determine the default role based on
	// conditions.
	// // For now, returning MITGLIED_Role as the default.
	// return MITGLIED_Role;

	public void deleteMitgliedByUsername(String username) {
		Optional<Mitglied> mitglied = mitglieder.findByUserAccountUsername(username);
		mitglied.ifPresent(mitglieder::delete);
	}

	public void assignRole(UserAccount.UserAccountIdentifier userId, String roleName) {
		Optional<Mitglied> optMitglied = mitglieder.findById(idDatabase.get(userId));
		if (optMitglied.isPresent()) {
			Mitglied mitglied = optMitglied.get();
			UserAccount userAccount = mitglied.getUserAccount();

			Role newRole = Role.of(roleName);

			userAccount.add(newRole);
			userAccounts.save(userAccount);
		}
	}

	public void removeRole(UserAccount.UserAccountIdentifier userId, String roleName) {
		Optional<Mitglied> optMitglied = mitglieder.findById(idDatabase.get(userId));
		if (optMitglied.isPresent()) {
			Mitglied mitglied = optMitglied.get();
			UserAccount userAccount = mitglied.getUserAccount();
			userAccount.remove(Role.of(roleName));
			userAccounts.save(userAccount);
		}
	}

	public void deleteUser(UserAccount.UserAccountIdentifier userId) {
		MitgliedIdentifier mitgliedId = idDatabase.get(userId);
		if (mitgliedId == null) {
			// später darf das nicht mehr auftreten, aber jetzt haben Admin, ... ein
			// Useraccount, aber kein Mitgliedsaccount
			return;
		}
		Optional<Mitglied> optMitglied = mitglieder.findById(mitgliedId);
		if (optMitglied.isPresent()) {
			String username = optMitglied.get().getUserAccount().getUsername();
			double tmpDouble = Double.parseDouble(username);
			mitglieder.deleteById(mitgliedId);
			listOfHoles.add(tmpDouble);
			idDatabase.remove(userId);
		} // else {
			// throw new IllegalStateException("User with ID " + userId + " was not
			// found.");
			// }
	}

	private String getFirstFreeId() {
		if (listOfHoles.isEmpty()) {
			nextFreeId += 1;
			return BigDecimal.valueOf(nextFreeId - 1).toString();
		}
		return BigDecimal.valueOf(listOfHoles.first()).toString();
		// return String.valueOf(firstFreeId).split("\\.")[0];
	}

	public void bestaetigeMitglied(UserAccount.UserAccountIdentifier userAccountIdentifier) {
		Optional<Mitglied> optMitglied = mitglieder.findById(idDatabase.get(userAccountIdentifier));

		if (optMitglied.isPresent()) {
			Mitglied member = optMitglied.get();
			member.setMitgliedsstatus(Mitgliedsstatus.BESTAETIGT);
			member.getUserAccount().setEnabled(true);
		} else {
			throw new IllegalArgumentException(
					"Mitglied nicht gefunden für die Benutzerkontokennung: " + userAccountIdentifier);
		}
	}

	public void beantrageLoeschung(UserAccount.UserAccountIdentifier userAccountIdentifier) {
		Optional<Mitglied> optMitglied = mitglieder.findById(idDatabase.get(userAccountIdentifier));
		if (optMitglied.isPresent()) {
			optMitglied.get().setMitgliedsstatus(Mitgliedsstatus.WILLLOESCHEN);
		}
	}

	public void saveMitglied(Mitglied mitglied) {
		mitglieder.save(mitglied);
	}

	public List<Mitglied> findMitgliederByStatus(Set<Mitgliedsstatus> mitgliedsstatus) {
		Streamable<Mitglied> all = mitglieder.findAll();
		List<Mitglied> result = new LinkedList<>();
		Iterator<Mitglied> iter = all.iterator();
		while (iter.hasNext()) {
			Mitglied tmp = iter.next();
			if (mitgliedsstatus.contains(tmp.getMitgliedsstatus())) {
				result.add(tmp);
			}
		}
		return result;
	}

	public Optional<Mitglied> findMitgliedByUserId(UserAccountIdentifier id) {
		Assert.notNull(id, "UserAccountIdentifier darf nicht null sein");
		return mitglieder.findById(idDatabase.get(id));
	}

	public List<Mitglied> findMitgliederByRole(String roleName) {
		Role role = Role.of(roleName);
		return mitglieder.findAll()
				.filter(m -> m.getUserAccount().hasRole(role))
				.toList();
	}

	public List<Mitglied> findMitgliederByRoleNotMitglied() {
		Role mitgliedRole = Role.of("MITGLIED");

		return mitglieder.findAll()
				.filter(m -> m.getUserAccount().getRoles().stream().anyMatch(role -> !role.equals(mitgliedRole)))
				.toList();
	}

	public void aenderePasswort(UserAccount userAccount, PasswortFormular passwortFormular) {
		Optional<Mitglied> optMitglied = mitglieder.findById(idDatabase.get(userAccount.getId()));
		if (optMitglied.isPresent()) {
			Mitglied mitglied = optMitglied.get();
			if (mitglied.getMitgliedsstatus().equals(Mitgliedsstatus.STARTPASSWORT)) {
				mitglied.setMitgliedsstatus(Mitgliedsstatus.BESTAETIGT);
				mitglieder.save(mitglied);
			}
		}
		if (passwortFormular.getPassword().equals(passwortFormular.getMatchingPassword())) {
			userAccounts.changePassword(userAccount, UnencryptedPassword.of(passwortFormular.getPassword()));
		}
	}

	public static class UsernameAndPassword {
		private String username;
		private String password;

		public UsernameAndPassword(String username, String password) {
			this.username = username;
			this.password = password;
		}

		public String getUsername() {
			return username;
		}

		public String getPassword() {
			return password;
		}
	}

	void createCustomUser(RegistrationForm registrationForm, String userName, UnencryptedPassword password,
			Role... roles) {
		Assert.notNull(registrationForm, "RegistrationForm must not be null");

		String firstName = registrationForm.getFirstName();
		String lastName = registrationForm.getLastName();
		String iban = registrationForm.getIban();
		LocalDate dateOfBirth = registrationForm.getDateOfBirth();

		UserAccount userAccount = userAccounts.create(userName, password, roles);
		userAccount.setFirstname(firstName);
		userAccount.setLastname(lastName);
		userAccount.setEmail(registrationForm.getEmail());
		userAccounts.save(userAccount);

		// Create Mitglied
		Mitglied mitglied = new Mitglied(userAccount, dateOfBirth, registrationForm.getAdresse());

		if (iban != null) {
			mitglied.setIban(iban);
		}

		// Save Mitglied
		mitglieder.save(mitglied);

		idDatabase.put(userAccount.getId(), mitglied.getId());

		// muss später aktiviert werden, damit nicht jedes neue Mitglied sich sofort
		// anmelden kann
		bestaetigeMitglied(userAccount.getId());
	}
}