package kletterverein.shop;

import org.salespointframework.inventory.UniqueInventory;
import org.springframework.data.domain.Sort;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Repository;

@Repository("shopInventar")
public interface ShopInventar extends UniqueInventory<UniqueShopInventarItem>{
      default Streamable<UniqueShopInventarItem> findSortedByMenge(boolean descending){
            if(descending){
                  return findAll(Sort.by(Sort.Direction.DESC, "quantity"));
            }
            return findAll(Sort.by(Sort.Direction.ASC, "quantity"));
      }
}
