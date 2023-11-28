package kickstart.verleih;

import org.salespointframework.catalog.Product.ProductIdentifier;
import org.springframework.data.repository.CrudRepository;
import java.util.List;


public interface Verleihhistorie extends CrudRepository<Ausleihe, Item>{
	List<Ausleihe> findAusleiheByItemWithinIgnoreCase(String query);

}
