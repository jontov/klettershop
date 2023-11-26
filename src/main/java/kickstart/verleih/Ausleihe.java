package kickstart.verleih;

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

    private LocalDateTime ausleihDatum; // The date and time of borrowing
    private LocalDateTime rueckgabeDatum; // The date and time of return
    private int quantity; // The quantity of the borrowed item
    @ManyToOne
    private UserAccount userAccount;
    @ManyToOne
    private Item item;

    public Ausleihe() {
    }

    public Ausleihe(LocalDateTime ausleihDatum, LocalDateTime rueckgabeDatum, Item item, int quantity) {
        this.ausleihDatum = ausleihDatum;
        this.rueckgabeDatum = rueckgabeDatum;
        this.item = item;
        this.quantity = quantity;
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
}
