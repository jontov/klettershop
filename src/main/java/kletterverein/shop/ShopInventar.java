package kletterverein.shop;

import org.salespointframework.inventory.UniqueInventory;
import org.springframework.data.domain.Sort;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Repository;

/**
 * ist ein UniqueInventory, welches zusaetzlich nach der Menge eines
 * @link UniqueShopInventarItem suchen kann
 * Durch diese Klasse und durch 
 * @link UniqueShopInventarItem sind die Inventare des Shops und des Verleihs nicht mehr vermischt
 * @since 1.4
 */
@Repository
public interface ShopInventar extends UniqueInventory<UniqueShopInventarItem>{
      default Streamable<UniqueShopInventarItem> findSortedByMenge(boolean descending){
            if(descending){
                  return findAll(Sort.by(Sort.Direction.DESC, "quantity"));
            }
            return findAll(Sort.by(Sort.Direction.ASC, "quantity"));
      }
}
