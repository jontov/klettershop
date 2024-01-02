package kletterverein.mitglieder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import kletterverein.mitglieder.Mitglied;
import kletterverein.mitglieder.Mitglied.MitgliedIdentifier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.salespointframework.useraccount.UserAccount;

import java.time.LocalDate;

public class MitgliedTests {

    private Mitglied mitglied;

    @Mock
    private UserAccount userAccount;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        mitglied = new Mitglied(userAccount, LocalDate.of(1990, 1, 1), "Musteradresse", "DE1234567890");
    }

    @Test
    public void constructorTest() {
        assertNotNull(mitglied);
        assertEquals("Musteradresse", mitglied.getAddress());
        assertEquals("DE1234567890", mitglied.getIban());
        assertEquals(LocalDate.of(1990, 1, 1), mitglied.getDateOfBirth());
        assertEquals(Mitgliedsstatus.UNBESTAETIGT, mitglied.getMitgliedsstatus());
        assertEquals(userAccount, mitglied.getUserAccount());
    }

    @Test
    public void constructorohneIbanTest() {
        Mitglied mitgliedWithoutIban = new Mitglied(userAccount, LocalDate.of(1990, 1, 1), "Musteradresse");

        assertNotNull(mitgliedWithoutIban);
        assertEquals("Musteradresse", mitgliedWithoutIban.getAddress());
        assertNull(mitgliedWithoutIban.getIban());
        assertEquals(LocalDate.of(1990, 1, 1), mitgliedWithoutIban.getDateOfBirth());
        assertEquals(Mitgliedsstatus.UNBESTAETIGT, mitgliedWithoutIban.getMitgliedsstatus());
        assertEquals(userAccount, mitgliedWithoutIban.getUserAccount());
    }

    @Test
    public void testSetIban() {
        mitglied.setIban("DE9876543210");
        assertEquals("DE9876543210", mitglied.getIban());
    }

    @Test
    public void getIbanTest() {
        assertEquals("DE1234567890", mitglied.getIban());
    }

    @Test
    public void getAddressTest() {
        assertEquals("Musteradresse", mitglied.getAddress());
    }

    @Test
    public void setAddressTest() {
        mitglied.setAddress("Musteradresse2");
        assertEquals("Musteradresse2", mitglied.getAddress());
    }

    @Test
    public void getMitgliedsstatusTest() {
        assertEquals(Mitgliedsstatus.UNBESTAETIGT, mitglied.getMitgliedsstatus());
    }

    @Test
    public void setMitgliedsstatusTest() {
        mitglied.setMitgliedsstatus(Mitgliedsstatus.BESTAETIGT);
        assertEquals(Mitgliedsstatus.BESTAETIGT, mitglied.getMitgliedsstatus());
    }

    @Test
    public void getDateOfBirthTest() {
        assertEquals(LocalDate.of(1990, 1, 1), mitglied.getDateOfBirth());
    }

    public void setDateOfBirthTest() {
        mitglied.setDateOfBirth(LocalDate.of(1991, 1, 1));
        assertEquals(LocalDate.of(1991, 1, 1), mitglied.getDateOfBirth());
    }

    @Test
    public void getIdTest() {
        assertNotNull(mitglied.getId());
    }

    @Test
    public void getUserAccountTest() {
        assertEquals(userAccount, mitglied.getUserAccount());
    }

    @Test
    public void getFullNameTest() {
        UserAccount mockUserAccount = Mockito.mock(UserAccount.class);
        Mockito.when(mockUserAccount.getFirstname()).thenReturn("Max");
        Mockito.when(mockUserAccount.getLastname()).thenReturn("Mustermann");
        Mitglied mitglied = new Mitglied(mockUserAccount, LocalDate.of(1990, 1, 1), "Musteradresse", "DE1234567890");
        assertEquals("Max Mustermann", mitglied.getFullName());
    }

    @Test
    public void getUserNameTest() {
        UserAccount mockUserAccount = Mockito.mock(UserAccount.class);
        Mockito.when(mockUserAccount.getUsername()).thenReturn("Max");
        Mitglied mitglied = new Mitglied(mockUserAccount, LocalDate.of(1990, 1, 1), "Musteradresse", "DE1234567890");
        assertEquals("Max", mitglied.getUsername());
    }

    @Test
    public void testHashCode() {
        Mitglied.MitgliedIdentifier identifier1 = new Mitglied.MitgliedIdentifier();
        Mitglied.MitgliedIdentifier identifier2 = new Mitglied.MitgliedIdentifier();
        assertNotEquals(identifier1.hashCode(), identifier2.hashCode());
        assertEquals(identifier1.hashCode(), identifier1.hashCode());
    }

    @Test
    public void testConstructorWithNullUserAccount() {
        assertThrows(IllegalArgumentException.class,
                () -> new Mitglied(null, LocalDate.of(1990, 1, 1), "Musteradresse", "DE1234567890"));
    }

    @Test
    public void testConstructorWithInvalidDateOfBirth() {
        assertThrows(IllegalArgumentException.class,
                () -> new Mitglied(userAccount, LocalDate.of(1800, 1, 1), "Musteradresse", "DE1234567890"));
        assertThrows(IllegalArgumentException.class,
                () -> new Mitglied(userAccount, null, "Musteradresse", "DE1234567890"));
        assertThrows(IllegalArgumentException.class,
                () -> new Mitglied(userAccount, LocalDate.of(2100, 1, 1), "Musteradresse", "DE1234567890"));
    }

    @Test
    public void testConstructorWithNullAddress() {
        assertThrows(IllegalArgumentException.class,
                () -> new Mitglied(userAccount, LocalDate.of(1990, 1, 1), null, "DE1234567890"));
    }

    @Test
    public void testEqualsWithUnequalObjects() {
    MitgliedIdentifier obj1 = new MitgliedIdentifier();
    MitgliedIdentifier obj2 = new MitgliedIdentifier();
    
    assertEquals(false, obj1.equals(obj2));
}

}
