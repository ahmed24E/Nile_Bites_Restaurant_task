public class Dish {
    private String code;
    private String name;
    private int price;
    private String category;

    public Dish(String code, String name, int price, String category) {
        this.code = code;
        this.name = name;
        this.category = category;
        setPrice(price);
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public int getPrice() { return price; }
    public String getCategory() { return category; }


    public boolean setPrice(int newPrice) {
        if (newPrice <= 0) {
            return false;
        }
        price = newPrice;
        return true;
    }
}
