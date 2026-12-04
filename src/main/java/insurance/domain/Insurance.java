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
        return copy(start);
    }

    public void setStart(Date start) {
        this.start = copy(start);
    }

    public Date getEnd() {
        return copy(end);
    }

    public void setEnd(Date end) {
        this.end = copy(end);
    }

    private static Date copy(Date date) {
        return date == null ? null : new Date(date.getTime());
    }
}
