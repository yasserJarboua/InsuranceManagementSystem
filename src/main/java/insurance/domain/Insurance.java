package insurance.domain;

import java.util.Date;

public abstract class Insurance {

    private String name;
    private double basePrice;
    private double price;
    private Date start;
    private Date end;

    public final void calculate() {
        price = basePrice * rateFactor();
    }

    protected abstract double rateFactor();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Price must not be negative");
        }
        this.basePrice = price;
        this.price = price;
    }

    public Date getStart() {
        return start;
    }

    public void setStart(Date start) {
        this.start = start;
    }

    public Date getEnd() {
        return end;
    }

    public void setEnd(Date end) {
        this.end = end;
    }
}
