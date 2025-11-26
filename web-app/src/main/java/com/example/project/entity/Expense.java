package com.example.project.entity;

import lombok.Data; // Lombok kullanıyorsan kalsın, yoksa Getter/Setter ekle
import java.io.Serializable;
import java.sql.Timestamp;

// DİKKAT: Tüm @Table, @Column, @PrimaryKey silindi.
// Çünkü artık bu sınıfı veritabanıyla Spring değil, SPARK eşleştiriyor.

@Data
public class Expense implements Serializable {

    private int userId;      // Spark bunu "user_id" ile eşleştirecek (Service'de ayarladık)
    private String department;
    private Timestamp dateTime; // Spark bunu "date_time" ile eşleştirecek
    private int count;
    private String description;
    private double payment;
    private String type;

    // Boş Constructor (Spark için gerekli)
    public Expense() {}
}