import java.util.*;

// ==========================================
// 1. Enums
// ==========================================
enum Action { BUY, SELL }
enum Status { FILLED, OPEN, REJECTED }
enum OrderKind { MARKET, LIMIT }

// ==========================================
// 2. Domain Entities (Composition)
// ==========================================
class Wallet {
    private int balance; // Integer to avoid floating-point math issues

    public Wallet(int balance) {
        this.balance = balance;
    }

    public int getBalance() { return balance; }

    public boolean canAfford(int amount) {
        return balance >= amount;
    }

    public void credit(int amount) {
        balance += amount;
    }

    public void debit(int amount) {
        if (canAfford(amount)) {
            balance -= amount;
        }
    }
}

class Portfolio {
    // LinkedHashMap preserves the order of first-time FILLED insertions
    private final Map<String, Integer> stockHoldings;

    public Portfolio() {
        this.stockHoldings = new LinkedHashMap<>();
    }

    public int getQuantity(String stockName) {
        return stockHoldings.getOrDefault(stockName, 0);
    }

    public boolean hasSufficientQuantity(String stockName, int required) {
        return getQuantity(stockName) >= required;
    }

    public void addStock(String stockName, int quantity) {
        stockHoldings.merge(stockName, quantity, Integer::sum);
    }

    public void removeStock(String stockName, int quantity) {
        stockHoldings.computeIfPresent(stockName, (name, currentQty) -> {
            int newQty = currentQty - quantity;
            return newQty > 0 ? newQty : null; // Returning null removes the key entirely
        });
    }

    public Map<String, Integer> getHoldings() {
        return Collections.unmodifiableMap(stockHoldings);
    }
}

class User {
    private final String id;
    private final Wallet wallet;
    private final Portfolio portfolio;
    private final List<Order> orderHistory; // Initialized immediately

    public User(String id, int openingCash) {
        this.id = id;
        this.wallet = new Wallet(openingCash);
        this.portfolio = new Portfolio();
        this.orderHistory = new ArrayList<>();
    }

    public String getId() { return id; }
    public Wallet getWallet() { return wallet; }
    public Portfolio getPortfolio() { return portfolio; }
    public List<Order> getOrderHistory() { return orderHistory; }

    public void addOrderToHistory(Order order) {
        orderHistory.add(order);
    }
}

// ==========================================
// 3. The Polymorphic Order Hierarchy
// ==========================================
abstract class Order {
    protected User user;
    protected String stockName;
    protected Action action;
    protected int quantity;
    protected Status status;
    protected OrderKind kind;

    public Order(User user, String stockName, Action action, int quantity, OrderKind kind) {
        this.user = user;
        this.stockName = stockName;
        this.action = action;
        this.quantity = quantity;
        this.kind = kind;
        this.status = Status.OPEN;
    }

    // Every order type defines its own conditions for execution
    public abstract boolean isFavorable(int currentPrice);

    // Shared validation rules
    public boolean isValid(int currentPrice) {
        if (action == Action.BUY) {
            return user.getWallet().canAfford(quantity * currentPrice);
        } else {
            return user.getPortfolio().hasSufficientQuantity(stockName, quantity);
        }
    }

    public void setStatus(Status status) { this.status = status; }
    public Status getStatus() { return status; }
    public String getStockName() { return stockName; }
    public Action getAction() { return action; }
    public int getQuantity() { return quantity; }
    public User getUser() { return user; }

    @Override
    public String toString() {
        return String.format("%s %s %d %s %s", stockName, action, quantity, kind, status);
    }
}

class MarketOrder extends Order {
    public MarketOrder(User user, String stockName, Action action, int quantity) {
        super(user, stockName, action, quantity, OrderKind.MARKET);
    }

    @Override
    public boolean isFavorable(int currentPrice) {
        return true; // Market orders execute immediately regardless of price
    }
}

class LimitOrder extends Order {
    private final int limitPrice; // Encapsulated here, completely absent from MarketOrder

    public LimitOrder(User user, String stockName, Action action, int quantity, int limitPrice) {
        super(user, stockName, action, quantity, OrderKind.LIMIT);
        this.limitPrice = limitPrice;
    }

    @Override
    public boolean isFavorable(int currentPrice) {
        if (action == Action.BUY) {
            return currentPrice <= limitPrice;
        } else {
            return currentPrice >= limitPrice;
        }
    }
}

