package questions.flipkartminutes.service;

import questions.flipkartminutes.models.Customer;
import questions.flipkartminutes.models.DeliveryPartner;
import questions.flipkartminutes.models.Order;
import questions.flipkartminutes.models.OrderStatus;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;

public class FlipkartMinutesService {
    private final Map<String, Customer> customers = new ConcurrentHashMap<>();
    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final Map<String, DeliveryPartner> partners = new ConcurrentHashMap<>();

    //Order queue for those waiting for a partner
    private final BlockingQueue<String> orderQueue = new LinkedBlockingQueue<>();

    //Partner pool for those waiting for an order
    private final BlockingQueue<String> availablePartner = new LinkedBlockingQueue<>();

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    /* Onboarding*/

    public void onboardCustomer(String id, String name){
        customers.put(id, new Customer(id,name));
        System.out.println("[ONBOARD] Customer: " + name);
    }

    public void onboardPartner(String id, String name){
        partners.put(id, new DeliveryPartner(id,name));
        availablePartner.offer(id);
        System.out.println("[ONBOARD] Partner: " + name);
        tryAssign();
    }

    /* Ordering flow */

    /*Order Placement*/
    public String placeOrder(String customerId, String itemName){
        String orderId = UUID.randomUUID().toString();
        Order order = new Order(orderId, customerId, itemName);
        orders.put(orderId, order);
        orderQueue.offer(orderId);

        System.out.println("[CREATED] " + orderId + " for " + itemName);

        scheduler.schedule(() -> autoCancel(orderId), 30, TimeUnit.SECONDS);

        tryAssign();
        return orderId;
    }

    /*The Assignment logic(thread safe)*/
    private synchronized void tryAssign(){
        while(!orderQueue.isEmpty() && !availablePartner.isEmpty()){
            String orderId = orderQueue.peek();
            Order order = orders.get(orderId);
            order.lock();
            try {
                if (order.status == OrderStatus.PLACED) {
                    String partnerId = availablePartner.poll();
                    DeliveryPartner partner = partners.get(partnerId);
                    // THE DOUBLE CHECK: Is the partner still actually available?
                    if (partner != null && partner.isAvailable) {
                        partner.isAvailable = false; // LOCK them in
                        order.partnerId = partnerId;
                        order.status = OrderStatus.ASSIGNED;

                        orderQueue.poll(); // Finalize demand removal
                        System.out.println("[SUCCESS] " + orderId + " assigned to " + partnerId);
                    } else {
                        // Partner was in queue but became unavailable (e.g., went offline)
                        // We don't poll orderQueue, so we try the same order again in the next loop
                    }
                } else {
                    orderQueue.poll(); //cancelled order
                }
            } finally {
                order.unlock();
            }

        }
    }

    /* CANCELLATION */
    public void cancelOrder(String orderId){
        Order order = orders.get(orderId);
        if(orderId == null)
            return;

        order.lock();
        try {
            if(order.status == OrderStatus.PICKED_UP || order.status == OrderStatus.DELIVERED) {
                System.out.println("[REJECT] Cannot cancel " + orderId + " (Already picked up/delivered)");
                return;
            } else if(order.status == OrderStatus.ASSIGNED && order.partnerId != null){
                releasePartner(order.partnerId);
            }

            order.status = OrderStatus.CANCELLED;
            System.out.println("[CANCELLED] " + orderId);
            tryAssign(); // A partner might have become free
            //orderQueue.remove(orderId); not required as we removed cancelled orders as part of else logic in tryAssign
        } finally {
            order.unlock();
        }
    }

    /** FULFILLMENT **/
    public void pickUpOrder(String partnerId, String orderId) {
        Order order = orders.get(orderId);
        order.lock();
        try {
            if (order.status == OrderStatus.ASSIGNED && order.partnerId.equals(partnerId)) {
                order.status = OrderStatus.PICKED_UP;
                System.out.println("[PICKUP] Partner " + partnerId + " picked up " + orderId);
            }
        } finally { order.unlock(); }
    }

    public void completeOrder(String partnerId, String orderId, int rating) {
        Order order = orders.get(orderId);
        order.lock();
        try {
            if (order.status == OrderStatus.PICKED_UP) {
                order.status = OrderStatus.DELIVERED;
                DeliveryPartner p = partners.get(partnerId);
                p.deliveryCount++;
                p.totalRating+=rating;
                System.out.println("[DELIVERED] " + orderId + ". Rating: " + rating);
                releasePartner(partnerId);
            }
        } finally { order.unlock(); }
    }

    private void releasePartner(String partnerId){
        DeliveryPartner p = partners.get(partnerId);
        p.isAvailable = true;
        availablePartner.offer(partnerId);
    }

    private void autoCancel(String orderId){
        Order order = orders.get(orderId);
        if (order != null && (order.status == OrderStatus.PLACED || order.status == OrderStatus.ASSIGNED)) {
            System.out.println("[AUTO-CANCEL] Time exceeded for " + orderId);
            cancelOrder(orderId);
        }
    }

    public void showDashboard() {
        System.out.println("\n--- TOP PARTNERS DASHBOARD ---");
        partners.values().stream()
                .sorted((a,b) -> Double.compare(b.getAvgRating(), a.getAvgRating()))
                .limit(5)
                .forEach(p -> System.out.println(p.name + " | Rating: " + p.getAvgRating() + " | Jobs: " + p.deliveryCount));
        System.out.println("------------------------------\n");
    }

}
