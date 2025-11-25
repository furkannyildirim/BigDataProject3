package com.example.posproducer.producer;

import com.example.posproducer.model.Expense;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import java.util.Random;

public class KafkaExpenseProducer {

    private static final String BOOTSTRAP_SERVERS = "localhost:9092";

    private static final String[] TOPICS = {
            "accounting",
            "research",
            "sales",
            "operations"
    };

    private static final int[] USER_IDS = {
            7369, 7499, 7521, 7566, 7654, 7698,
            7782, 7788, 7839, 7844, 7876, 7900,
            7902, 7934
    };

    private static final String[] DESCRIPTIONS = {
            "Market alışverişi", "Sinema bileti", "Restoran", "Online alışveriş",
            "Elektronik eşya", "Kitap", "Kırtasiye", "Kafe"
    };

    private static final String[] TYPES = {
            "food", "entertainment", "electronics", "other"
    };

    private static final Random RANDOM = new Random();
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) throws Exception {

        Properties props = new Properties();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, BOOTSTRAP_SERVERS);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());

        KafkaProducer<String, String> producer = new KafkaProducer<>(props);
        ObjectMapper mapper = new ObjectMapper();

        System.out.println("KafkaExpenseProducer başladı. Mesajlar Kafka'ya gönderiliyor...");

        Runtime.getRuntime().addShutdownHook(new Thread(producer::close));

        while (true) {
            String topic = TOPICS[RANDOM.nextInt(TOPICS.length)];

            Expense expense = generateRandomExpense();

            String json = mapper.writeValueAsString(expense);

            ProducerRecord<String, String> record =
                    new ProducerRecord<>(topic, String.valueOf(expense.getUserId()), json);

            producer.send(record);

            System.out.printf("Topic: %-11s | Sent: %s%n", topic, json);

            Thread.sleep(2000);
        }
    }

    private static Expense generateRandomExpense() {
        int userId = USER_IDS[RANDOM.nextInt(USER_IDS.length)];
        String dateTime = LocalDateTime.now().format(FORMATTER);
        String description = DESCRIPTIONS[RANDOM.nextInt(DESCRIPTIONS.length)];
        String type = TYPES[RANDOM.nextInt(TYPES.length)];
        int count = RANDOM.nextInt(5) + 1;
        double payment = Math.round((50 + RANDOM.nextDouble() * 450) * 100.0) / 100.0;

        return new Expense(userId, dateTime, description, type, count, payment);
    }
}