// ==========================================
// 4. The Factory Pattern
// ==========================================
class OrderFactory {
    public static Order createOrder(User user, String stockName, OrderKind kind, Action action, int qty, int limitPrice) {
        if (kind == OrderKind.MARKET) {
            return new MarketOrder(user, stockName, action, qty);
        } else if (kind == OrderKind.LIMIT) {
            return new LimitOrder(user, stockName, action, qty, limitPrice);
        }
        throw new IllegalArgumentException("Unknown order kind");
    }
}

// ==========================================
// 5. The Trading Service (Orchestrator)
// ==========================================
class TradingService {
    private final Map<String, User> users;
    private final Map<String, Integer> marketPrices; // LinkedHashMap for sequence
    private final List<Order> openOrders;

    public TradingService() {
        this.users = new HashMap<>();
        this.marketPrices = new LinkedHashMap<>();
        this.openOrders = new ArrayList<>();
    }

    public void addUser(String userId, int openingCash) {
        users.putIfAbsent(userId, new User(userId, openingCash));
    }

    public int getAccountBalance(String userId) {
        return users.get(userId).getWallet().getBalance();
    }

    public void addStock(String stockName, int stockPrice) {
        marketPrices.put(stockName, stockPrice);
        processOpenOrders(stockName); // Trigger execution for waiting limit orders
    }

    public List<String> showStocks() {
        List<String> result = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : marketPrices.entrySet()) {
            result.add(entry.getKey() + " " + entry.getValue());
        }
        return result;
    }

    public String submitOrder(String userId, String stockName, String orderKindStr, String actionStr, int qty, int limitPrice) {
        User user = users.get(userId);
        OrderKind kind = OrderKind.valueOf(orderKindStr.toUpperCase());
        Action action = Action.valueOf(actionStr.toUpperCase());

        // Delegate creation to the factory
        Order order = OrderFactory.createOrder(user, stockName, kind, action, qty, limitPrice);
        user.addOrderToHistory(order);

        evaluateOrder(order);

        if (order.getStatus() == Status.OPEN) {
            openOrders.add(order);
        }

        return order.getStatus().name();
    }

    public List<String> viewStockHoldings(String userId) {
        User user = users.get(userId);
        List<String> result = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : user.getPortfolio().getHoldings().entrySet()) {
            result.add(entry.getKey() + " " + entry.getValue());
        }
        return result;
    }

    public List<String> viewOrders(String userId) {
        User user = users.get(userId);
        List<String> result = new ArrayList<>();
        for (Order order : user.getOrderHistory()) {
            result.add(order.toString());
        }
        return result;
    }

    // --- Core Trading Logic ---

    private void evaluateOrder(Order order) {
        int currentPrice = marketPrices.get(order.getStockName());

        if (!order.isValid(currentPrice)) {
            order.setStatus(Status.REJECTED);
            return;
        }

        // Polymorphism in action: TradingService doesn't know if it's a Limit or Market order!
        if (order.isFavorable(currentPrice)) {
            executeTrade(order, currentPrice);
            order.setStatus(Status.FILLED);
        }
    }

    private void executeTrade(Order order, int executionPrice) {
        User user = order.getUser();
        int totalAmount = order.getQuantity() * executionPrice;

        if (order.getAction() == Action.BUY) {
            user.getWallet().debit(totalAmount);
            user.getPortfolio().addStock(order.getStockName(), order.getQuantity());
        } else { // SELL
            user.getWallet().credit(totalAmount);
            user.getPortfolio().removeStock(order.getStockName(), order.getQuantity());
        }
    }

    private void processOpenOrders(String stockName) {
        int currentPrice = marketPrices.get(stockName);
        Iterator<Order> iterator = openOrders.iterator();

        while (iterator.hasNext()) {
            Order order = iterator.next();
            if (order.getStockName().equals(stockName)) {

                if (order.isFavorable(currentPrice)) {
                    // Double-check validity (wallet/portfolio might have changed since the order was placed)
                    if (order.isValid(currentPrice)) {
                        executeTrade(order, currentPrice);
                        order.setStatus(Status.FILLED);
                    } else {
                        order.setStatus(Status.REJECTED);
                    }
                    iterator.remove(); // Clean up the open orders list
                }
            }
        }
    }
}
public class StockBrokerPlatform {


}
