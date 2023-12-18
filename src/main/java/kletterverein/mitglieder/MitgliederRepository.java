package kletterverein.mitglieder;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Repository;

/**
 * A repository interface to manage {@link Mitglied} instances.
 *
 * @author Paul Henke
 * @author Oliver Gierke
 */

@Repository 
interface MitgliederRepository extends CrudRepository<Mitglied, Mitglied.MitgliedIdentifier> {

	/**
	 * Re-declared {@link CrudRepository#findAll()} to return a {@link Streamable}
	 * instead of {@link Iterable}.
	 */
	@Override
	Streamable<Mitglied> findAll();

	Optional<Mitglied> findByUserAccountUsername(String username);



}
