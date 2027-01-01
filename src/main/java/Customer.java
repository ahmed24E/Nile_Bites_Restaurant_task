import java.util.ArrayList;

public class Customer {
    private String phone;
    private String name;
    private int points = 0;
    private ArrayList<Order> orders = new ArrayList<>();

    public Customer(String phone, String name) {
        this.phone = phone;
        this.name = name;
    }

    public String getPhone() { return phone; }
    public String getName() { return name; }
    public int getPoints() { return points; }
    public ArrayList<Order> getOrders() { return orders; }

    public void addOrder(Order order) {
        orders.add(order);
    }
}
