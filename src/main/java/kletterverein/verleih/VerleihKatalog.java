package kletterverein.verleih;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.util.Streamable;
import org.salespointframework.catalog.Catalog;
import java.util.List;

public interface VerleihKatalog extends Catalog<Item> {

    Streamable<Item> findByName(String name);

    List<Item> findByDescription(String description);

    List<Item> findByNameContainingIgnoreCase(String query);

    boolean existsByName(String name);

    Page<Item> findAll(Pageable pageable);

    Page<Item> findByNameContainingIgnoreCase(String name, Pageable pageable);

}
