package kletterverein.verleih;

import org.salespointframework.useraccount.UserAccount;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

@Entity
public class Ausleihe {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private LocalDateTime rueckgabeDatum;
    private LocalDateTime ausleihDatum;
    private int quantity; // quantity of borrowed item
    private LocalDateTime spaetestesRueckgabeDatum;
    @ManyToOne
    private UserAccount userAccount;
    @ManyToOne
    private Item item;

    public Ausleihe() {
    }

    public Ausleihe(LocalDateTime ausleihDatum, LocalDateTime rueckgabeDatum, Item item, int quantity,
            int ausleihDauerInTagen) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        if (ausleihDatum == null) {
            throw new IllegalArgumentException("ausleihDatum cannot be null");
        }
        if (item == null) {
            throw new IllegalArgumentException("item cannot be null");
        }
        this.ausleihDatum = ausleihDatum;
        this.rueckgabeDatum = rueckgabeDatum;
        this.item = item;
        this.quantity = quantity;
        this.spaetestesRueckgabeDatum = ausleihDatum.plusDays(ausleihDauerInTagen);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setUserAccount(UserAccount userAccount) {
        this.userAccount = userAccount;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public UserAccount getUserAccount() {
        return this.userAccount;
    }

    public LocalDateTime getAusleihDatum() {
        return ausleihDatum;
    }

    public LocalDateTime getRueckgabeDatum() {
        return rueckgabeDatum;
    }

    public void setAusleihDatum(LocalDateTime ausleihDatum) {
        this.ausleihDatum = ausleihDatum;
    }

    public void setRueckgabeDatum(LocalDateTime rueckgabeDatum) {
        this.rueckgabeDatum = rueckgabeDatum;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public LocalDateTime getSpaetestesRueckgabeDatum() {
        return spaetestesRueckgabeDatum;
    }

}