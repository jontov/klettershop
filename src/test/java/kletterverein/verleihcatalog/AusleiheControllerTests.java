package kletterverein.verleihcatalog;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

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

import java.util.*;



@SpringBootTest
public class AusleiheControllerTests {

	private AusleihenRepository ausleihenRepository;
	private UniqueInventory<UniqueInventoryItem> inventory;
	private AusleihenController controller;
	private Optional<UserAccount> userAccount;

	private ItemManagement itemManagement;
	private RedirectAttributes redirectAttributes;
	Item item1 = new Item("name1","description1","image1",5);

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

		when(itemManagement.canBorrowMoreItems(any())).thenReturn(true);
		when(itemManagement.borrowItem(itemId, quantity, userAccount.get())).thenReturn(true);

		String result = controller.borrowItem(itemId, quantity, userAccount, redirectAttributes);
		assertEquals("redirect:/ausgeliehene-artikel?success", result);
	}

	@Test
	void borrowItemWhenUserIsNotLoggedIn() {
		ProductIdentifier itemId = mock(ProductIdentifier.class);

		when(itemManagement.canBorrowMoreItems(any())).thenReturn(true);
		String result = controller.borrowItem(itemId,1,Optional.empty(),redirectAttributes);

		assertEquals("redirect:/login", result);
	}

	@Test
	void borrowItemWhenReachedLimit() {
		ProductIdentifier itemId = mock(ProductIdentifier.class);

		when(itemManagement.canBorrowMoreItems(any())).thenReturn(false);
		String result = controller.borrowItem(itemId,1,userAccount,redirectAttributes);

		assertEquals("redirect:/verleih",result);
	}

	@Test
	void borrowItemFail() {
		ProductIdentifier itemId = mock(ProductIdentifier.class);

		when(itemManagement.borrowItem(any(),anyInt(),any())).thenReturn(false);
		String result = controller.borrowItem(itemId,1,userAccount,redirectAttributes);

		assertEquals("redirect:/verleih", result);
	}

	@Test
	@WithMockUser(roles = {"VERLEIHMANAGER","ADMIN"})
	void returnItemWhenUserIsNotLoggedIn() {
		Long ausleiheId = 1L;
		when(itemManagement.returnItem(ausleiheId, userAccount.get())).thenReturn(true);

		String result = controller.returnItem(ausleiheId, Optional.empty(), redirectAttributes);
		assertEquals("redirect:/ausgeliehene-artikel", result);
	}

	@Test
	@WithMockUser(roles = {"VERLEIHMANAGER","ADMIN"})
	void returnItemSuccessTest() {
		Long ausleiheId = 1L;
		when(itemManagement.returnItem(ausleiheId, userAccount.get())).thenReturn(true);

		String result = controller.returnItem(ausleiheId, userAccount, redirectAttributes);
		assertEquals("redirect:/ausgeliehene-artikel?success", result);
	}

	@Test
	@WithMockUser (roles = {"VERLEIHMANAGER","ADMIN"})
	void deleteBorrowedItemSuccessTest() {
		Long ausleiheId = 1L;
		when(ausleihenRepository.findById(ausleiheId)).thenReturn(Optional.of(new Ausleihe()));

		String result = controller.deleteBorrowedItem(ausleiheId);
		assertEquals("redirect:/ausgeliehene-artikel?error=notReturned", result);
	}

	@Test
	@WithMockUser (roles = {"VERLEIHMANAGER","ADMIN"})
	void deleteItemFail() {
		Long ausleiheId = 1L;
		when(ausleihenRepository.findById(ausleiheId)).thenReturn(Optional.of(new Ausleihe()));

		String result = controller.deleteBorrowedItem(ausleiheId);
		assertEquals("redirect:/ausgeliehene-artikel?error=notReturned", result);
	}

	@Test
	@WithMockUser (roles = {"VERLEIHMANAGER","ADMIN"})
	void deleteNonExistingBorrowedItem() {
		Long ausleiheId = 1L;
		when(ausleihenRepository.findById(ausleiheId)).thenReturn(Optional.empty());

		String result = controller.deleteBorrowedItem(ausleiheId);
		assertEquals("redirect:/ausgeliehene-artikel?error=notReturned", result);
	}

	@Test
	@WithMockUser(roles = {"EHRENAMT","VERLEIHMANAGER","ADMIN"})
	void viewBorrowedItemsTest() {
		Model model = mock(Model.class);
		List<Ausleihe> ausleiheList = Collections.singletonList(new Ausleihe());
		when(ausleihenRepository.findByUserAccount(userAccount.get())).thenReturn(ausleiheList);

		String result = controller.viewBorrowedItems(userAccount, model);
		assertEquals("ausgelieheneArtikel",result);
	}



}


