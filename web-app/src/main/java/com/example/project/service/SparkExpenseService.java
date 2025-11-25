package com.example.project.service;

import com.example.project.entity.Expense;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.Encoders;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.Serializable;
import java.util.HashMap;
import java.util.List;

// YENİ EKLENEN IMPORT: Tarih dönüşümü için gerekli
import static org.apache.spark.sql.functions.col;
import static org.apache.spark.sql.functions.sum;
import static org.apache.spark.sql.functions.to_timestamp;

@Service
public class SparkExpenseService implements Serializable {

    private SparkSession spark;

    private static final String KEYSPACE = "expense_ks";
    private static final String TABLE = "expenses";

    @PostConstruct
    public void init() {
        this.spark = SparkSession.builder()
                .appName("ExpenseSystem")
                .master("local[*]")
                .config("spark.cassandra.connection.host", "127.0.0.1")
                .config("spark.cassandra.connection.port", "9042")
                .getOrCreate();
    }

    public double calculateTotalExpense(int userId) {
        Dataset<Row> df = loadExpensesFromCassandra();

        Dataset<Row> result = df.filter(col("userId").equalTo(userId))
                .agg(sum("payment"));

        Row firstRow = result.first();
        if (firstRow == null || firstRow.get(0) == null) {
            return 0.0;
        }
        return firstRow.getDouble(0);
    }

    public List<Expense> getExpensesForUser(int userId) {
        Dataset<Row> df = loadExpensesFromCassandra();

        return df.filter(col("userId").equalTo(userId))
                .as(Encoders.bean(Expense.class))
                .collectAsList();
    }

    // GÜNCELLENEN KISIM BURASI
    private Dataset<Row> loadExpensesFromCassandra() {
        return spark.read()
                .format("org.apache.spark.sql.cassandra")
                .options(new HashMap<String, String>() {{
                    put("keyspace", KEYSPACE);
                    put("table", TABLE);
                }})
                .load()
                // 1. ADIM: "user_id" ismini "userId" yap
                .withColumnRenamed("user_id", "userId")

                // 2. ADIM (KRİTİK): Cassandra'dan String gelen "date_time" sütununu
                // gerçek bir TIMESTAMP verisine dönüştür ve adını "dateTime" yap.
                // drop("date_time") ile eskisini siliyoruz ki karışıklık olmasın.
                .withColumn("dateTime", to_timestamp(col("date_time")))
                .drop("date_time");
    }
}