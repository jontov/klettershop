package kletterverein.verleih;

import org.springframework.data.util.Streamable;
import org.salespointframework.catalog.Catalog;
import java.util.List;

public interface VerleihKatalog extends Catalog<Item> {

    Streamable<Item> findByName(String name);

    List<Item> findByDescription(String description);

    List<Item> findByNameContainingIgnoreCase(String query);

    boolean existsByName(String name);

}
