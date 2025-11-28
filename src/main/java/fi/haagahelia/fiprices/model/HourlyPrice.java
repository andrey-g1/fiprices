package fi.haagahelia.fiprices.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "hourly_price")
public class HourlyPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Date of the price (Finnish date)
    private LocalDate date;

    // Hour of the day, 0–23 (we will later use 8–23)
    // 'hour' is a reserved word in some SQL dialects, so we rename the column
    @Column(name = "hour_of_day")
    private int hour;

    // Price in cents per kWh (you can choose any unit, just be consistent)
    private double priceCentsPerKwh;

    public HourlyPrice() {
    }

    public HourlyPrice(LocalDate date, int hour, double priceCentsPerKwh) {
        this.date = date;
        this.hour = hour;
        this.priceCentsPerKwh = priceCentsPerKwh;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getHour() {
        return hour;
    }

    public void setHour(int hour) {
        this.hour = hour;
    }

    public double getPriceCentsPerKwh() {
        return priceCentsPerKwh;
    }

    public void setPriceCentsPerKwh(double priceCentsPerKwh) {
        this.priceCentsPerKwh = priceCentsPerKwh;
    }

    @Override
    public String toString() {
        return "HourlyPrice{" +
                "id=" + id +
                ", date=" + date +
                ", hour=" + hour +
                ", priceCentsPerKwh=" + priceCentsPerKwh +
                '}';
    }
}