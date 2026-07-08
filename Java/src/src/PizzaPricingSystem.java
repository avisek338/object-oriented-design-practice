import java.util.HashMap;
import java.util.Map;

interface Pizza{
    double getSubTotal();
    double getTotalTax();
    int getToppingNumber(String name);
}




class BasePizza implements Pizza{
    private int basePrice;
    private int baseTax;
    private String size;

    public BasePizza(int basePrice, int baseTax, String size) {
        this.basePrice = basePrice;
        this.baseTax = baseTax;
        this.size = size;
    }

    @Override
    public double getSubTotal() {
        return basePrice;
    }

    @Override
    public double getTotalTax() {
        return baseTax;
    }

    @Override
    public int getToppingNumber(String name) {
        return 0;
    }
}


abstract class ToppingDecorator implements Pizza{
    protected Pizza wrappedPizza;
    protected String name;
    protected int servings;
    public ToppingDecorator(Pizza wrappedPizza,String name,int servings) {
        this.wrappedPizza = wrappedPizza;
        this.name = name;
        this.servings = servings;
    }
    @Override
    public int getToppingNumber(String name) {
        int toppings = wrappedPizza.getToppingNumber(name);
        if (this.name == name) {
            toppings += servings;
        }
        return toppings;
    }
}

class StandardToppingDecorator extends ToppingDecorator {
    private int unitCost;
    public StandardToppingDecorator(Pizza wrappedPizza, String name, int servings, int unitCost) {
        super(wrappedPizza, name, servings);
        this.unitCost = unitCost;
    }

    @Override
    public double getSubTotal() {
        return wrappedPizza.getSubTotal() + unitCost*servings;
    }

    @Override
    public double getTotalTax() {
        return wrappedPizza.getTotalTax();
    }


}


class cheeseburstToppingDecorator extends ToppingDecorator{
    int previousToppings;
    public cheeseburstToppingDecorator(Pizza wrappedPizza, String name, int servings) {
        super(wrappedPizza, name, servings);
        previousToppings = wrappedPizza.getToppingNumber(name);
    }

    @Override
    public double getSubTotal() {
        if(previousToppings==0) return wrappedPizza.getSubTotal()+100*servings;
        return wrappedPizza.getSubTotal() + 70*servings;
    }

    @Override
    public double getTotalTax() {
        if(previousToppings>0) return wrappedPizza.getTotalTax();
        return wrappedPizza.getTotalTax() + wrappedPizza.getTotalTax()*((double)30/(double) 100);
    }

}


class PizzaPricing {
    private Pizza currentPizza;
    private static final Map<String, Integer> STANDARD_CATALOG = new HashMap<>();

    static {
        STANDARD_CATALOG.put("corn", 50);
        STANDARD_CATALOG.put("onion", 30);
        STANDARD_CATALOG.put("capsicum", 50);
        STANDARD_CATALOG.put("pineapple", 60);
        STANDARD_CATALOG.put("mushroom", 40);
    }

    public PizzaPricing(int basePrice, int taxPercentage, String size) {
        this.currentPizza = new BasePizza(basePrice, taxPercentage, size);
    }

    public boolean addTopping(String topping, int servingsCount) {
        if (servingsCount <= 0) return false;

        topping = topping.toLowerCase();

        // Rule: Health Constraint (Mutual Exclusion)
        if (topping.equals("mushroom") && currentPizza.getToppingNumber("cheeseburst") > 0) {
            return false;
        }
        if (topping.equals("cheeseburst") && currentPizza.getToppingNumber("mushroom") > 0) {
            return false;
        }

        // Apply Decorators
        if (topping.equals("cheeseburst")) {
            currentPizza = new cheeseburstToppingDecorator(currentPizza, "cheeseburst",servingsCount);
            return true;
        }

        if (STANDARD_CATALOG.containsKey(topping)) {
            currentPizza = new StandardToppingDecorator(currentPizza, topping, servingsCount, STANDARD_CATALOG.get(topping));
            return true;
        }

        // Invalid topping
        return false;
    }
    public int getFinalPrice() {
        double subtotal = currentPizza.getSubTotal();
        double taxRate = currentPizza.getTotalTax();

        double taxAmount = (taxRate / 100.0) * subtotal;
        double finalPrice = subtotal + taxAmount;

        // Round Half Up logic: adding 0.5 and casting to int achieves exact required behavior
        return (int) (finalPrice + 0.5);
    }

}


 void main() {
     PizzaPricing q = new PizzaPricing(350, 8, "medium");

   //  Add toppings
     q.addTopping("mushroom", 2);      // true (2×40=80)
     q.addTopping("cheeseburst", 1);   // false (blocked by mutual exclusion)

   //  Compute final price
     int price = q.getFinalPrice();    // 464

    // Calculation: base=350; toppings=80; subtotal=430;
    // tax=8% of 430=34.4; final=464.4 → round half up ⇒ 464
     System.out.println(price);
 }

