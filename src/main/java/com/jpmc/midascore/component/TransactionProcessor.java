package com.jpmc.midascore.component;

import com.jpmc.midascore.foundation.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class TransactionProcessor {

    @Autowired
    private KafkaTemplate<String, Transaction> kafkaTemplate;

    @Value("${general.kafka-topic}")
    private String kafkaTopic;

    public void sendTransaction(Transaction transaction) {
        kafkaTemplate.send(kafkaTopic, transaction);
        System.out.println("Sent transaction: " + transaction);
    }
}
