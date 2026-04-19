package questions.flipkartminutes;

import questions.flipkartminutes.service.FlipkartMinutesService;

public class Driver {
    public static void main(String[] args) throws InterruptedException {
        FlipkartMinutesService fm = new FlipkartMinutesService();

        // 1. Onboarding
        fm.onboardCustomer("C1", "Abhishek");
        fm.onboardPartner("P1", "Partner_A");
        fm.onboardPartner("P2", "Partner_B");

        // 2. Scenario: Success Flow
        String o1 = fm.placeOrder("C1", "Iphone 15");
        fm.pickUpOrder("P1", o1);
        fm.completeOrder("P1", o1, 5);

        // 3. Scenario: Queueing (3 orders for 2 partners)
        String o2 = fm.placeOrder("C1", "Laptop");  // Assigned to P2
        String o3 = fm.placeOrder("C1", "Watch");   // Assigned to P1 (just finished o1)
        String o4 = fm.placeOrder("C1", "Charger"); // Will QUEUE

        // 4. Scenario: Cancellation & Auto-Reassignment
        // Cancel o2 -> Partner P2 becomes free -> P2 should automatically get o4 from queue
        Thread.sleep(500); // Small delay to let threads process
        fm.cancelOrder(o2);

        // 5. Final Status
        fm.showDashboard();
    }
}