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
}
