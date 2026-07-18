import java.util.HashMap;
import java.util.Map;

interface Pizza{
    double getSubTotal();
    double getTotalTax();
    String getSize();
    int getToppingCount(String name);
}


class BasicPizza implements Pizza{
    private int price;
    private int tax;
    private String size;

    public BasicPizza(int price, int tax, String size) {
        this.price = price;
        this.tax = tax;
        this.size = size;
    }

    @Override
    public double getSubTotal() {
        return price;
    }

    @Override
    public double getTotalTax() {
        return tax;
    }

    @Override
    public String getSize() {
        return size;
    }

    @Override
    public int getToppingCount(String name) {
        return 0;
    }
}

abstract class ToppingDecorator implements Pizza{
      protected Pizza wrappedPizza;
      protected String name;
      protected int servings;

    public ToppingDecorator(Pizza wrappedPizza, String name, int servings) {
        this.wrappedPizza = wrappedPizza;
        this.name = name;
        this.servings = servings;
    }

    @Override
    public int getToppingCount(String name){
        int count = wrappedPizza.getToppingCount(name);
        if(name.equals(this.name)) count += servings;
        return count;
    }
    @Override
    public String getSize() {
        return wrappedPizza.getSize();
    }

}

class CheeseburstToppingDecorator extends ToppingDecorator{
    private int prevServings;
    private int unitCost;
    public CheeseburstToppingDecorator(Pizza wrappedPizza, int servings,int unitCost) {
        super(wrappedPizza, "cheeseburst", servings);
        this.prevServings = wrappedPizza.getToppingCount("cheeseburst");
        this.unitCost = unitCost;
    }

    @Override
    public double getSubTotal() {
        return wrappedPizza.getSubTotal()+unitCost*servings;
    }

    @Override
    public double getTotalTax() {
        if(prevServings>0) return wrappedPizza.getTotalTax();
        double tax = wrappedPizza.getTotalTax();
        return tax + tax*(0.3);
    }


}

class MushroomToppingDecorator extends ToppingDecorator{
   private int prevServings;
   private int unitCost;

    public MushroomToppingDecorator(Pizza wrappedPizza, int servings, int unitCost) {
        super(wrappedPizza, "mushroom", servings);
        this.prevServings = wrappedPizza.getToppingCount("mushroom");
        this.unitCost = unitCost;
    }

    @Override
    public double getSubTotal() {
        return wrappedPizza.getSubTotal() + unitCost*servings;
    }

    @Override
    public double getTotalTax() {
        if(prevServings>0) return wrappedPizza.getTotalTax();
        double tax = wrappedPizza.getTotalTax();
        return tax - tax*(0.1);
    }
}



class CornToppingDecorator extends ToppingDecorator{
    private int prevServings;
    public CornToppingDecorator(Pizza wrappedPizza, int servings) {
        super(wrappedPizza, "corn", servings);
        this.prevServings = wrappedPizza.getToppingCount("corn");
    }

    @Override
    public double getSubTotal() {
        if(wrappedPizza.getSize() == "medium") return wrappedPizza.getSubTotal() + prevServings==0?50:40;
        if(wrappedPizza.getSize() == "large") return wrappedPizza.getSubTotal() + 20;
        return wrappedPizza.getSubTotal() + 50*servings;
    }

    @Override
    public double getTotalTax() {
        return wrappedPizza.getTotalTax();
    }
}

class StandardToppingDecorator extends ToppingDecorator{
    private int unitCost;

    public StandardToppingDecorator(Pizza wrappedPizza, String name, int servings,int unitCost) {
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

class PizzaPricing{
    private Pizza currentPizza;
    private Map<String,Integer>STANDARD_TOPPING_CATALOG;
    public PizzaPricing(int price, int tax, String size) {
        this.currentPizza = new BasicPizza(price,tax,size);
        this.STANDARD_TOPPING_CATALOG = new HashMap<>();
        STANDARD_TOPPING_CATALOG.put("onion",30);
        STANDARD_TOPPING_CATALOG.put("capsicum",50);
       STANDARD_TOPPING_CATALOG.put("pineapple",60);
        //STANDARD_TOPPING_CATALOG.put("cheeseburst",100);
        //STANDARD_TOPPING_CATALOG.put("mushroom",40);
        STANDARD_TOPPING_CATALOG.put("corn",40);
    }

    public boolean addTopping(String topping,int servings){
        if(servings<=0) return false;

        if(STANDARD_TOPPING_CATALOG.containsKey(topping)){
            if(topping == "pineapple"){
                if(currentPizza.getSize()=="medium" || currentPizza.getSize() == "large"){
                    currentPizza = new StandardToppingDecorator(currentPizza,topping,servings,STANDARD_TOPPING_CATALOG.get(topping));
                }
                return false;
            }
            currentPizza = new StandardToppingDecorator(currentPizza,topping,servings,STANDARD_TOPPING_CATALOG.get(topping));
            return true;
        }
        else if(topping=="cheeseburst"){
            String size = currentPizza.getSize();
            int prevServings = currentPizza.getToppingCount("cheeseburst");
            if(size == "small" && servings+prevServings>1) return false;
            if(size == "medium" && servings+prevServings>2) return false;
            if(currentPizza.getToppingCount("mushroom")>0) return false;
            currentPizza = new CheeseburstToppingDecorator(currentPizza,servings,100);
            return true;
        }
        else if(topping == "mushroom") {
            if (currentPizza.getToppingCount("cheeseburst") > 0) return false;
            currentPizza = new MushroomToppingDecorator(currentPizza, 100, 40);
        }
        return false;
    };

    public int getFinalPrice(){
        double price = currentPizza.getSubTotal();
        double tax = currentPizza.getTotalTax();
        double finalPrice = price + price*(tax/100);
        return (int)(finalPrice + 0.5);
    }
}


void main(){
    PizzaPricing r = new PizzaPricing(900, 15, "large");

    //Add toppings
    r.addTopping("pineapple", 2);     // true (2 × 60)
    r.addTopping("corn", 4);          // true; large pricing: 4 × 20 = 80
    r.addTopping("onion", 1);         // true (1 × 30)

   // Compute final price
    int price = r.getFinalPrice();    // 1300

    System.out.println(price);
}


