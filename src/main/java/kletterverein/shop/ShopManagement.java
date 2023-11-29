package kletterverein.shop;

import static org.salespointframework.core.Currencies.EURO;

import java.util.Optional;

import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

@Service
@Transactional
public class ShopManagement {
      private final ShopKatalog shopKatalog;
      private final UniqueInventory<UniqueInventoryItem> shopInventar;
      
      public ShopManagement(ShopKatalog shopKatalog, UniqueInventory<UniqueInventoryItem> shopInventar) {
            Assert.notNull(shopKatalog, "ShopKatalog must not be null!");
            Assert.notNull(shopInventar, "ShopInventar must not be null!");
            this.shopKatalog = shopKatalog;
            this.shopInventar = shopInventar;
      }

      public void createProdukt(ShopFormular shopFormular){
            Produkt newProdukt = shopKatalog.save(new Produkt(Money.of(shopFormular.getPreis(), EURO), shopFormular.getTitel(), shopFormular.getBeschreibung(), shopFormular.getBild()));
            shopInventar.save(new UniqueInventoryItem(newProdukt, Quantity.of(shopFormular.getQuantity())));
      }

      public void deleteProdukt(ProductIdentifier productId){
            Assert.notNull(productId, "die ID des zu löschenden Produktes darf nicht Null sein");
            Optional<UniqueInventoryItem> ergebnisInventar = shopInventar.findByProductIdentifier(productId);

            // XOR Operation, falls richtig, dann ist Item in Katalog aber nicht in Inventar oder andersherum
            if(ergebnisInventar.isPresent() ^ shopKatalog.findById(productId).isPresent()){
                  throw new IllegalStateException("Das Inventar und der Katalog sind nicht synchron");
            }
            // anhand von ergebnisInventar.isPresent() kann ermittelt werden, ob produkt in beiden vorhanden ist oder ganicht
            if(ergebnisInventar.isPresent()){ 
                  shopInventar.delete(ergebnisInventar.get());
                  shopKatalog.deleteById(productId);
            }
      }

      public void changeProdukt(ProductIdentifier id, ShopFormular formular){
            Assert.notNull(id, "die ID des zu ändernden Produktes darf nicht Null sein");
            Assert.notNull(formular, "das ShopFormular darf nicht Null sein");

            Optional<Produkt> ergebnisKatalog = shopKatalog.findById(id);

            if(ergebnisKatalog.isPresent()){
                  Produkt produkt = ergebnisKatalog.get();

                  produkt.setName(formular.getTitel());
                  produkt.setPrice(Money.of(formular.getPreis(), EURO));
                  produkt.setBeschreibung(formular.getBeschreibung());
                  produkt.setBild(formular.getBild());
            }
      }

      public Streamable<UniqueInventoryItem> findAllInInventory(){
            return shopInventar.findAll();
      }

      public Optional<Produkt> findProduktAusKatalog(ProductIdentifier id){
            return shopKatalog.findById(id);
      }

      public Optional<UniqueInventoryItem> findItemAusInventar(ProductIdentifier id){
            return shopInventar.findByProductIdentifier(id);
      }
}
