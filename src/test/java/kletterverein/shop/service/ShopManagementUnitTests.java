package kletterverein.shop.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.when;
import static org.salespointframework.core.Currencies.EURO;

import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.javamoney.moneta.Money;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.payment.DebitCard;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.time.BusinessTime;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccount.UserAccountIdentifier;
import org.springframework.data.util.Streamable;
import kletterverein.shop.ShopKatalog;
import kletterverein.shop.ShopManagement;
import kletterverein.shop.UniqueShopInventarItem;
import kletterverein.mitglieder.Mitglied;
import kletterverein.mitglieder.MitgliederManagement;
import kletterverein.shop.Bestellung;
import kletterverein.shop.Produkt;
import kletterverein.shop.ShopFormular;
import kletterverein.shop.ShopInventar;

@ExtendWith(MockitoExtension.class)
class ShopManagementUnitTests {

      @Mock
      private ShopKatalog shopKatalog;
      @Mock
      private ShopInventar shopInventar;
      @Mock
      private MitgliederManagement mitgliederManagement;
      private UserAccount userAccount = Mockito.mock(UserAccount.class);
      @Mock
      private BusinessTime mockBusinessTime;

      @InjectMocks
      private ShopManagement management;

      private ShopFormular formular = new ShopFormular("titel", "beschreibung", "bild", 1, 1);
      private Produkt produkt = new Produkt(Money.of(1, EURO), "titel", "beschreibung", "bild");
      private Produkt produkt3 = new Produkt(Money.of(3, EURO), "titel3", "beschreibung3", "bild3");
      private UniqueShopInventarItem item = new UniqueShopInventarItem(produkt, Quantity.of(1));
      private UniqueShopInventarItem item3 = new UniqueShopInventarItem(produkt3, Quantity.of(3));
      private Mitglied mitglied = new Mitglied(userAccount, LocalDate.of(2000, 1, 1), "address");

      @Test
      void canCreateProdukt() {
            // da die Repositories gemockt wurden, muss man so die Anfragen abfangen
            // vorher ging es nicht, weil item und das im ShopManagement erzeugte Produkt in
            // .equals() == false waren
            when(shopKatalog.save(produkt)).thenReturn(produkt);
            when(shopInventar.save(item)).thenReturn(item);
            // Aufruf an ShopManagement
            UniqueShopInventarItem result = management.createProdukt(formular);
            // Assertion
            assertNotNull(result);
      }

      @Test
      void deleteProduktThrowsErrorWhenIdIsNull() {
            try {
                  management.deleteProdukt(null);
                  fail("productId darf nicht null sein");
            } catch (IllegalArgumentException e) {
                  assertEquals("die ID des zu löschenden Produktes darf nicht Null sein", e.getMessage());
            }
      }

      @Test
      void deleteProduktThrowsExceptionWhenInventarAndKatalogAreIllegalState() {
            when(shopInventar.findByProductIdentifier(produkt.getId())).thenReturn(Optional.of(item));
            when(shopKatalog.findById(produkt.getId())).thenReturn(Optional.empty());
            try {
                  management.deleteProdukt(produkt.getId());
                  fail("Inventar besitzt ein Item, welches kein Gegenstück in Katalog hat");
            } catch (IllegalStateException e) {
                  assertEquals("Das Inventar und der Katalog sind nicht synchron", e.getMessage());
            }
      }

      @Test
      void deleteProduktCanDelete() {
            when(shopInventar.findByProductIdentifier(produkt.getId())).thenReturn(Optional.of(item));
            when(shopKatalog.findById(produkt.getId())).thenReturn(Optional.of(produkt));
            assertAll(() -> management.deleteProdukt(produkt.getId()));
      }

      @Test
      void deleteProduktDoesntThrowsExceptionWhenItemDoesntExists() {
            when(shopInventar.findByProductIdentifier(produkt.getId())).thenReturn(Optional.empty());
            when(shopKatalog.findById(produkt.getId())).thenReturn(Optional.empty());
            assertAll(() -> management.deleteProdukt(produkt.getId()));
      }

      @Test
      void changeProduktThrowsExceptionWhenIdIsNull() {
            try {
                  management.changeProdukt(null, formular);
                  fail("productId darf nicht null sein");
            } catch (IllegalArgumentException e) {
                  assertEquals("die ID des zu ändernden Produktes darf nicht Null sein", e.getMessage());
            }
      }

      @Test
      void changeProduktThrowsExceptionWhenFormularIsNull() {
            try {
                  management.changeProdukt(produkt.getId(), null);
                  fail("shopFormular darf nicht null sein");
            } catch (IllegalArgumentException e) {
                  assertEquals("das ShopFormular darf nicht Null sein", e.getMessage());
            }
      }

