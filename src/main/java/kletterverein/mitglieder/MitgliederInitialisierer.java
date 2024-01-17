package kletterverein.mitglieder;

import java.time.LocalDate;

import org.salespointframework.core.DataInitializer;
import org.salespointframework.useraccount.UserAccountManagement;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

/**
 * Initializes default user accounts and customers. The following are created:
 * <ul>
 * <li>An admin user named "boss".</li>
 * <li>The customers "hans", "dextermorgan", "earlhickey", "mclovinfogell"
 * backed by user accounts with the same
 * name.</li>
 * </ul>
 *
 * @author Oliver Gierke
 */
@Component
@Order(10)
class MitgliederInitialisierer implements DataInitializer {

	private final UserAccountManagement userAccountManagement;
	private final MitgliederManagement mitgliederManagement;
	private static final Logger LOG = LoggerFactory.getLogger(MitgliederInitialisierer.class);

	/**
	 * Creates a new {@link MitgliederInitialisierer} with the given
	 * {@link UserAccountManagement} and
	 * {@link MitgliederRepository}.
	 *
	 * @param userAccountManagement must not be {@literal null}.
	 * @param mitgliederManagement  must not be {@literal null}.
	 */
	MitgliederInitialisierer(UserAccountManagement userAccountManagement, MitgliederManagement mitgliederManagement) {
		Assert.notNull(userAccountManagement, "UserAccountManagement must not be null!");
		Assert.notNull(mitgliederManagement, "MitgliederManagement must not be null!");

		this.userAccountManagement = userAccountManagement;
		this.mitgliederManagement = mitgliederManagement;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see org.salespointframework.core.DataInitializer#initialize()
	 */
	@Override
	public void initialize() {

		// Skip creation if the database was already populated
		if (userAccountManagement.findByUsername("admin").isPresent()) {
			return;
		}

		LOG.info("Erzeuge dummy-Mitglieder");
		UnencryptedPassword password = UnencryptedPassword.of("123");

            //Dadurch können Admin etc. auf Profil und Warenkorb zugreifen
		mitgliederManagement.createCustomUser(new RegistrationForm("A.D.", "Admann", "adresse",//
                  LocalDate.of(2000, 1, 1), "admin@kletterverein.de", null), "admin", password,//
                  MitgliederManagement.ADMIN_Role, MitgliederManagement.MITGLIED_Role);
            mitgliederManagement.createCustomUser(new RegistrationForm("S.H.", "Shopmann", "adresse",//
                  LocalDate.of(2000, 1, 1), "shop@kletterverein.de", null), "shop", password,//
                  MitgliederManagement.SHOP_Role, MitgliederManagement.MITGLIED_Role);
            mitgliederManagement.createCustomUser(new RegistrationForm("G.R.", "Grupppmann", "adresse",//
                  LocalDate.of(2000, 1, 1), "gruppen@kletterverein.de", null), "gruppen", password,//
                  MitgliederManagement.GRUPPEN_Role, MitgliederManagement.MITGLIED_Role);
            mitgliederManagement.createCustomUser(new RegistrationForm("V.L.", "Verleihmann", "adresse",//
                  LocalDate.of(2000, 1, 1), "verleih@kletterverein.de", null), "verleih", password,//
                  MitgliederManagement.VERLEIHMANAGER_Role, MitgliederManagement.MITGLIED_Role);
            mitgliederManagement.createCustomUser(new RegistrationForm("P.S.", "Postmann", "adresse",//
                  LocalDate.of(2000, 1, 1), "post@kletterverein.de", null), "post", password,//
                  MitgliederManagement.POST_Role, MitgliederManagement.MITGLIED_Role);
            mitgliederManagement.createCustomUser(new RegistrationForm("E.A.", "Ehrenmann", "adresse",//
                  LocalDate.of(2000, 1, 1), "ehrenamt@kletterverein.de", null), "ehrenamt", password,//
                  MitgliederManagement.EHRENAMT_Role, MitgliederManagement.MITGLIED_Role);
		mitgliederManagement.createCustomUser(new RegistrationForm("M.M.", "Mitgliedmann", "adresse",//
				LocalDate.of(2000, 1, 1), "migliedman@kletterverein.de", null), "mitgliedmanager", password,//
			MitgliederManagement.MITGLIEDERMANAGER_Role, MitgliederManagement.MITGLIED_Role);

            //hier werden ein paar Dummy-Mitglieder erstellt
		mitgliederManagement.createMitglied(new RegistrationForm("Hans", "Meier", "Musterstrasse 1 01111 Dresden",
				LocalDate.of(2000, 1, 1), "muster@mail.com", "DE933445334453"));
		mitgliederManagement.createMitglied(new RegistrationForm("Malte", "Malteson", "Musterstrasse 2 01111 Dresden",
				LocalDate.of(2000, 4, 5), "muster3@mail.com", "DE933443434453"));
		mitgliederManagement.createMitglied(new RegistrationForm("Jochen", "Jürgeson", "Musterstrasse 3 01111 Dresden",
				LocalDate.of(2000, 11, 23), "muster34@mail.com", "123"));
		mitgliederManagement.createMitglied(new RegistrationForm("Ulrike", "Mehr", "Musterstrasse 4 01111 Dresden",
				LocalDate.of(2000, 10, 10), "muster43@mail.com", "123"));
		mitgliederManagement.createMitglied(new RegistrationForm("Hands", "Merier", "Musterstrasse 1 01111 Dresden",
				LocalDate.of(2000, 1, 1), "musteddr@mail.com", "DE933445334453"));
		mitgliederManagement.createMitglied(new RegistrationForm("Madlte", "Maltreson", "Musterstrasse 2 01111 Dresden",
				LocalDate.of(2000, 4, 5), "mustser3@mail.com", "DE933443434453"));
		mitgliederManagement.createMitglied(new RegistrationForm("Jocdhen", "Jürgreson", "Musterstrasse 3 01111 Dresden",
						LocalDate.of(2000, 11, 23), "musdter34@mail.com", "123"));
		mitgliederManagement.createMitglied(new RegistrationForm("Ulrdike", "Merhr", "Musterstrasse 4 01111 Dresden",
				LocalDate.of(2000, 10, 10), "musdter43@mail.com", "123"));
	}
}
