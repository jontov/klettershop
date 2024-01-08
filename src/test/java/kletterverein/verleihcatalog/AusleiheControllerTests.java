package kletterverein.verleihcatalog;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import org.springframework.boot.test.context.SpringBootTest;

import kletterverein.verleih.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.*;

@SpringBootTest
public class AusleiheControllerTests {

	private AusleihenRepository ausleihenRepository;
	private UniqueInventory<UniqueInventoryItem> inventory;
	private AusleihenController controller;
	private Optional<UserAccount> userAccount;

	private ItemManagement itemManagement;
	private RedirectAttributes redirectAttributes;
	Item item1 = new Item("name1", "description1", "image1", 5);

	@BeforeEach
	void setUp() {
		ausleihenRepository = mock(AusleihenRepository.class);
		itemManagement = mock(ItemManagement.class);
		inventory = mock(UniqueInventory.class);
		userAccount = Optional.of(mock(UserAccount.class));
		redirectAttributes = mock(RedirectAttributes.class);
		controller = new AusleihenController(itemManagement, ausleihenRepository);

	}

	@Test
	void borrowItemSuccessTest() {
		ProductIdentifier itemId = mock(ProductIdentifier.class);
		int quantity = 1;
		int ausleihdauer = 14;

		when(itemManagement.canBorrowMoreItems(any())).thenReturn(true);
		when(itemManagement.borrowItem(itemId, quantity, userAccount.get(), ausleihdauer)).thenReturn(true);

		String result = controller.borrowItem(itemId, quantity, userAccount, ausleihdauer, redirectAttributes);
		assertEquals("redirect:/ausgeliehene-artikel?success", result);
	}

	@Test
	void borrowItemWhenUserIsNotLoggedIn() {
		ProductIdentifier itemId = mock(ProductIdentifier.class);

		when(itemManagement.canBorrowMoreItems(any())).thenReturn(true);
		String result = controller.borrowItem(itemId, 1, Optional.empty(), 14, redirectAttributes);

		assertEquals("redirect:/login", result);
	}

	@Test
	void borrowItemWhenReachedLimit() {
		ProductIdentifier itemId = mock(ProductIdentifier.class);

		when(itemManagement.canBorrowMoreItems(any())).thenReturn(false);
		String result = controller.borrowItem(itemId, 1, userAccount, 14, redirectAttributes);

		assertEquals("redirect:/verleih", result);
	}

	@Test
	void borrowItemFail() {
		ProductIdentifier itemId = mock(ProductIdentifier.class);
		int quantity = 1;
		int ausleihDauer = 14;

		when(itemManagement.borrowItem(eq(itemId), eq(quantity), any(UserAccount.class), eq(ausleihDauer)))
				.thenReturn(false);

		String result = controller.borrowItem(itemId, quantity, userAccount, ausleihDauer, redirectAttributes);
		assertEquals("redirect:/verleih", result);
	}

	@Test
	@WithMockUser(roles = { "VERLEIHMANAGER", "ADMIN" })
	void returnItemWhenUserIsNotLoggedIn() {
		Long ausleiheId = 1L;
		when(itemManagement.returnItem(ausleiheId)).thenReturn(true);

		String result = controller.returnItem(ausleiheId, Optional.empty(), redirectAttributes);
		assertEquals("redirect:/ausgeliehene-artikel", result);
	}

	@Test
	@WithMockUser(roles = { "VERLEIHMANAGER", "ADMIN" })
	void returnItemSuccessTest() {
		Long ausleiheId = 1L;
		when(itemManagement.returnItem(ausleiheId)).thenReturn(true);

		String result = controller.returnItem(ausleiheId, userAccount, redirectAttributes);
		assertEquals("redirect:/ausgeliehene-artikel?success", result);
	}

	@Test
	@WithMockUser(roles = { "VERLEIHMANAGER", "ADMIN" })
	void deleteBorrowedItemFailTest() {
		Long ausleiheId = 1L;
		when(ausleihenRepository.findById(ausleiheId)).thenReturn(Optional.of(new Ausleihe()));

		String result = controller.deleteBorrowedItem(ausleiheId);
		assertEquals("redirect:/ausgeliehene-artikel?error=notReturned", result);
	}

	@Test
	@WithMockUser(roles = { "VERLEIHMANAGER", "ADMIN" })
	void deleteItemFail() {
		Long ausleiheId = 1L;
		when(ausleihenRepository.findById(ausleiheId)).thenReturn(Optional.of(new Ausleihe()));

		String result = controller.deleteBorrowedItem(ausleiheId);
		assertEquals("redirect:/ausgeliehene-artikel?error=notReturned", result);
	}

	@Test
	@WithMockUser(roles = { "VERLEIHMANAGER", "ADMIN" })
	void deleteNonExistingBorrowedItem() {
		Long ausleiheId = 1L;
		when(ausleihenRepository.findById(ausleiheId)).thenReturn(Optional.empty());

		String result = controller.deleteBorrowedItem(ausleiheId);
		assertEquals("redirect:/ausgeliehene-artikel?error=notReturned", result);
	}

	@Test
	@WithMockUser(roles = { "EHRENAMT", "VERLEIHMANAGER", "ADMIN" })
	void viewBorrowedItemsTest() {
		Model model = mock(Model.class);
		List<Ausleihe> ausleiheList = Collections.singletonList(new Ausleihe());
		when(ausleihenRepository.findByUserAccount(userAccount.get())).thenReturn(ausleiheList);

		String result = controller.viewBorrowedItems(userAccount, model);
		assertEquals("ausgelieheneArtikel", result);
	}

	@Test
	public void deleteBorrowedItemSuccessTest() {
		Long ausleiheId = 1L;
		Ausleihe ausleihe = mock(Ausleihe.class);

		when(ausleihenRepository.findById(ausleiheId)).thenReturn(Optional.of(ausleihe));
		when(ausleihe.getRueckgabeDatum()).thenReturn(LocalDateTime.now());

		String result = controller.deleteBorrowedItem(ausleiheId);

		verify(ausleihenRepository, times(1)).deleteById(ausleiheId);
		assertEquals("redirect:/ausgeliehene-artikel", result);
	}

	@Test
	void borrowItemFailTest() {
		ProductIdentifier itemId = mock(ProductIdentifier.class);
		int quantity = 1;
		int ausleihDauer = 14;

		when(itemManagement.canBorrowMoreItems(any())).thenReturn(true);

		when(itemManagement.borrowItem(eq(itemId), eq(quantity), any(UserAccount.class), eq(ausleihDauer)))
				.thenReturn(false);

		String result = controller.borrowItem(itemId, quantity, userAccount, ausleihDauer, redirectAttributes);
		assertEquals("redirect:/verleih", result);
		verify(redirectAttributes).addFlashAttribute("error", "Cannot borrow item.");
	}

}
