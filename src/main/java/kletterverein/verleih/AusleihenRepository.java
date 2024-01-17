
package kletterverein.verleih;

import java.time.LocalDateTime;
import java.util.List;

import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.repository.CrudRepository;

public interface AusleihenRepository extends CrudRepository<Ausleihe, Long> {

    Ausleihe findByAusleihDatum(LocalDateTime ausleihDatum);

    Ausleihe findByRueckgabeDatum(LocalDateTime rueckgabeDatum);

    List<Ausleihe> findAll();

    List<Ausleihe> findByUserAccount(UserAccount userAccount);

    List<Ausleihe> findByUserAccountAndAusleihDatum(UserAccount userAccount, LocalDateTime ausleihDatum);

    List<Ausleihe> findByItemAndRueckgabeDatumIsNull(Item item);

}
