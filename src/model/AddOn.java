package model;

/**
 * One paid extra, like Oat Milk.
 * The checks (name rules M2/M7, price rule M6) happen in Menu before an AddOn is
 * created or changed, so this class is only a simple holder of data.
 */
public class AddOn {
    private String name;   // never changes (M7), so there is no setName
    private int price;     // cents

    public AddOn(String name, int price) {
        this.name = name;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    /** Called only by Menu.setAddOnPrice, after the M6 check. */
    public void setPrice(int price) {
        this.price = price;
    }
}
