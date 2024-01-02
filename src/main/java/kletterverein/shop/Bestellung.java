package kletterverein.shop;

import java.time.LocalDateTime;
import javax.money.MonetaryAmount;
import org.salespointframework.order.Order;
import org.salespointframework.payment.Cash;
import org.salespointframework.payment.DebitCard;
import org.salespointframework.payment.PaymentMethod;
import org.springframework.util.Assert;

public class Bestellung {
      private final LocalDateTime localDateTime;
      private final String userName;
      private final MonetaryAmount amount;
      private final String payMethod;

      public Bestellung(Order order, String userName){
            Assert.notNull(order, "Order darf nicht null sein!");
            Assert.hasText(userName, "UserName darf nicht null oder leer sein!");
            localDateTime = order.getDateCreated();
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
            result = prime * result + ((localDateTime == null) ? 0 : localDateTime.hashCode());
            result = prime * result + ((userName == null) ? 0 : userName.hashCode());
            result = prime * result + ((amount == null) ? 0 : amount.hashCode());
            result = prime * result + ((payMethod == null) ? 0 : payMethod.hashCode());
            return result;
      }

      @Override
      public boolean equals(Object obj) {
            if (this == obj)
                  return true;
            if (obj == null)
                  return false;
            if (getClass() != obj.getClass())
                  return false;
            Bestellung other = (Bestellung) obj;
            if (localDateTime == null) {
                  if (other.localDateTime != null)
                        return false;
            } else if (!localDateTime.equals(other.localDateTime))
                  return false;
            if (userName == null) {
                  if (other.userName != null)
                        return false;
            } else if (!userName.equals(other.userName))
                  return false;
            if (amount == null) {
                  if (other.amount != null)
                        return false;
            } else if (!amount.equals(other.amount))
                  return false;
            if (payMethod == null) {
                  if (other.payMethod != null)
                        return false;
            } else if (!payMethod.equals(other.payMethod))
                  return false;
            return true;
      }

}
