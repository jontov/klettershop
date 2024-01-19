package kletterverein.verleihInventory;

import kletterverein.verleih.ItemManagement;
import kletterverein.verleih.VerleihKatalog;
import kletterverein.verleih.Ausleihe;
import kletterverein.verleih.AusleihenRepository;
import kletterverein.verleih.Item;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.util.Streamable;
import org.salespointframework.time.BusinessTime;

import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
public class itemManagementTests {
	private VerleihKatalog mockVerleihKatalog;
	private UniqueInventory<UniqueInventoryItem> mockVerleihInventory;
	private AusleihenRepository mockAusleihenRepository;
	private ItemManagement itemManagement;
	private BusinessTime mockBusinessTime;
	private Item sampleItem = new Item("name", "description", "image", 10);
	private UserAccount mockUserAccount;

	@BeforeEach
	void setUp() {
		mockVerleihKatalog = mock(VerleihKatalog.class);
		mockAusleihenRepository = mock(AusleihenRepository.class);
		mockVerleihInventory = mock(UniqueInventory.class);
		mockUserAccount = mock(UserAccount.class);
		mockBusinessTime = mock(BusinessTime.class);
		when(mockBusinessTime.getTime()).thenReturn(LocalDateTime.of(2022, 1, 1, 0, 0));
		itemManagement = new ItemManagement(mockVerleihKatalog, mockVerleihInventory, mockAusleihenRepository, mockBusinessTime);
	}

	@Test
	void findAllInInventory() {
		Item item1 = new Item("name1", "description1", "image1", 5);
		Item item2 = new Item("name2", "description2", "image2", 10);

		UniqueInventoryItem uniqueitem1 = new UniqueInventoryItem(item1, Quantity.of(item1.getAvailableQuantity()));
		UniqueInventoryItem uniqueitem2 = new UniqueInventoryItem(item2, Quantity.of(item2.getAvailableQuantity()));

		when(mockVerleihInventory.findAll()).thenReturn(Streamable.of(uniqueitem1, uniqueitem2));
		Streamable<UniqueInventoryItem> inventoryItems = itemManagement.findAllInInventory();

		assertEquals(2, inventoryItems.toList().size());
	}

	@Test
	void addItemSuccess() {
		when(mockVerleihKatalog.existsByName(sampleItem.getName())).thenReturn(false);

		assertEquals("success", itemManagement.addItem(sampleItem));

		verify(mockVerleihKatalog).save(sampleItem);
		verify(mockVerleihInventory).save(any(UniqueInventoryItem.class));
	}

	@Test
	void addAlreadyExistedItem() {
		when(mockVerleihKatalog.existsByName(sampleItem.getName())).thenReturn(true);
		assertEquals("exists", itemManagement.addItem(sampleItem));
		verify(mockVerleihKatalog, never()).save(sampleItem);
	}

	@Test
	void deleteItemSuccess() {
		mockVerleihKatalog.save(sampleItem);
		ProductIdentifier itemId = sampleItem.getId();
		when(mockVerleihKatalog.findById(itemId)).thenReturn(Optional.of(sampleItem));
		when(mockVerleihInventory.findByProduct(sampleItem)).thenReturn(
				Optional.of(new UniqueInventoryItem(sampleItem, Quantity.of(sampleItem.getAvailableQuantity()))));

		itemManagement.deleteItem(itemId);

		verify(mockVerleihKatalog).deleteById(itemId);
		verify(mockVerleihInventory).delete(any(UniqueInventoryItem.class));
	}

	@Test
	void deleteItemProductNotFound() {
		ProductIdentifier nonExistingProductId = mock(ProductIdentifier.class);
		when(mockVerleihKatalog.findById(eq(nonExistingProductId))).thenReturn(Optional.empty());

		String result = itemManagement.deleteItem(nonExistingProductId);

		assertEquals("Product not found.", result);
	}

	@Test
	void updateItemSuccess() {

		mockVerleihKatalog.save(sampleItem);
		ProductIdentifier itemId = sampleItem.getId();

		UniqueInventoryItem inventoryItem = new UniqueInventoryItem(sampleItem,
				Quantity.of(sampleItem.getAvailableQuantity()));
		when(mockVerleihKatalog.findById(itemId)).thenReturn(Optional.of(sampleItem));
		when(mockVerleihInventory.findByProduct(sampleItem)).thenReturn(Optional.of(inventoryItem));

		itemManagement.updateItem(itemId, "new name", "new description", "new image", 8);

		Optional<Item> updatedItem = mockVerleihKatalog.findById(itemId);

		assertTrue(updatedItem.isPresent());

		assertEquals("new name", updatedItem.get().getName());
		assertEquals("new description", updatedItem.get().getDescription());
		assertEquals("new image", updatedItem.get().getImage());
		assertEquals(8, updatedItem.get().getAvailableQuantity());

		itemManagement.updateItem(itemId, "new name2", "new description2", "new image2", 12);

		Optional<Item> updateItem = mockVerleihKatalog.findById(itemId);
		assertTrue(updateItem.isPresent());
		assertEquals("new name2", updateItem.get().getName());
		assertEquals("new description2", updateItem.get().getDescription());
		assertEquals("new image2", updateItem.get().getImage());
		assertEquals(12, updateItem.get().getAvailableQuantity());

	}