      @Test
      void changeProduktCanActuallyChange() {
            ShopFormular newFormular = new ShopFormular("titel2", "beschreibung2", "bild2", 2, 2);
            when(shopKatalog.findById(produkt.getId())).thenReturn(Optional.of(produkt));
            management.changeProdukt(produkt.getId(), newFormular);
            assertEquals("titel2", produkt.getName());
            assertEquals("beschreibung2", produkt.getBeschreibung());
            assertEquals("bild2", produkt.getBild());
            assertEquals(Money.of(2, EURO), produkt.getPrice());
      }

      @Test
      void changeProduktDontThrowExceptionWhenProduktDoesntExists() {
            when(shopKatalog.findById(produkt.getId())).thenReturn(Optional.empty());
            assertAll(() -> management.changeProdukt(produkt.getId(), formular));
      }

      @Test
      void findInInventorySortedByMengeGivesCorrectOrder() {
            Streamable<UniqueShopInventarItem> result = Streamable.of(item3, item);
            when(shopInventar.findSortedByMenge(true)).thenReturn(result);
            assertEquals(result, management.findInInventorySortedByMenge(true));
      }

      @Test
      void findProduktAusKatalogGivesCorrectProdukt() {
            when(shopKatalog.findById(produkt.getId())).thenReturn(Optional.of(produkt));
            assertEquals(Optional.of(produkt), management.findProduktAusKatalog(produkt.getId()));
      }

      @Test
      void findItemAusInventarGivesCorrectItem() {
            when(shopInventar.findByProductIdentifier(produkt.getId())).thenReturn(Optional.of(item));
            assertEquals(item, management.findItemAusInventar(produkt.getId()));
      }

      @Test
      void findItemAusInventarGivesNullWhenItemDoesntExists() {
            when(shopInventar.findByProductIdentifier(produkt.getId())).thenReturn(Optional.empty());
            assertEquals(null, management.findItemAusInventar(produkt.getId()));
      }

      @Test
      void validateAndGenerateStringThrowsExceptionWhenCartIsNull() {
            try {
                  management.validateAndGenerateString(null);
                  fail("Cart darf nicht null sein");
            } catch (IllegalArgumentException e) {
                  assertEquals("cart darf nicht null sein", e.getMessage());
            }
      }

      @Test
      void validateAndGenerateStringGivesEmptyListWhenItemDoesntExists() {
            Cart cart = new Cart();
            cart.addOrUpdateItem(produkt, 1);
            when(shopInventar.findByProduct(produkt)).thenReturn(Optional.empty());
            assertTrue(management.validateAndGenerateString(cart).isEmpty());
      }

      @Test
      void validateAndGenerateStringGivesEmptyListWhenAllIsFine() {
            Cart cart = new Cart();
            cart.addOrUpdateItem(produkt, 1);
            when(shopInventar.findByProduct(produkt)).thenReturn(Optional.of(item));
            assertTrue(management.validateAndGenerateString(cart).isEmpty());
      }

      @Test
      void validateAndGenerateStringGivesCorrectList() {
            Cart cart = new Cart();
            cart.addOrUpdateItem(produkt, 1);
            cart.addOrUpdateItem(produkt3, 4);
            when(shopInventar.findByProduct(produkt)).thenReturn(Optional.of(item));
            when(shopInventar.findByProduct(produkt3)).thenReturn(Optional.of(item3));
            List<String> result = management.validateAndGenerateString(cart);
            assertEquals(1, result.size());
            assertEquals("titel3: (4) -> (3)\n", result.get(0));
      }

      @Test
      void increaseQuantityTest() {
            int quantityBefore = item.getQuantity().getAmount().intValue();
            management.increaseQuantity(item, 1);
            assertEquals(quantityBefore + 1, item.getQuantity().getAmount().intValue());
      }

      @Test
      void getQuantityThrowsExceptionWhenProduktIsNull() {
            try {
                  management.getQuantity(null);
                  fail("Product darf nicht null sein");
            } catch (IllegalArgumentException e) {
                  assertEquals("Product darf nicht null sein", e.getMessage());
            }
      }

      @Test
      void getQuantityGivesCorrectQuantity() {
            when(shopInventar.findByProduct(produkt)).thenReturn(Optional.of(item));
            assertEquals(item.getQuantity().getAmount().intValue(), management.getQuantity(produkt));
      }

      @Test
      void getQuantityReturnsZeroWhenItemDoesntExists() {
            when(shopInventar.findByProduct(produkt)).thenReturn(Optional.empty());
            assertEquals(0, management.getQuantity(produkt));
      }

      @Test
      void findAllInKatalogTest() {
            Streamable<Produkt> result = Streamable.of(produkt, produkt3);
            when(shopKatalog.findAll()).thenReturn(result);
            assertEquals(result, management.findAllInKatalog());
      }

      @Test
      void getIbanThrowsExceptionWhenUserAccountIsNull() {
            try {
                  management.getIban(null);
                  fail("UserAccount darf nicht null sein");
            } catch (IllegalArgumentException e) {
                  assertEquals("UserAccount darf nicht null sein!", e.getMessage());
            }
      }

