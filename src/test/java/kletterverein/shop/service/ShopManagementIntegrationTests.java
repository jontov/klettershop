package kletterverein.shop.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.fail;
import static org.salespointframework.core.Currencies.EURO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.catalog.Product;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.payment.Cash;
import org.salespointframework.payment.DebitCard;
import org.salespointframework.quantity.Quantity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.util.Streamable;

import kletterverein.AbstractIntegrationTests;
import kletterverein.mitglieder.Mitglied;
import kletterverein.mitglieder.MitgliederManagement;
import kletterverein.mitglieder.RegistrationForm;
import kletterverein.shop.Bestellung;
import kletterverein.shop.Produkt;
import kletterverein.shop.ShopFormular;
import kletterverein.shop.ShopInventar;
import kletterverein.shop.ShopKatalog;
import kletterverein.shop.ShopManagement;
import kletterverein.shop.UniqueShopInventarItem;

@SpringBootTest
class ShopManagementIntegrationTests extends AbstractIntegrationTests{
      @Autowired
      private ShopKatalog shopKatalog;
      @Autowired
      private ShopInventar shopInventar;
      @Autowired
      private MitgliederManagement mitgliederManagement;
      @Autowired
      private ShopManagement shopManagement;
      private Produkt produkt;
      private UniqueShopInventarItem item;
      private Mitglied mitglied;

      @BeforeAll
      void setUp(){
            Produkt produkt1 = shopKatalog.save(new Produkt(Money.of(10, EURO), "10", "10", "10"));
            shopInventar.save(new UniqueShopInventarItem(produkt1, Quantity.of(10)));
            
            Produkt produkt2 = shopKatalog.save(new Produkt(Money.of(20, EURO), "20", "20", "20"));
            shopInventar.save(new UniqueShopInventarItem(produkt2, Quantity.of(20)));

            Produkt produkt3 = shopKatalog.save(new Produkt(Money.of(30, EURO), "30", "30", "30"));
            shopInventar.save(new UniqueShopInventarItem(produkt3, Quantity.of(30)));
            
            Produkt produkt4 = shopKatalog.save(new Produkt(Money.of(40, EURO), "40", "40", "40"));
            shopInventar.save(new UniqueShopInventarItem(produkt4, Quantity.of(40)));

            if(mitglied == null || !mitglied.getFullName().equals("firstName lastName")){
                  mitgliederManagement.createMitglied(new RegistrationForm("firstName", "lastName", "addresse",//
                        LocalDate.of(2000, 2, 2), "testEmail", "iban"));
                  mitgliederManagement.findAll().forEach(member ->{
                        if(member.getFullName().equals("firstName lastName")){
                              mitglied = member;
                        }
                  });
            }
      }

      @BeforeEach
      void getAvailableVariables(){
            if(shopKatalog.count() < 3) {
                  setUp();
            }
            produkt = shopKatalog.findAll().iterator().next();
            Optional<UniqueShopInventarItem> optItem = shopInventar.findByProduct(produkt);
            if(optItem.isPresent()){
                  item = optItem.get();
            } else{
                  throw new IllegalStateException();
            }
      }

      @Test
      void createProduktTest(){
            ShopFormular shopFormular = new ShopFormular("titel", "beschreibung", "bild", 1, 1);

            long sizeInventarBefore = shopInventar.count();
            long sizeKatalogBefore = shopKatalog.count();

            UniqueShopInventarItem newInventarItem = shopManagement.createProdukt(shopFormular);
            if(!(newInventarItem.getProduct() instanceof Produkt)){
                  fail("newInventarItem.product ist nicht vom Typ Produkt");
            }
            Produkt newProdukt = (Produkt) newInventarItem.getProduct();
            
            assertEquals(shopFormular.getTitel(), newProdukt.getName());
            assertEquals(shopFormular.getBeschreibung(), newProdukt.getBeschreibung());
            assertEquals(shopFormular.getBild(), newProdukt.getBild());
            assertEquals(shopFormular.getPreis().doubleValue(), newProdukt.getPrice().getNumber().doubleValue());
            assertEquals(shopFormular.getQuantity(), newInventarItem.getQuantity().getAmount().intValue());
            assertEquals(sizeInventarBefore+1, shopInventar.count());
            assertEquals(sizeKatalogBefore+1, shopKatalog.count());
      }

