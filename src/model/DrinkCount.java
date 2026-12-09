package model;

/**
 * One row of the "drinks sold" list (F21): a drink name and how many were sold.
 * CoffeeShop.getDrinksSold makes these from the READY orders.
 */
public class DrinkCount {
    private String name;
    private int count;

    public DrinkCount(String name, int count) {
        this.name = name;
        this.count = count;
    }

    /** Adds more of the same drink, for example 2 more Lattes from another order. */
    public void add(int more) {
        count += more;
    }

    public String getName() {
        return name;
    }

    public int getCount() {
        return count;
    }
}
