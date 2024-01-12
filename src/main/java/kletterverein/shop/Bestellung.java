package kletterverein.shop;

import java.time.LocalDateTime;
import javax.money.MonetaryAmount;
import org.salespointframework.time.BusinessTime;

import org.salespointframework.order.Order;
import org.salespointframework.payment.Cash;
import org.salespointframework.payment.DebitCard;
import org.salespointframework.payment.PaymentMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;

/**
 * dient zur Anzeige der Daten, die auf der Seite "Bestellungen" zu sehen sind
 * @since 2.0
 */

public class Bestellung {
      private final LocalDateTime localDateTime;
      private final String userName;
      private final MonetaryAmount amount;
      private final String payMethod;
      @Autowired
      private BusinessTime businessTime;
  

      public Bestellung(Order order, String userName, BusinessTime businessTime){
            Assert.notNull(order, "Order darf nicht null sein!");
            Assert.hasText(userName, "UserName darf nicht null oder leer sein!");
            localDateTime = order.getDateCreated();
            LocalDateTime localDateTime = businessTime.getTime();
            this.userName = userName;
            amount = order.getTotal();
            PaymentMethod method = order.getPaymentMethod();
            if(method instanceof Cash){
                  payMethod = "Bar";
            } else if(method instanceof DebitCard){
                  DebitCard iban = (DebitCard) method;
                  payMethod = "IBAN: "+iban.getCardNumber()+" - "+iban.getNameOnCard();
            } else{
                  payMethod = method.toString();
            }
      }

      public LocalDateTime getLocalDateTime() {
            return localDateTime;
      }

      public String getUserName() {
            return userName;
      }

      public MonetaryAmount getAmount() {
            return amount;
      }

      public String getPayMethod() {
            return payMethod;
      }

      @Override
      public int hashCode() {
            final int prime = 31;
            int result = 1;
            result = prime * result + localDateTime.hashCode();
            result = prime * result + userName.hashCode();
            result = prime * result + amount.hashCode();
            result = prime * result + payMethod.hashCode();
            return result;
      }

      @Override
      public boolean equals(Object obj) {
            if (this == obj){
                  return true;
            }
            if(obj instanceof Bestellung){
                  Bestellung other = (Bestellung) obj;
                  return localDateTime.equals(other.getLocalDateTime()) && userName.equals(other.getUserName()) &&//
                        payMethod.equals(other.getPayMethod()) && amount.equals(other.getAmount());
            }
            return false;
      }

}