	@Test
	void borrowItemWhenItemIsAvailable() {
		ProductIdentifier itemId = mock(ProductIdentifier.class);
		int quantity = 5;
		int ausleihdauer = 14;

		LocalDateTime expectedTime = mockBusinessTime.getTime();
		when(mockVerleihKatalog.findById(itemId)).thenReturn(Optional.of(sampleItem));
		when(mockVerleihInventory.findByProduct(sampleItem))
				.thenReturn(Optional.of(new UniqueInventoryItem(sampleItem, Quantity.of(10))));
		when(mockAusleihenRepository.findByUserAccount(mockUserAccount)).thenReturn(List.of());

		boolean result = itemManagement.borrowItem(itemId, quantity, mockUserAccount, ausleihdauer);

		assertTrue(result);
		verify(mockVerleihInventory).save(any(UniqueInventoryItem.class));
		// Hier überprüfen Sie, ob die Ausleihe mit der erwarteten Zeit erstellt wurde
		verify(mockAusleihenRepository).save(argThat(ausleihe -> ausleihe.getAusleihDatum().equals(expectedTime) &&
				ausleihe.getRueckgabeDatum() == null &&
				ausleihe.getItem().equals(sampleItem) &&
				ausleihe.getQuantity() == quantity));
	}

	@Test
	void returnItemSuccessfully() {
		Long ausleiheId = 1L;
		int ausleihDauer = 14;

		LocalDateTime ausleihZeit = mockBusinessTime.getTime();
		Ausleihe ausleihe = new Ausleihe(ausleihZeit, null, sampleItem, 5, ausleihDauer);
		ausleihe.setUserAccount(mockUserAccount);

		when(mockAusleihenRepository.findById(ausleiheId)).thenReturn(Optional.of(ausleihe));
		when(mockVerleihInventory.findByProduct(sampleItem))
				.thenReturn(Optional.of(new UniqueInventoryItem(sampleItem, Quantity.of(5))));

		boolean result = itemManagement.returnItem(ausleiheId);

		assertTrue(result);
		// Überprüfen Sie, ob die Rückgabedatum korrekt gesetzt wurde
		verify(mockAusleihenRepository).save(argThat(ausleiheReturned -> ausleiheReturned.getRueckgabeDatum() != null &&
				ausleiheReturned.getRueckgabeDatum().equals(mockBusinessTime.getTime())));
		verify(mockVerleihInventory).save(any(UniqueInventoryItem.class));
	}

	@Test
	void canBorrowMoreItemsCheck() {
		when(mockAusleihenRepository.findByUserAccount(mockUserAccount)).thenReturn(List.of(
				new Ausleihe(LocalDateTime.now(), null, sampleItem, 1, 14)));

		boolean canBorrow = itemManagement.canBorrowMoreItems(mockUserAccount);

		assertTrue(canBorrow);
	}

	@Test
	void cannotBorrowMoreItemsCheck() {
		List<Ausleihe> activeLoans = List.of(
				new Ausleihe(LocalDateTime.now(), null, new Item("item1", "description1", "image1", 5), 1, 14),
				new Ausleihe(LocalDateTime.now(), null, new Item("item2", "description2", "image2", 5), 1, 14));
		when(mockAusleihenRepository.findByUserAccount(mockUserAccount)).thenReturn(activeLoans);
		boolean canBorrow = itemManagement.canBorrowMoreItems(mockUserAccount);

		assertFalse(canBorrow, "Benutzer sollte keine weiteren Artikel ausleihen können, da das Limit erreicht ist");
	}

	@Test
	void borrowItemWhenBorrowLimitReached() {
		ProductIdentifier itemId = mock(ProductIdentifier.class);
		int quantity = 1;
		int ausleihdauer = 14;

		List<Ausleihe> existingLoans = Arrays.asList(new Ausleihe(), new Ausleihe());
		when(mockAusleihenRepository.findByUserAccount(mockUserAccount)).thenReturn(existingLoans);

		boolean result = itemManagement.borrowItem(itemId, quantity, mockUserAccount, ausleihdauer);
		assertFalse(result, "Sollte false zurückgeben, wenn das Ausleihlimit erreicht ist");
	}

	@Test
	void borrowItemWithNegativeOrZeroQuantity() {
		ProductIdentifier itemId = mock(ProductIdentifier.class);
		int ausleihdauer = 14;

		assertThrows(IllegalArgumentException.class, () -> {
			itemManagement.borrowItem(itemId, -1, mockUserAccount, ausleihdauer);
		}, "Sollte IllegalArgumentException werfen, wenn die Anzahl negativ ist");

		assertThrows(IllegalArgumentException.class, () -> {
			itemManagement.borrowItem(itemId, 0, mockUserAccount, ausleihdauer);
		}, "Sollte IllegalArgumentException werfen, wenn die Anzahl null ist");
	}

	@Test
	void borrowItemWhenNoInventoryItemPresent() {
		ProductIdentifier itemId = mock(ProductIdentifier.class);
		int quantity = 1;
		int ausleihdauer = 14;

		when(mockVerleihKatalog.findById(itemId)).thenReturn(Optional.of(sampleItem));
		when(mockVerleihInventory.findByProduct(sampleItem)).thenReturn(Optional.empty());

		boolean result = itemManagement.borrowItem(itemId, quantity, mockUserAccount, ausleihdauer);

		assertFalse(result, "Sollte false zurückgeben, wenn kein InventoryItem vorhanden ist");
	}

}
