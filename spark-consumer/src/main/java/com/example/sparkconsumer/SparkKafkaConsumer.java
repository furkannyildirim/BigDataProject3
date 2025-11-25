package com.example.sparkconsumer;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;

public class SparkKafkaConsumer {

    public static void main(String[] args) throws Exception{

        // 1️⃣ Spark oturumu
        SparkSession spark = SparkSession.builder()
                .appName("KafkaSparkConsumer") // uygulama adı
                .master("local[*]") // laptopta çalıştığımız için local
                .getOrCreate();

        // 2️⃣ Kafka'dan veri okuma
        Dataset<Row> kafkaDF = spark
                .readStream()  // sürekli okuma (streaming)
                .format("kafka")
                .option("kafka.bootstrap.servers", "localhost:9092")
                .option("subscribe", "accounting,research,sales,operations") // tüm topicler
                .load();

        // 3️⃣ Kafka mesajı sadece "value" kolonundan geliyor (binary)
        Dataset<Row> stringDF = kafkaDF
                .selectExpr("CAST(value AS STRING) as json_string");

        // 4️⃣ Konsola yazdır (Şimdilik sadece ekrana basıyoruz)
        stringDF.writeStream()
                .format("console")
                .option("truncate", "false") // uzun mesajları kesme
                .start()
                .awaitTermination();
    }
}
