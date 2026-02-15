package com.jpmc.midascore.entity;

import com.jpmc.midascore.entity.UserRecord;
import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "transaction_records")
public class TransactionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "sender_id", nullable = false)
    private UserRecord sender;

    @ManyToOne
    @JoinColumn(name = "recipient_id", nullable = false)
    private UserRecord recipient;

    @Column(nullable = false)
    private Float amount;

    @Column(nullable = false)
    private Date timestamp;

    
    // Add this field
    @Column(nullable = false)
    private Float incentive;
    
    public TransactionRecord() {}
    
    // Update constructor
    public TransactionRecord(UserRecord sender, UserRecord recipient, Float amount, Float incentive) {
        this.sender = sender;
        this.recipient = recipient;
        this.amount = amount;
        this.incentive = incentive;
        this.timestamp = new Date();
    }

    // Add getter/setter
    public Float getIncentive() { return incentive; }
    public void setIncentive(Float incentive) { this.incentive = incentive; }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public UserRecord getSender() { return sender; }
    public void setSender(UserRecord sender) { this.sender = sender; }
    
    public UserRecord getRecipient() { return recipient; }
    public void setRecipient(UserRecord recipient) { this.recipient = recipient; }
    
    public Float getAmount() { return amount; }
    public void setAmount(Float amount) { this.amount = amount; }
    
    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
}