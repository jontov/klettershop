package kletterverein.shop;

import static org.salespointframework.core.Currencies.EURO;

import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.order.Cart;
import org.salespointframework.order.CartItem;
import org.salespointframework.order.Order;
import org.salespointframework.payment.DebitCard;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import kletterverein.mitglieder.Mitglied;
import kletterverein.mitglieder.MitgliederManagement;

/**
 * regelt alle Anfragen an ShopKatalog und ShopInventar,
 * damit es zu keiner Inkonsistenz kommt.
 * @since 1.3
 * @version 2.0
 */
@Service
@Transactional
public class ShopManagement {
      private final ShopKatalog shopKatalog;
      private final ShopInventar shopInventar;
      /**
       * wird benötigt, damit im Warenkorb die Iban des Mitglieds angezeigt werden kann
       */
      private final MitgliederManagement mitglieder;
      
      public ShopManagement(ShopKatalog shopKatalog, ShopInventar shopInventar, MitgliederManagement mitglieder){
            Assert.notNull(shopKatalog, "ShopKatalog must not be null!");
            Assert.notNull(shopInventar, "ShopInventar must not be null!");
            Assert.notNull(mitglieder, "MitgliederManagement darf nicht null sein!");
            this.shopKatalog = shopKatalog;
            this.shopInventar = shopInventar;
            this.mitglieder = mitglieder;
      }

      public UniqueShopInventarItem createProdukt(ShopFormular shopFormular){
            Produkt newProdukt = shopKatalog.save(new Produkt(Money.of(shopFormular.getPreis(), EURO),//
                  shopFormular.getTitel(), shopFormular.getBeschreibung(), shopFormular.getBild()));
            return shopInventar.save(new UniqueShopInventarItem(newProdukt, Quantity.of(shopFormular.getQuantity())));
      }

