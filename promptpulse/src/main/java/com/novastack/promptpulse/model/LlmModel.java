package com.novastack.promptpulse.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name ="llm_models") 
public class LlmModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id ;
    @Column(name = "provider", nullable = false)
    private String provider;
    @Column(name ="model_name", nullable = false)
    private String modelName;
    
     
    private boolean active =true ;
    
    @ManyToMany(mappedBy = "models")
    private Set<Engineer> engineers = new HashSet<>();
    
    @OneToMany(mappedBy = "model")
    private List<UsageLog> usageLogs = new ArrayList<>();

    public LlmModel() {}

    public LlmModel(String provider, String modelName, boolean active) {
        this.provider = provider;
        this.modelName = modelName;
        this.active = active;}
    public long getId() {
        return id;
    }
    public void setId(long id) {
        this.id = id;
    }
    public String getProvider() {
        return provider;
    }
    public void setProvider(String provider) {
        this.provider = provider;
    }
    public String getModelName() {
        return modelName;
    }
    public void setModelName(String modelName) {
        this.modelName = modelName;
    }
    public boolean isActive() {
        return active;
    }
    public void setActive(boolean active) {
        this.active = active;
    }
    
}
