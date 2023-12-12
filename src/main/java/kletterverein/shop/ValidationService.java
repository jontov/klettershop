package kletterverein.shop;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import org.salespointframework.order.Cart;
import org.salespointframework.order.CartItem;
import org.springframework.stereotype.Service;

@Service
public class ValidationService {
      public static List<String> validateCart(Cart cart){
            List<String> result = new LinkedList<>();
            Iterator<CartItem> iter = cart.iterator();
            while(iter.hasNext()){
                  CartItem cartItem = iter.next();
                  if(!cartItem.getProduct().supports(cartItem.getQuantity())){
                        result.add(cartItem.getId());
                  }
            }
            return result;
      }
}
