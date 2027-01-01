import java.util.*;

public class Restaurant {
    private Scanner scanner;
    private int nextOrderId = 1001;

    private LinkedHashMap<String, Dish> menu = new LinkedHashMap<>();

    private HashMap<Integer, Order> openOrders = new HashMap<>();

    private ArrayList<Order> paidOrders = new ArrayList<>();

    private HashMap<String, Customer> customers = new HashMap<>();


    private LinkedHashSet<String> recentCodes = new LinkedHashSet<>();

    private HashMap<String, Integer> dishCounts = new HashMap<>();
    private TreeMap<Integer, LinkedHashSet<String>> countGroups = new TreeMap<>();

    public Restaurant(Scanner scanner) {
        this.scanner = scanner;
        loadMenu();
    }

    private void loadMenu() {
        putDish(new Dish("K01", "Koshary (Large)", 75, "Main"));
        putDish(new Dish("H01", "Hawawshi", 90, "Main"));
        putDish(new Dish("F01", "Fatta with Meat", 140, "Main"));
        putDish(new Dish("M01", "Molokhia with Rice", 110, "Main"));
        putDish(new Dish("D01", "Roz bel Laban", 45, "Dessert"));
        putDish(new Dish("D02", "Om Ali", 60, "Dessert"));
        putDish(new Dish("B01", "Sugarcane Juice", 30, "Drinks"));
        putDish(new Dish("B02", "Mint Tea", 15, "Drinks"));
    }

    private void putDish(Dish dish) {
        menu.put(dish.getCode(), dish);
    }



    public void run() {
        while (true) {
            printOptions();
            String choice = read("Choose an option: ");
            if (choice.equals("0")) {
                System.out.println("Goodbye!");
                return;
            }
            switch (choice) {
                case "1": addDish(); break;
                case "2": showMenu(); break;
                case "3": updatePrice(); break;
                case "4": removeDish(); break;
                case "5": openTable(); break;
                case "6": addDishToTable(); break;
                case "7": removeDishFromTable(); break;
                case "8": viewTable(); break;
                case "9": closeAndPay(); break;
                case "10": registerCustomer(); break;
                case "11": lookupCustomer(); break;
                case "12": showBestSellers(); break;
                case "13": showMenuByCategory(); break;
                case "14": showTodayOrders(); break;
                case "15": showRecentlyOrdered(); break;
                case "16": bestDishForBudget(); break;
                case "17": dishesInPriceRange(); break;
                case "18": showTopThree(); break;
                default: System.out.println("Error: unknown option.");
            }
        }
    }

    private void printOptions() {
        System.out.println();
        System.out.println("1. Add dish            2. Show menu");
        System.out.println("3. Update price        4. Remove dish");
        System.out.println("5. Open table          6. Add dish to table");
        System.out.println("7. Remove from table   8. View table");
        System.out.println("9. Close & pay         10. Register customer");
        System.out.println("11. Customer lookup    12. Best sellers");
        System.out.println("13. Menu by category   14. Today's orders");
        System.out.println("15. Recently ordered   16. Best dish for budget");
        System.out.println("17. Price range        18. Live top 3");
        System.out.println("0. Exit");
    }



    private String read(String message) {
        System.out.print(message);

        if (!scanner.hasNextLine()) {
            return "0";
        }
        return scanner.nextLine().trim();
    }

    private String readCode() {
        return read("Dish code: ").toUpperCase();
    }