      @Test
      void getIbanReturnsNullWhenMitgliedDoesntExists() {
            when(mitgliederManagement.findMitgliedByUserId(userAccount.getId())).thenReturn(Optional.empty());
            assertEquals(null, management.getIban(userAccount));
      }

      @Test
      void getIbanReturnsEmptyStringIfUserHasNoIban() {
            when(mitgliederManagement.findMitgliedByUserId(userAccount.getId())).thenReturn(Optional.of(mitglied));
            assertEquals("", management.getIban(userAccount));
      }

      @Test
      void getIbanReturnsCorrectIban() {
            mitglied.setIban("iban");
            when(mitgliederManagement.findMitgliedByUserId(userAccount.getId())).thenReturn(Optional.of(mitglied));
            assertEquals("iban", management.getIban(userAccount));
      }

      @Test
      void setIbanThrowsExceptionIfIbanIsEmpty() {
            try {
                  management.setIban(userAccount, "");
                  fail("Iban darf nicht leer sein");
            } catch (IllegalArgumentException e) {
                  assertEquals("Iban darf nicht null oder leer sein!", e.getMessage());
            }
      }

      @Test
      void seIbanDoesntThrowsExceptionWhenMitgliedDoesntExists() {
            when(mitgliederManagement.findMitgliedByUserId(userAccount.getId())).thenReturn(Optional.empty());
            assertAll(() -> management.getIban(userAccount));
      }

      @Test
      void setIbanActuallyChangesIban() {
            when(mitgliederManagement.findMitgliedByUserId(userAccount.getId())).thenReturn(Optional.of(mitglied));
            management.setIban(userAccount, "newIban");
            assertEquals("newIban", mitglied.getIban());
      }

      @Test
      void createDebitCardFromUserReturnsNullWhenMitgliedDoesntExists() {
            when(mitgliederManagement.findMitgliedByUserId(userAccount.getId())).thenReturn(Optional.empty());
            assertEquals(null, management.createDebitCardFromUser(userAccount));
      }

      @Test
      void createDebitCardFromUserReturnsCorrectDebitCard() {
            mitglied = new Mitglied(userAccount, LocalDate.of(2000, 1, 1), "address", "iban");
            when(userAccount.getFirstname()).thenReturn("firstName");
            when(userAccount.getLastname()).thenReturn("lastName");
            when(mitgliederManagement.findMitgliedByUserId(userAccount.getId())).thenReturn(Optional.of(mitglied));
            DebitCard result = management.createDebitCardFromUser(userAccount);
            assertEquals(mitglied.getIban(), result.getCardNumber());
            assertEquals(mitglied.getFullName(), result.getNameOnCard());
            assertEquals("Deutsche Bank", result.getCardAssociationName());
            assertEquals(mitglied.getAddress(), result.getBillingAddress());
      }

      @Test
      void createDebitCardFromUserReturnsNullWhenIbanIsBlank() {
            mitglied = new Mitglied(userAccount, LocalDate.of(2000, 1, 1), "address", "     ");
            when(mitgliederManagement.findMitgliedByUserId(userAccount.getId())).thenReturn(Optional.of(mitglied));
            assertEquals(null, management.createDebitCardFromUser(userAccount));
      }

      @Test
      void generateBestellungenReturnsCorrectList() {
            BusinessTime mockBusinessTime = Mockito.mock(BusinessTime.class);
            LocalDateTime testTime = LocalDateTime.of(2022, 1, 1, 0, 0);
            when(mockBusinessTime.getTime()).thenReturn(testTime);
            ReflectionTestUtils.setField(management, "businessTime", mockBusinessTime);
            mitglied = new Mitglied(userAccount, LocalDate.of(2000, 1, 1), "address", "iban");
            UserAccountIdentifier id = Mockito.mock(UserAccountIdentifier.class);
            when(userAccount.getId()).thenReturn(id);
            when(userAccount.getFirstname()).thenReturn("firstName");
            when(userAccount.getLastname()).thenReturn("lastName");

            DebitCard payment = new DebitCard("Deutsche Bank", mitglied.getIban(), mitglied.getFullName(),
                        mitglied.getAddress(), //
                        LocalDateTime.now().minusMinutes(1), LocalDateTime.now().plusMinutes(1), "aaaaaaaa", //
                        Money.of(Integer.MAX_VALUE, EURO));

            Cart cart = new Cart();
            cart.addOrUpdateItem(produkt, 1);
            Order order = cart.createOrderFor(userAccount.getId());
            order.setPaymentMethod(payment);
            when(mitgliederManagement.findMitgliedByUserId(userAccount.getId())).thenReturn(Optional.of(mitglied));

       
            List<Bestellung> result = management.generateBestellungen(Streamable.of(order));
            assertEquals(1, result.size());
            Bestellung bestellung = new Bestellung(order, mitglied.getFullName(), mockBusinessTime);

            assertEquals(bestellung, result.get(0));
      }
}