      @Test
      void deleteProduktTest(){
            long sizeInventarBefore = shopInventar.count();
            long sizeKatalogBefore = shopKatalog.count();

            shopManagement.deleteProdukt(produkt.getId());

            assertFalse(shopKatalog.findById(produkt.getId()).isPresent());
            assertFalse(shopInventar.findByProduct(produkt).isPresent());
            assertEquals(sizeInventarBefore-1, shopInventar.count());
            assertEquals(sizeKatalogBefore-1, shopKatalog.count());
      }

      @Test
      void changeProduktTest(){
            ShopFormular shopFormular = new ShopFormular("titel2", "beschreibung2", "bild2", 2, 2);
            long sizeInventarBefore = shopInventar.count();
            long sizeKatalogBefore = shopKatalog.count();

            shopManagement.changeProdukt(produkt.getId(), shopFormular);

            produkt = shopKatalog.findById(produkt.getId()).get();

            assertEquals(shopFormular.getTitel(), produkt.getName());
            assertEquals(shopFormular.getBeschreibung(), produkt.getBeschreibung());
            assertEquals(shopFormular.getBild(), produkt.getBild());
            assertEquals(shopFormular.getPreis().doubleValue(), produkt.getPrice().getNumber().doubleValue());
            assertEquals(sizeInventarBefore, shopInventar.count());
            assertEquals(sizeKatalogBefore, shopKatalog.count());
      }

      @Test
      void findInInventorySortedByMengeTest(){
            assertEquals(shopInventar.findSortedByMenge(false).toList(),//
                  shopManagement.findInInventorySortedByMenge(false).toList());
            assertEquals(shopInventar.findSortedByMenge(true).toList(), //
                  shopManagement.findInInventorySortedByMenge(true).toList());
      }

      @Test
      void findProduktAusKatalogTest(){
            Optional<Produkt> optProdukt = shopManagement.findProduktAusKatalog(produkt.getId());
            if(optProdukt.isPresent()){
                  assertEquals(produkt, optProdukt.get());
            } else{
                  fail("das Produkt wurde nicht gefunden");
            }
      }

      @Test
      void findItemAusInventarTest(){
            UniqueShopInventarItem found = shopManagement.findItemAusInventar(item.getProduct().getId());
            if(found != null){
                  assertEquals(item, found);
            } else{
                  fail("das Produkt wurde nicht gefunden");
            }
      }

      @Test
      void validateAndGenerateStringTest(){
            Cart cart = new Cart();
            List<UniqueShopInventarItem> itemList = shopInventar.findAll().toList();
            UniqueShopInventarItem item2 = itemList.get(1);
            Product produkt2 = item2.getProduct();

            UniqueShopInventarItem item3 = itemList.get(2);
            Product produkt3 = item3.getProduct();
            
            cart.addOrUpdateItem(produkt, item.getQuantity().getAmount().intValue()+1);
            cart.addOrUpdateItem(produkt2, item2.getQuantity().getAmount().intValue());
            cart.addOrUpdateItem(produkt3, item3.getQuantity().getAmount().intValue()+3);

            List<String> result = shopManagement.validateAndGenerateString(cart);
            assertEquals(2, result.size());
            assertEquals(produkt.getName()+": ("+(item.getQuantity().getAmount().intValue()+1)+") -> ("+item.getQuantity().getAmount().intValue()+")\n", result.get(0));
            assertEquals(produkt3.getName()+": ("+(item3.getQuantity().getAmount().intValue()+3)+") -> ("+item3.getQuantity().getAmount().intValue()+")\n", result.get(1));     
      }

