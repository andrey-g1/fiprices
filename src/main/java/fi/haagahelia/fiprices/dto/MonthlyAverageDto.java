package fi.haagahelia.fiprices.dto;

public class MonthlyAverageDto {

    private int year;
    private int month;
    private double averageCentsPerKwh;

    public MonthlyAverageDto(int year, int month, double averageCentsPerKwh) {
        this.year = year;
        this.month = month;
        this.averageCentsPerKwh = averageCentsPerKwh;
    }

    public int getYear() {
        return year;
    }

    public int getMonth() {
        return month;
    }

    public double getAverageCentsPerKwh() {
        return averageCentsPerKwh;
    }
}