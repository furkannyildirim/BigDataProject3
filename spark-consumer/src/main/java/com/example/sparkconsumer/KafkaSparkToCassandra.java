package com.example.sparkconsumer;

import org.apache.spark.sql.*;
import org.apache.spark.sql.streaming.StreamingQuery;
import org.apache.spark.sql.streaming.StreamingQueryException;
import org.apache.spark.sql.types.StructType;

import java.util.concurrent.TimeoutException;

import static org.apache.spark.sql.functions.*;

public class KafkaSparkToCassandra {

    public static void main(String[] args) throws StreamingQueryException, TimeoutException {

        // 1) SparkSession
        SparkSession spark = SparkSession.builder()
                .appName("KafkaSparkToCassandra")
                .master("local[*]")
                // Cassandra bağlantı ayarları
                .config("spark.cassandra.connection.host", "localhost")
                .config("spark.cassandra.connection.port", "9042")
                .getOrCreate();

        spark.sparkContext().setLogLevel("WARN");

        // 2) Kafka'dan stream oku
        Dataset<Row> kafkaDf = spark
                .readStream()
                .format("kafka")
                .option("kafka.bootstrap.servers", "localhost:9092")
                .option("subscribe", "accounting,research,sales,operations")
                .option("startingOffsets", "earliest")
                .load();

        // key: string, value: json, topic: department
        Dataset<Row> baseDf = kafkaDf
                .selectExpr(
                        "CAST(key AS STRING) as key",
                        "CAST(value AS STRING) as json",
                        "topic as department"
                );

        // 3) JSON şemasını tanımla
        StructType expenseSchema = new StructType()
                .add("userId", "int")
                .add("dateTime", "string")
                .add("description", "string")
                .add("type", "string")
                .add("count", "int")
                .add("payment", "double");

        // 4) JSON'u kolonlara aç
        Dataset<Row> parsedDf = baseDf
                .withColumn("data", functions.from_json(col("json"), expenseSchema))
                .select(
                        col("data.userId").alias("user_id"),
                        col("data.dateTime").alias("date_time"),
                        col("data.description"),
                        col("data.type"),
                        col("data.count"),
                        col("data.payment"),
                        col("department")
                );

        // 5) Her micro-batch'i Cassandra'ya yaz
        StreamingQuery query = parsedDf
                .writeStream()
                .foreachBatch((batchDf, batchId) -> {
                    System.out.println("==== Batch " + batchId + " Cassandra'ya yazılıyor ====");
                    batchDf.write()
                            .format("org.apache.spark.sql.cassandra")
                            .option("keyspace", "expense_ks")
                            .option("table", "expenses")
                            .mode(SaveMode.Append)
                            .save();
                })
                .outputMode("update") // ya da "append"
                .start();

        query.awaitTermination();
    }
}
