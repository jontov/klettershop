package kletterverein.verleihcatalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import kletterverein.verleih.Item;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.salespointframework.useraccount.UserAccount;
import kletterverein.verleih.Ausleihe;

public class AusleiheTests {

        private Item sampleItem = new Item("name", "description", "image", 1);

        @Test
        void constructorTest() {
                Ausleihe sampleAusleihe = new Ausleihe(LocalDateTime.of(2023, 1, 1, 1, 0, 0),
                                LocalDateTime.of(2023, 1, 1, 1, 1, 0), sampleItem, 2, 14);
                assertEquals(sampleItem, sampleAusleihe.getItem());
                assertEquals(2, sampleAusleihe.getQuantity());
                assertEquals(LocalDateTime.of(2023, 1, 1, 1, 0, 0), sampleAusleihe.getAusleihDatum());
        }

        @Test
        void availableQuantityTest() {
                assertThrows(IllegalArgumentException.class, () -> new Ausleihe(LocalDateTime.of(2023, 1, 1, 1, 0, 0),
                                LocalDateTime.of(2023, 1, 1, 1, 1, 0), sampleItem, -1, 14),
                                "Quantity cannot be negative");
        }

        @Test
        void ausleihDatumTest() {
                assertThrows(IllegalArgumentException.class,
                                () -> new Ausleihe(null, LocalDateTime.of(2023, 1, 1, 1, 1, 0), sampleItem, 1, 14),
                                "ausleihDatum cannot be null");
        }

        @Test
        void itemNullTest() {
                assertThrows(IllegalArgumentException.class,
                                () -> new Ausleihe(LocalDateTime.of(2023, 1, 1, 1, 0, 0),
                                                LocalDateTime.of(2023, 1, 1, 1, 1, 0), null,
                                                1, 14),
                                "item cannot be null");
        }

        @Test
        void getItemTest() {
                Ausleihe sampleAusleihe = new Ausleihe(LocalDateTime.of(2023, 1, 1, 1, 0, 0),
                                LocalDateTime.of(2023, 1, 1, 1, 1, 0), sampleItem, 2, 14);
                assertEquals(sampleItem, sampleAusleihe.getItem());
        }

        @Test
        void getQuantityTest() {
                Ausleihe sampleAusleihe = new Ausleihe(LocalDateTime.of(2023, 1, 1, 1, 0, 0),
                                LocalDateTime.of(2023, 1, 1, 1, 1, 0), sampleItem, 2, 14);
                assertEquals(2, sampleAusleihe.getQuantity());
        }

        @Test
        void getAusleihDatumTest() {
                Ausleihe sampleAusleihe = new Ausleihe(LocalDateTime.of(2023, 1, 1, 1, 0, 0),
                                LocalDateTime.of(2023, 1, 1, 1, 1, 0), sampleItem, 2, 14);
                assertEquals(LocalDateTime.of(2023, 1, 1, 1, 0, 0), sampleAusleihe.getAusleihDatum());
        }

        @Test
        void getRueckgabeDatumTest() {
                Ausleihe sampleAusleihe = new Ausleihe(LocalDateTime.of(2023, 1, 1, 1, 0, 0),
                                LocalDateTime.of(2023, 1, 1, 1, 1, 0), sampleItem, 2, 14);
                assertEquals(LocalDateTime.of(2023, 1, 1, 1, 1, 0), sampleAusleihe.getRueckgabeDatum());
        }

        @Test
        void setItemTest() {
                Ausleihe sampleAusleihe = new Ausleihe(LocalDateTime.of(2023, 1, 1, 1, 0, 0),
                                LocalDateTime.of(2023, 1, 1, 1, 1, 0), sampleItem, 2, 14);
                Item sampleItem2 = new Item("name2", "description2", "image2", 2);
                sampleAusleihe.setItem(sampleItem2);
                assertEquals(sampleItem2, sampleAusleihe.getItem());
        }

        @Test
        void setQuantityTest() {
                Ausleihe sampleAusleihe = new Ausleihe(LocalDateTime.of(2023, 1, 1, 1, 0, 0),
                                LocalDateTime.of(2023, 1, 1, 1, 1, 0), sampleItem, 2, 14);
                sampleAusleihe.setQuantity(3);
                assertEquals(3, sampleAusleihe.getQuantity());
        }

        @Test
        void setAusleihDatumTest() {
                Ausleihe sampleAusleihe = new Ausleihe(LocalDateTime.of(2023, 1, 1, 1, 0, 0),
                                LocalDateTime.of(2023, 1, 1, 1, 1, 0), sampleItem, 2, 14);
                sampleAusleihe.setAusleihDatum(LocalDateTime.of(2023, 1, 1, 1, 2, 0));
                assertEquals(LocalDateTime.of(2023, 1, 1, 1, 2, 0), sampleAusleihe.getAusleihDatum());
        }

        @Test
        void setRueckgabeDatumTest() {
                Ausleihe sampleAusleihe = new Ausleihe(LocalDateTime.of(2023, 1, 1, 1, 0, 0),
                                LocalDateTime.of(2023, 1, 1, 1, 1, 0), sampleItem, 2, 14);
                sampleAusleihe.setRueckgabeDatum(LocalDateTime.of(2023, 1, 1, 1, 2, 0));
                assertEquals(LocalDateTime.of(2023, 1, 1, 1, 2, 0), sampleAusleihe.getRueckgabeDatum());
        }

        @Test
        void getIdTest() {
                Ausleihe sampleAusleihe = new Ausleihe(LocalDateTime.of(2023, 1, 1, 1, 0, 0),
                                LocalDateTime.of(2023, 1, 1, 1, 1, 0), sampleItem, 2, 14);
                sampleAusleihe.setId(123L);
                assertEquals(123L, sampleAusleihe.getId(), "The getId method should return the correct ID.");
        }

        @Test
        void setIdTest() {
                Ausleihe sampleAusleihe = new Ausleihe(LocalDateTime.of(2023, 1, 1, 1, 0, 0),
                                LocalDateTime.of(2023, 1, 1, 1, 1, 0), sampleItem, 2, 14);
                sampleAusleihe.setId(456L);
                assertEquals(456L, sampleAusleihe.getId(), "The setId method should correctly set the ID.");
        }

        @Test
        void getUserAccountTest() {

                UserAccount mockUserAccount = Mockito.mock(UserAccount.class);
                Item sampleItem = new Item("name", "description", "image", 1);
                Ausleihe sampleAusleihe = new Ausleihe(LocalDateTime.of(2023, 1, 1, 1, 0, 0),
                                LocalDateTime.of(2023, 1, 1, 1, 1, 0), sampleItem, 2, 14);
                sampleAusleihe.setUserAccount(mockUserAccount);
                assertEquals(mockUserAccount, sampleAusleihe.getUserAccount(),
                                "The getUserAccount method should return the mocked UserAccount.");
        }

        // teste getspätestesRückgabedatum

        @Test
        void getSpaetestesRueckgabeDatumTest() {
                Ausleihe sampleAusleihe = new Ausleihe(LocalDateTime.of(2023, 1, 1, 1, 0, 0),
                                LocalDateTime.of(2023, 1, 1, 1, 1, 0), sampleItem, 2, 14);
                assertEquals(LocalDateTime.of(2023, 1, 15, 1, 0, 0), sampleAusleihe.getSpaetestesRueckgabeDatum());
        }

}