    private Integer readNumber(String message) {
        String text = read(message);
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            System.out.println("Error: please enter a whole number.");
            return null;
        }
    }


    private Integer readTableNumber() {
        Integer table = readNumber("Table number: ");
        if (table != null && (table < 1 || table > 20)) {
            System.out.println("Error: table must be from 1 to 20.");
            return null;
        }
        return table;
    }


    private Order readOpenOrder() {
        Integer table = readTableNumber();
        if (table == null) {
            return null;
        }
        Order order = openOrders.get(table);
        if (order == null) {
            System.out.println("Error: table " + table + " has no open order.");
        }
        return order;
    }



    private void addDish() {
        String code = readCode();
        if (code.isEmpty() || code.equals("0")) {
            System.out.println("Error: invalid code.");
            return;
        }
        if (menu.containsKey(code)) {
            System.out.println("Error: dish " + code + " already exists.");
            return;
        }
        String name = read("Name: ");
        if (name.isEmpty()) {
            System.out.println("Error: name is required.");
            return;
        }
        Integer price = readNumber("Price: ");
        if (price == null) {
            return;
        }
        if (price <= 0) {
            System.out.println("Error: price must be greater than 0.");
            return;
        }
        String category = read("Category: ");
        if (category.isEmpty()) {
            System.out.println("Error: category is required.");
            return;
        }
        putDish(new Dish(code, name, price, category));
        System.out.println("Added " + name + " to the menu.");
    }

    private void printDish(Dish dish) {
        System.out.println(dish.getCode() + " | " + dish.getName() + " | "
                + dish.getPrice() + " EGP | " + dish.getCategory());
    }

    private void showMenu() {
        if (menu.isEmpty()) {
            System.out.println("The menu is empty.");
        }
        for (Dish dish : menu.values()) {
            printDish(dish);
        }
    }

    private void updatePrice() {
        String code = readCode();
        Dish dish = menu.get(code);
        if (dish == null) {
            System.out.println("Error: dish not found.");
            return;
        }
        Integer price = readNumber("New price: ");
        if (price == null) {
            return;
        }
        if (dish.setPrice(price)) {
            System.out.println("Price updated.");
        } else {
            System.out.println("Error: price must be greater than 0.");
        }
    }

    private void removeDish() {
        Dish removed = menu.remove(readCode());
        if (removed == null) {
            System.out.println("Error: dish not found.");
        } else {
            System.out.println("Removed " + removed.getName() + " from the menu.");
        }
    }



    private void openTable() {
        Integer table = readTableNumber();
        if (table == null) {
            return;
        }
        if (openOrders.containsKey(table)) {
            System.out.println("Error: table " + table + " already has an open order.");
            return;
        }
        Order order = new Order(nextOrderId, table);
        nextOrderId++;
        openOrders.put(table, order);
        System.out.println("Order #" + order.getId() + " opened for table " + table + ".");
    }

    private void addDishToTable() {
        Order order = readOpenOrder();
        if (order == null) {
            return;
        }
        while (true) {
            String code = readCode();
            if (code.equals("0")) {
                return;
            }
            Dish dish = menu.get(code);
            if (dish == null) {
                System.out.println("Error: dish not found.");
                continue;
            }
            order.addDish(dish);
            markAsRecent(code);
            changeCount(code, 1);
            System.out.println("Added " + dish.getName() + ".");
        }
    }

    private void removeDishFromTable() {
        Order order = readOpenOrder();
        if (order == null) {
            return;
        }
        String code = readCode();

        Dish removed = order.removeDish(code);
        if (removed == null) {
            System.out.println("Error: this dish is not in the order.");
            return;
        }
        changeCount(code, -1);
        System.out.println("Removed one " + removed.getName() + ".");
        System.out.println("New total: " + order.getTotal() + " EGP");
    }

    private void viewTable() {
        Order order = readOpenOrder();
        if (order == null) {
            return;
        }
        System.out.println("Order #" + order.getId() + ", table " + order.getTableNumber());
        printDishes(order);
        System.out.println("Total: " + order.getTotal() + " EGP");
    }

    private void printDishes(Order order) {
        int number = 1;
        for (Dish dish : order.getDishes()) {
            System.out.println(number + ". " + dish.getName() + " " + dish.getPrice() + " EGP");
            number++;
        }
    }

    private void closeAndPay() {
        Order order = readOpenOrder();
        if (order == null) {
            return;
        }
        if (order.isEmpty()) {
            System.out.println("Error: an empty order cannot be paid.");
            return;
        }
        String phone = read("Customer phone (press Enter to skip): ");
        Customer customer = null;
        if (!phone.isEmpty()) {
            customer = customers.get(phone);
            if (customer == null) {
                System.out.println("Error: customer not found.");
                return;
            }
            customer.addOrder(order);
        }
        paidOrders.add(order);
        openOrders.remove(order.getTableNumber());
        System.out.println("Paid " + order.getTotal() + " EGP. Table "
                + order.getTableNumber() + " is now free.");
    }


    private boolean isValidPhone(String phone) {
        if (phone.length() != 11 || !phone.startsWith("01")) {
            return false;
        }
        for (int i = 0; i < phone.length(); i++) {
            if (!Character.isDigit(phone.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private void registerCustomer() {
        String phone = read("Phone: ");
        if (!isValidPhone(phone)) {
            System.out.println("Error: phone must be 11 digits and start with 01.");
            return;
        }
        if (customers.containsKey(phone)) {
            System.out.println("Error: this phone is already registered.");
            return;
        }
        String name = read("Name: ");
        if (name.isEmpty()) {
            System.out.println("Error: name is required.");
            return;
        }
        customers.put(phone, new Customer(phone, name));
        System.out.println("Customer " + name + " registered.");
    }

    private void lookupCustomer() {
        Customer customer = customers.get(read("Phone: "));
        if (customer == null) {
            System.out.println("Error: customer not found.");
            return;
        }
        System.out.println("Name: " + customer.getName());
        System.out.println("Points: " + customer.getPoints());
        if (customer.getOrders().isEmpty()) {
            System.out.println("No past orders.");
        }
        for (Order order : customer.getOrders()) {
            System.out.println("Order #" + order.getId() + " - " + order.getTotal() + " EGP");
            printDishes(order);
        }
    }

    private void showBestSellers() {

        LinkedHashMap<String, Integer> sold = new LinkedHashMap<>();
        HashMap<String, String> names = new HashMap<>();
        for (Order order : paidOrders) {
            for (Dish dish : order.getDishes()) {
                String key = dish.getCode() + " " + dish.getName();
                sold.put(key, sold.getOrDefault(key, 0) + 1);
                names.put(key, dish.getName());
            }
        }
        if (sold.isEmpty()) {
            System.out.println("Nothing sold yet.");
            return;
        }
        int highest = 0;
        String top = "";
        for (String key : sold.keySet()) {
            int count = sold.get(key);
            System.out.println(names.get(key) + " " + count + " sold");
            if (count > highest) {
                highest = count;
                top = names.get(key);
            } else if (count == highest) {
                top = top + ", " + names.get(key);
            }
        }
        System.out.println("Top dish: " + top);
    }

    private void showMenuByCategory() {

        TreeMap<String, ArrayList<String>> groups = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Dish dish : menu.values()) {
            if (!groups.containsKey(dish.getCategory())) {
                groups.put(dish.getCategory(), new ArrayList<>());
            }
            groups.get(dish.getCategory()).add(dish.getName());
        }
        if (groups.isEmpty()) {
            System.out.println("The menu is empty.");
        }
        for (String category : groups.keySet()) {
            System.out.println(category);
            System.out.println(" " + String.join(", ", groups.get(category)));
        }
    }

    private void showTodayOrders() {
        if (paidOrders.isEmpty()) {
            System.out.println("No paid orders yet.");
        }
        long revenue = 0;
        for (Order order : paidOrders) {
            System.out.println("#" + order.getId() + " Table " + order.getTableNumber()
                    + " " + order.getTotal() + " EGP");
            revenue += order.getTotal();
        }
        System.out.println("Total revenue: " + revenue + " EGP");
    }



    private void markAsRecent(String code) {
        recentCodes.remove(code);
        recentCodes.add(code);
        if (recentCodes.size() > 5) {

            String oldest = "";
            for (String recent : recentCodes) {
                oldest = recent;
                break;
            }
            recentCodes.remove(oldest);
        }
    }

    private void showRecentlyOrdered() {
        if (recentCodes.isEmpty()) {
            System.out.println("Nothing ordered yet.");
        } else {
            System.out.println(String.join(", ", recentCodes));
        }
    }



    private TreeMap<Integer, ArrayList<Dish>> groupByPrice() {
        TreeMap<Integer, ArrayList<Dish>> prices = new TreeMap<>();
        for (Dish dish : menu.values()) {
            if (!prices.containsKey(dish.getPrice())) {
                prices.put(dish.getPrice(), new ArrayList<>());
            }
            prices.get(dish.getPrice()).add(dish);
        }
        return prices;
    }

    private void bestDishForBudget() {
        Integer budget = readNumber("Budget: ");
        if (budget == null) {
            return;
        }
        TreeMap<Integer, ArrayList<Dish>> prices = groupByPrice();

        Integer price = prices.floorKey(budget);
        if (price == null) {
            System.out.println("No dish fits this budget.");
            return;
        }
        for (Dish dish : prices.get(price)) {
            printDish(dish);
        }
    }

    private void dishesInPriceRange() {
        Integer min = readNumber("Minimum price: ");
        if (min == null) {
            return;
        }
        Integer max = readNumber("Maximum price: ");
        if (max == null) {
            return;
        }
        if (min > max) {
            System.out.println("Error: minimum cannot be greater than maximum.");
            return;
        }
        boolean found = false;

        for (ArrayList<Dish> dishes : groupByPrice().subMap(min, true, max, true).values()) {
            for (Dish dish : dishes) {
                printDish(dish);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No dishes in this range.");
        }
    }

    private void changeCount(String code, int change) {
        int oldCount = dishCounts.getOrDefault(code, 0);
        int newCount = oldCount + change;

        if (oldCount > 0) {
            countGroups.get(oldCount).remove(code);
            if (countGroups.get(oldCount).isEmpty()) {
                countGroups.remove(oldCount);
            }
        }
        if (newCount > 0) {
            dishCounts.put(code, newCount);
            if (!countGroups.containsKey(newCount)) {
                countGroups.put(newCount, new LinkedHashSet<>());
            }
            countGroups.get(newCount).add(code);
        } else {
            dishCounts.remove(code);
        }
    }

    private void showTopThree() {
        if (countGroups.isEmpty()) {
            System.out.println("Nothing ordered yet.");
            return;
        }
        int printed = 0;

        for (int count : countGroups.descendingKeySet()) {
            for (String code : countGroups.get(count)) {
                System.out.println(code + " (" + count + ")");
                printed++;
                if (printed == 3) {
                    return;
                }
            }
        }
    }
}
