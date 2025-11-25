package com.example.project.entity;

import lombok.Data;
import org.springframework.data.cassandra.core.mapping.Table;
import org.springframework.data.cassandra.core.mapping.Column;
import org.springframework.data.cassandra.core.mapping.PrimaryKey;

import java.io.Serializable;
import java.sql.Timestamp;

@Data
@Table("expenses")
public class Expense implements Serializable {
    @PrimaryKey
    @Column("user_id")
    private int userId;

    @Column("department")
    private String department;

    @Column("date_time")
    private Timestamp dateTime;

    @Column("count")
    private int count;

    @Column("description")
    private String description;

    @Column("payment")
    private double payment;

    @Column("type")
    private String type;
    // Boş Constructor (Spark için gerekli)
    public Expense() {}


}