package com.jpmc.midascore.component;

import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.foundation.Incentive;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.repository.UserRepository;
import com.jpmc.midascore.repository.TransactionRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import jakarta.annotation.PostConstruct;

@Component
public class TransactionListener {

    @Value("${general.kafka-topic}")
    private String topicName;
    
    @Value("${incentive.api.url:http://localhost:8080/incentive}")
    private String incentiveApiUrl;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRecordRepository transactionRecordRepository;
    
    @Autowired
    private RestTemplate restTemplate;

    private int count = 0;

    @PostConstruct
    public void init() {
        System.out.println("✅ Transaction Listener initialized for topic: " + topicName);
    }

    @KafkaListener(topics = "${general.kafka-topic}", groupId = "midas-core-group")
    @Transactional
    public void listen(Transaction transaction) {
        System.out.println("\n📨 Processing transaction #" + (++count));
        System.out.println("   From: " + transaction.getSenderId());
        System.out.println("   To: " + transaction.getRecipientId());
        System.out.println("   Amount: " + transaction.getAmount());

        // Find sender and recipient
        UserRecord sender = userRepository.findById(transaction.getSenderId());
        UserRecord recipient = userRepository.findById(transaction.getRecipientId());

        // Validate transaction
        if (sender == null) {
            System.out.println("❌ Invalid: Sender ID " + transaction.getSenderId() + " not found");
            return;
        }

        if (recipient == null) {
            System.out.println("❌ Invalid: Recipient ID " + transaction.getRecipientId() + " not found");
            return;
        }

        if (sender.getBalance() < transaction.getAmount()) {
            System.out.println("❌ Invalid: Sender balance " + sender.getBalance() + 
                             " is less than amount " + transaction.getAmount());
            return;
        }

        // Process valid transaction
        System.out.println("✅ Valid transaction!");
        
        // Call Incentive API
        float incentiveAmount = 0;
        try {
            Incentive incentive = restTemplate.postForObject(
                incentiveApiUrl, 
                transaction, 
                Incentive.class
            );
            if (incentive != null) {
                incentiveAmount = incentive.getAmount();
            }
            System.out.println("   💰 Incentive received: " + incentiveAmount);
        } catch (Exception e) {
            System.out.println("   ⚠️ Incentive API call failed: " + e.getMessage());
        }

        // Update balances (incentive only goes to recipient)
        sender.setBalance(sender.getBalance() - transaction.getAmount());
        recipient.setBalance(recipient.getBalance() + transaction.getAmount() + incentiveAmount);

        // Save updated users
        userRepository.save(sender);
        userRepository.save(recipient);

        // Create and save transaction record with incentive
        TransactionRecord transactionRecord = new TransactionRecord(
            sender, recipient, transaction.getAmount(), incentiveAmount
        );
        transactionRecordRepository.save(transactionRecord);

        System.out.println("   New sender balance: " + sender.getBalance());
        System.out.println("   New recipient balance: " + recipient.getBalance());
        System.out.println("   Transaction recorded with incentive: " + incentiveAmount);
    }
}