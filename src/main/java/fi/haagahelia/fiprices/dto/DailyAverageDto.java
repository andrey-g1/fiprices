package fi.haagahelia.fiprices.dto;

public class DailyAverageDto {
    private int year;
    private int month;
    private int day;
    private double average;

    public DailyAverageDto(int year, int month, int day, double average) {
        this.year = year;
        this.month = month;
        this.day = day;
        this.average = average;
    }

    public int getYear() { return year; }
    public int getMonth() { return month; }
    public int getDay() { return day; }
    public double getAverage() { return average; }
}