      @Test
      void increaseQuantityTest(){
            Quantity quantityBefore = item.getQuantity();

            shopManagement.increaseQuantity(item, 3);
            assertEquals(quantityBefore.add(Quantity.of(3)), item.getQuantity());
      }

      @Test
      void getQuantityTest(){
            assertEquals(item.getQuantity().getAmount().intValue(), shopManagement.getQuantity(item.getProduct()));
            assertEquals(0, shopManagement.getQuantity(new Product("newName", Money.of(41, EURO))));
      }

      @Test
      void findAllInKatalogTest(){
            assertEquals(shopKatalog.findAll().toList(), shopManagement.findAllInKatalog().toList());
      }

      @Test
      void getIbanTest(){
            assertEquals(mitglied.getIban(), shopManagement.getIban(mitglied.getUserAccount()));
      }

      @Test
      void setIbanTest(){
            shopManagement.setIban(mitglied.getUserAccount(), "newIban");
            Optional<Mitglied> optMitglied = mitgliederManagement.findById(mitglied.getId());
            if(optMitglied.isEmpty()){
                  fail("das Mitglied müsste existieren");
            }
            assertEquals("newIban", optMitglied.get().getIban());
      }

      @Test
      void createDebitCardFromUserTest(){
            if(mitglied.getIban().isEmpty()){
                  fail("das Mitglied braucht eine Iban");
            }
            DebitCard card = shopManagement.createDebitCardFromUser(mitglied.getUserAccount());
            assertEquals(mitglied.getFullName(), card.getNameOnCard());
            assertEquals(mitglied.getAddress(), card.getBillingAddress());
            assertEquals(mitglied.getIban(), card.getCardNumber());

            Mitglied ohneIban = mitgliederManagement.findAll().iterator().next();
            mitgliederManagement.createMitglied(new RegistrationForm("newFirstName", "newLastName", "newAdress", LocalDate.of(2000, 12, 31), "newestEmail", null));
            Iterator<Mitglied> iter = mitgliederManagement.findAll().iterator();
            while(iter.hasNext()){
                  Mitglied tmp = iter.next();
                  if(tmp.getIban() == null){
                        ohneIban = tmp;
                        break;
                  }
            }
            DebitCard otherCard = shopManagement.createDebitCardFromUser(ohneIban.getUserAccount());
            assertEquals(null, otherCard);
      }

      @Test
      void generateBestellungenTest(){
            Mitglied mitglied2 = mitgliederManagement.findAll().iterator().next();
            Cart cart = new Cart();
            DebitCard debitCard = new DebitCard("Test Bank", "iban", "nameOfOwner", "adressOfOwner",//
                  LocalDateTime.now().minusMinutes(1), LocalDateTime.now().plusMinutes(1), "verification",//
                  Money.parse("EUR 1000000"));
            cart.addOrUpdateItem(produkt, item.getQuantity().getAmount().intValue()-1);
            Order order1 = cart.createOrderFor(mitglied.getUserAccount().getId());
            order1.setPaymentMethod(debitCard);
            cart.addOrUpdateItem(produkt, 1);
            Order order2 = cart.createOrderFor(mitglied2.getUserAccount().getId());
            order2.setPaymentMethod(Cash.CASH);
            List<Bestellung> result = shopManagement.generateBestellungen(Streamable.of(order1, order2));
            assertEquals(2, result.size());
            Bestellung tmp1 = result.get(0);
            Bestellung tmp2 = result.get(1);
            assertEquals(order1.getTotal(), tmp1.getAmount());
            assertEquals(order1.getDateCreated(), tmp1.getLocalDateTime());
            assertEquals("IBAN: iban - nameOfOwner", tmp1.getPayMethod());
            assertEquals(mitglied.getFullName(), tmp1.getUserName());
            assertEquals(order2.getTotal(), tmp2.getAmount());
            assertEquals(order2.getDateCreated(), tmp2.getLocalDateTime());
            assertEquals("Bar", tmp2.getPayMethod());
            assertEquals(mitglied2.getFullName(), tmp2.getUserName());
      }
}