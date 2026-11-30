import edu.testing.quickcart.infra.InMemoryInventory;
import edu.testing.quickcart.model.*;
import edu.testing.quickcart.service.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
public class OrderProbe {
    static final Product A = new Product("A", "Cable", BigDecimal.TEN);
    static OrderResult place(InMemoryInventory i, int q, PaymentGateway p) {
        return new OrderService(new PricingService(), i, p).placeOrder("customer", List.of(new CartItem(A,q)), CustomerTier.STANDARD,null,"ON",LocalDate.of(2026,11,30));
    }
    public static void main(String[] args) {
        for (int q : new int[]{9,10,11}) {
            var i = new InMemoryInventory(Map.of("A",10));
            int[] calls = {0};
            var r = place(i,q,(id,amount)->{calls[0]++; return true;});
            System.out.printf("stock=10 request=%d status=%s remaining=%d paymentCalls=%d%n",q,r.status(),i.available("A"),calls[0]);
        }
        var i = new InMemoryInventory(Map.of("A",20));
        var r = place(i,5,(id,amount)->{System.out.println("stock at authorization="+i.available("A")); return false;});
        System.out.printf("declined: status=%s remaining=%d (expected 20)%n",r.status(),i.available("A"));
    }
}
