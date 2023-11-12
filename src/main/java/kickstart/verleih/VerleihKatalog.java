package kickstart.verleih;

import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface VerleihKatalog extends CrudRepository<Item, Long> {

    List<Item> findByName(String name);
    List<Item> findByDescription(String description);
    List<Item> findByNameContainingIgnoreCase(String query);

}
