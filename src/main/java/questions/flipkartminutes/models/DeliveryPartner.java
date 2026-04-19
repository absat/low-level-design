package questions.flipkartminutes.models;

public class DeliveryPartner {
    String id;
    public String name;
    public volatile boolean isAvailable = true;//volatile ensures visibility across threads
    public int deliveryCount = 0;
    public double totalRating = 0;

    public DeliveryPartner(String id, String name){
        this.id = id;
        this.name = name;
    }

    public double getAvgRating() {
        return deliveryCount == 0 ? 0 : totalRating/deliveryCount;
    }
}
