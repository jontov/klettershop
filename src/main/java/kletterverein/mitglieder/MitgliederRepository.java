package kletterverein.mitglieder;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;
import org.salespointframework.useraccount.UserAccount.UserAccountIdentifier;

/**
 * A repository interface to manage {@link Mitglied} instances.
 *
 * @author Paul Henke
 * @author Oliver Gierke
 */
interface MitgliederRepository extends CrudRepository<Mitglied, UserAccountIdentifier> {

	/**
	 * Re-declared {@link CrudRepository#findAll()} to return a {@link Streamable} instead of {@link Iterable}.
	 */
	@Override
	Streamable<Mitglied> findAll();



}
