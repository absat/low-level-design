package questions.flipkartminutes.models;

import java.util.concurrent.locks.ReentrantLock;

public class Order {
    String id;
    String itemName;
    String customerId;
    public String partnerId;
    public OrderStatus status;
    long createdAt;

    private ReentrantLock lock = new ReentrantLock(); //Fine grained lock per order

    public Order(String id, String customerId, String itemName) {
        this.id = id;
        this.customerId = customerId;
        this.itemName = itemName;
        this.status = OrderStatus.PLACED;
        this.createdAt = System.currentTimeMillis();
    }

    public void lock(){
        lock.lock();
    }

    public void unlock(){
        lock.unlock();
    }

}