      public void deleteProdukt(ProductIdentifier productId){
            Assert.notNull(productId, "die ID des zu löschenden Produktes darf nicht Null sein");
            Optional<UniqueShopInventarItem> ergebnisInventar = shopInventar.findByProductIdentifier(productId);

            // XOR Operation, falls richtig, dann ist Item in Katalog aber nicht in Inventar oder andersherum
            if(ergebnisInventar.isPresent() ^ shopKatalog.findById(productId).isPresent()){
                  throw new IllegalStateException("Das Inventar und der Katalog sind nicht synchron");
            }
            // anhand von ergebnisInventar.isPresent() kann ermittelt werden,
            // ob produkt in beiden vorhanden ist oder ganicht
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
		  if(shopInventar.findByProduct(produkt).isPresent()){
				  shopInventar.
					  findByProduct(produkt).get().
					  decreaseQuantity(shopInventar.
						  findByProduct(produkt).
						  get().
						  getQuantity().
						  subtract(Quantity.of(formular.getQuantity())));
		  }
            }
      }

      /**
       * ruft die Funktion ShopKatalog.findSortedByMenge auf
       * @param descending falls true, dann wird das Produkt mit größter verfügbarer Menge zuerst angezeigt,
       * falls false, dann kommt das Produkt mit der geringsten Menge zuerst
       */
      public Streamable<UniqueShopInventarItem> findInInventorySortedByMenge(boolean descending){
            return shopInventar.findSortedByMenge(descending);
      }

      public Optional<Produkt> findProduktAusKatalog(ProductIdentifier id){
            return shopKatalog.findById(id);
      }

      /**
       * 
       * @param id ProdctIdentifier des gesuchten UniqueShopInventarItem
       * @return null, falls kein Item gefunden, sonst das UniqueShopInventarItem selber
       */
      public UniqueShopInventarItem findItemAusInventar(ProductIdentifier id){
            Optional<UniqueShopInventarItem> opt = shopInventar.findByProductIdentifier(id);
            if(opt.isPresent()){
                  return opt.get();
            }
            return null;
      }

      /**
       * überprüft, ob die Menge im Inventar ausreicht, um den Inhalt des Cart abzudecken
       * @param cart SalesPoint.Cart des Mitgliedes
       * @return empty List<String>, falls keine Probleme und genügend Menge vorhanden;
       * sonst einen String für jedes CartItem, wo die Menge nicht vom Inventar abgedeckt ist.
       * der String hat folgenden Aufbau: Name: (Menge in Cart) -> (Menge in Inventar)
       * somit darf die Menge des CartItems hoechstens so hoch sein, die die zweite Zahl
       */
      public List<String> validateAndGenerateString(Cart cart){
            Assert.notNull(cart, "cart darf nicht null sein");
            List<String> result = new LinkedList<>();
            Iterator<CartItem> iter = cart.iterator();
            while(iter.hasNext()){
                  CartItem cartItem = iter.next();
                  Optional<UniqueShopInventarItem> tmp = shopInventar.findByProduct(cartItem.getProduct());
                  if(tmp.isPresent()){
                        UniqueShopInventarItem item = tmp.get();
                        if(item.getQuantity().isLessThan(cartItem.getQuantity())){
                              result.add(item.getProduct().getName()+ ": ("+//
                                    cartItem.getQuantity()+") -> ("+item.getQuantity()+")\n");
                        }
                  }
            }
            return result;
      }

      public void increaseQuantity(UniqueShopInventarItem item, int anzahl){
            item.increaseQuantity(Quantity.of(anzahl));
      }

      public int getQuantity(Product product){
            Assert.notNull(product, "Product darf nicht null sein");
            Optional<UniqueShopInventarItem> optItem = shopInventar.findByProduct(product);
            if(optItem.isPresent()){
                  return optItem.get().getQuantity().getAmount().intValue();
            }
            return 0;
      }

      public Streamable<Produkt> findAllInKatalog(){
            return shopKatalog.findAll();
      }

      public String getIban(UserAccount userAccount){
            Assert.notNull(userAccount, "UserAccount darf nicht null sein!");
            Optional<Mitglied> optMitglied = mitglieder.findMitgliedByUserId(userAccount.getId());
            if(optMitglied.isPresent()){
                  String result = optMitglied.get().getIban();
                  return result == null ? "" : result;
            }
            return null;
      }

      public void setIban(UserAccount userAccount, String iban){
            Assert.notNull(userAccount, "UserAccount darf nicht null sein!");
            Assert.hasText(iban, "Iban darf nicht null oder leer sein!");
            Optional<Mitglied> optMitglied = mitglieder.findMitgliedByUserId(userAccount.getId());
            if(optMitglied.isPresent()){
                  optMitglied.get().setIban(iban);
            }
      }

      /**
       * generiert eine DebitCard mit den Infos eines Benutzers
       * @param userAccount userAccount, zu dem eine DebitCard erstellt werden soll
       * @return null, falls Iban des Nutzers leer; sonst eine DebitCard mit Iban als cardNumber
       */
      public DebitCard createDebitCardFromUser(UserAccount userAccount){
            Optional<Mitglied> optMitglied = mitglieder.findMitgliedByUserId(userAccount.getId());
            if(optMitglied.isPresent()){
                  Mitglied mitglied = optMitglied.get();
                  if(mitglied.getIban() != null && !mitglied.getIban().isBlank()){
                        return new DebitCard("Deutsche Bank", mitglied.getIban(), mitglied.getFullName(),//
                              mitglied.getAddress(), LocalDateTime.now().minusMinutes(1),//
                              LocalDateTime.now().plusMinutes(1), "aaaaaaaa",Money.of(Integer.MAX_VALUE, EURO));
                  }
            }
            return null;
      }

      /**
       * generiert aus SalesPoint Order eine Liste an
       * @link Bestellung
       * @param orders Orders, zu denen man eine Bestellung erhalten will
       * @return Liste von Bestellungen, dienen zur einfacheren Anzeige der Bestellungen im Shop
       */
      public List<Bestellung> generateBestellungen(Streamable<Order> orders){
            List<Bestellung> result = new LinkedList<>();
            orders.forEach(order->{
                  Optional<Mitglied> optMitglied = mitglieder.findMitgliedByUserId(order.getUserAccountIdentifier());
                  if(optMitglied.isPresent()){
                        result.add(new Bestellung(order, optMitglied.get().getFullName()));
                  }
            });
            return result;
      }
}
