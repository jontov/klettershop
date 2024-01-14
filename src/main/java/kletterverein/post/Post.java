package kletterverein.post;

import java.time.LocalDate;

import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;
import org.springframework.util.Assert;

import jakarta.persistence.Entity;

@Entity
public class Post extends Product {
      private String inhalt;
      private String bild;
      private LocalDate datum;

      @SuppressWarnings({ "unused", "deprecation" })
	private Post() {}

      public Post(String titel, String inhalt, String bild, LocalDate datum){
            super(titel, Money.of(0.0, "EUR"));
            Assert.hasText(inhalt, "Inhalt darf nicht null oder leer sein");
            Assert.hasText(bild, "Bild darf nicht null oder leer sein");
            Assert.notNull(datum, "Datum darf nicht null sein");
            this.inhalt = inhalt;
            this.bild = bild;
            this.datum = datum;
      }

      public String getTitel(){
            return super.getName();
      }

      public String getInhalt(){
            return inhalt;
      }

      public String getBild(){
            return bild;
      }

      public String getDatumAsString(){
            return datum.getDayOfMonth()+"."+datum.getMonthValue()+"."+datum.getYear();
      }

      public LocalDate getDatum(){
            return datum;
      }

      @Override
      public boolean equals(Object o){
            if(o instanceof Post){
                  Post post = (Post)o;
                  return getTitel().equals(post.getTitel())&&post.getInhalt().equals(inhalt)//
                        &&post.getBild().equals(bild)&&post.getDatum().equals(datum);
            }
            return false;
      }

      @Override
      public int hashCode() {
            final int prime = 31;
            int result = getTitel().hashCode();
            result = prime*result+getBild().hashCode();
            result = prime*result+getInhalt().hashCode();
            result = prime*result+getDatumAsString().hashCode();
            return result;
      }
}