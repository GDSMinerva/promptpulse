package com.novastack.promptpulse.model;

import java.sql.Date;
import java.time.LocalDateTime;

import javax.xml.crypto.Data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name ="usage_logs") 
public class UsageLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id ;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "engineer_id")
    private Engineer engineer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "model_id")
    private LlmModel model;

    @Column(name = "input_tokens")
    private long inputTokens;
    @Column(name = "output_tokens")
    private long outputTokens;
    @Column(name ="purpose")
    private String purpose;
    @Column(name = "used_at")
    private LocalDateTime usedAt ;
     
    public UsageLog() {}

    public UsageLog(Engineer engineer, LlmModel model, long inputTokens,
                    long outputTokens, String purpose, LocalDateTime usedAt) {
        this.engineer = engineer;
        this.model = model;
        this.inputTokens = inputTokens;
        this.outputTokens = outputTokens;
        this.purpose = purpose;
        this.usedAt = usedAt;
    }
    public long getId() {
        return id;
    }
    public void setId(long id) {
        this.id = id;
    }
    public Engineer getEngineer() {
        return engineer;
    }
    public void setEngineer(Engineer engineer) {
        this.engineer = engineer;
    }
    public LlmModel getModel() {
        return model;
    }
    public void setModel(LlmModel model) {
        this.model = model;
    }
    public long getInputTokens() {
        return inputTokens;
    }
    public void setInputTokens(long inputTokens) {
        this.inputTokens = inputTokens;
    }
    public long getOutputTokens() {
        return outputTokens;
    }
    public void setOutputTokens(long outputTokens) {
        this.outputTokens = outputTokens;
    }
    public String getPurpose() {
        return purpose;
    }
    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }
    public LocalDateTime getUsedAt() {
        return usedAt;
    }
    public void setUsedAt(LocalDateTime usedAt) {
        this.usedAt = usedAt;
    }
    
    
}
