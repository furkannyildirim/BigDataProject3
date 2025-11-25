package com.example.posproducer.model;

public class Expense {
    private int userId;        // MySQL’den gelen personel ID
    private String dateTime;   // İşlemin yapıldığı tarih saat
    private String description; // Açıklama (market, sinema, yemek)
    private String type;       // Harcama tipi (food, entertainment, etc.)
    private int count;         // Adet (kaç tane ürün alındı)
    private double payment;    // Harcama tutarı (float 2 basamaklı)

    public Expense(int userId, String dateTime, String description, String type, int count, double payment) {
        this.userId = userId;
        this.dateTime = dateTime;
        this.description = description;
        this.type = type;
        this.count = count;
        this.payment = payment;
    }

    public Expense() {}

    // Getter & Setter metotları
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getDateTime() { return dateTime; }
    public void setDateTime(String dateTime) { this.dateTime = dateTime; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }

    public double getPayment() { return payment; }
    public void setPayment(double payment) { this.payment = payment; }

    @Override
    public String toString() {
        return "Expense{" +
                "userId=" + userId +
                ", dateTime='" + dateTime + '\'' +
                ", description='" + description + '\'' +
                ", type='" + type + '\'' +
                ", count=" + count +
                ", payment=" + payment +
                '}';
    }
}
