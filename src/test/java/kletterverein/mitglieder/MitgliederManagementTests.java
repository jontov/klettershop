package kletterverein.mitglieder;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccount.UserAccountIdentifier;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.util.Streamable;

import kletterverein.mitglieder.MitgliederManagement;
import kletterverein.mitglieder.Mitglied;
import kletterverein.mitglieder.MitgliederRepository;
import kletterverein.mitglieder.RegistrationForm;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
public class MitgliederManagementTests {

    private MitgliederRepository mitgliederRepository;
    private MitgliederManagement mitgliederManagement;
    private UserAccountManagement mockUserAccount;
    private UserAccountManagement userAccountManagement;

    private Mitglied mockMitglied;

    @BeforeEach
    void setUp() {
        mockMitglied = mock(Mitglied.class);
        mitgliederRepository = mock(MitgliederRepository.class);
        mockUserAccount = mock(UserAccountManagement.class);
        userAccountManagement = mock(UserAccountManagement.class);
        mitgliederManagement = new MitgliederManagement(mitgliederRepository, mockUserAccount);
    }

    @Test
    void findByIdTest() {
        Mitglied.MitgliedIdentifier id = mock(Mitglied.MitgliedIdentifier.class);
        when(mitgliederRepository.findById(eq(id))).thenReturn(Optional.of(mockMitglied));

        Optional<Mitglied> result = mitgliederManagement.findById(id);

        assertEquals(Optional.of(mockMitglied), result);
        verify(mitgliederRepository).findById(eq(id));
    }

    // teste deletMitgliedbyUsername

    @Disabled("geprüfte Funktion ex. nicht mehr")
    @Test
    void deleteMitgliedbyUsernameTest() {
        String username = "username";
        UserAccount mockUserAccount = mock(UserAccount.class);
        when(mockMitglied.getUserAccount()).thenReturn(mockUserAccount);
        when(mockUserAccount.getUsername()).thenReturn(username);
        when(mitgliederRepository.findByUserAccountUsername(username)).thenReturn(Optional.of(mockMitglied));

      //   mitgliederManagement.deleteMitgliedByUsername(username);

        verify(mitgliederRepository).findByUserAccountUsername(username);
        verify(mitgliederRepository).delete(mockMitglied);
    }

    @Test
    void removeRoleTest() {
        UserAccount.UserAccountIdentifier userId = UserAccount.UserAccountIdentifier.of("userId");
        Mitglied mockMitglied = mock(Mitglied.class);
        UserAccount mockUserAccount = mock(UserAccount.class);

        when(mitgliederRepository.findById(any())).thenReturn(Optional.of(mockMitglied));
        when(mockMitglied.getUserAccount()).thenReturn(mockUserAccount);

        mitgliederManagement.removeRole(userId, "ADMIN");

        verify(mockUserAccount).remove(eq(Role.of("ADMIN")));
        verify(this.mockUserAccount).save(mockUserAccount);
    }

    @Test
    void assignRoleTest() {
        UserAccount.UserAccountIdentifier userId = UserAccount.UserAccountIdentifier.of("userId");
        Mitglied mockMitglied = mock(Mitglied.class);
        UserAccount mockUserAccount = mock(UserAccount.class);

        when(mitgliederRepository.findById(any())).thenReturn(Optional.of(mockMitglied));
        when(mockMitglied.getUserAccount()).thenReturn(mockUserAccount);

        mitgliederManagement.assignRole(userId, "ADMIN");

        verify(mockUserAccount).add(eq(Role.of("ADMIN")));
        verify(this.mockUserAccount).save(mockUserAccount);
    }

    @Test
    void findMitgliederByStatusTest() {
        Set<Mitgliedsstatus> statuses = Set.of(Mitgliedsstatus.BESTAETIGT);
        Mitglied mitglied = mock(Mitglied.class);
        when(mitglied.getMitgliedsstatus()).thenReturn(Mitgliedsstatus.BESTAETIGT);
        when(mitgliederRepository.findAll()).thenReturn(Streamable.of(mitglied));

        List<Mitglied> result = mitgliederManagement.findMitgliederByStatus(statuses);

        assertTrue(result.contains(mitglied));
        assertEquals(1, result.size());
    }

    @Test
    void findMitgliedByUserIdTest() {
        UserAccountIdentifier userId = UserAccountIdentifier.of("userId");
        Mitglied mitglied = mock(Mitglied.class);
        when(mitgliederRepository.findById(any())).thenReturn(Optional.of(mitglied));

        Optional<Mitglied> result = mitgliederManagement.findMitgliedByUserId(userId);

        assertTrue(result.isPresent());
        assertEquals(mitglied, result.get());
    }

}
