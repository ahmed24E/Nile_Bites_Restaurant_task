import java.util.ArrayList;

public class Order {
    private int id;
    private int tableNumber;

    private ArrayList<Dish> dishes = new ArrayList<>();

    public Order(int id, int tableNumber) {
        this.id = id;
        this.tableNumber = tableNumber;
    }

    public int getId() { return id; }
    public int getTableNumber() { return tableNumber; }
    public ArrayList<Dish> getDishes() { return dishes; }
    public boolean isEmpty() { return dishes.isEmpty(); }

    public void addDish(Dish dish) {

        dishes.add(new Dish(dish.getCode(), dish.getName(), dish.getPrice(), dish.getCategory()));
    }


    public Dish removeDish(String code) {
        for (int i = dishes.size() - 1; i >= 0; i--) {
            if (dishes.get(i).getCode().equals(code)) {
                return dishes.remove(i);
            }
        }
        return null;
    }

    public long getTotal() {
        long total = 0;
        for (Dish dish : dishes) {
            total += dish.getPrice();
        }
        return total;
    }
}
