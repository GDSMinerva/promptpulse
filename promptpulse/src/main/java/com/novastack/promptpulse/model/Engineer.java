package com.novastack.promptpulse.model;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;

@Entity
@Table(name ="engineers") 
public class Engineer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id ;
    @Column(name = "full_name", nullable = false)
    private String fullName;
    @Column()
    private String team;
    @Column(name = "monthly_token_limit", nullable = false)
    private long monthlyTokenLimit ;
     
    private boolean active =true ;

    @ManyToMany
    @JoinTable(name = "engineer_models",
               joinColumns = @JoinColumn(name = "engineer_id"),
               inverseJoinColumns = @JoinColumn(name = "model_id"))
    private Set<LlmModel> models = new HashSet<>();

    @OneToMany(mappedBy = "engineer")
    private List<UsageLog> usageLogs = new ArrayList<>();

    public Engineer() {}

    public Engineer(String fullName, String team, long monthlyTokenLimit, boolean active) {
        this.fullName = fullName;
        this.team = team;
        this.monthlyTokenLimit = monthlyTokenLimit;
        this.active = active;
    }
    public long getId() {
        return id;
    }
    public void setId(long id) {
        this.id = id;
    }
    public String getFullName() {
        return fullName;
    }
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    public String getTeam() {
        return team;
    }
    public void setTeam(String team) {
        this.team = team;
    }
    public long getMonthlyTokenLimit() {
        return monthlyTokenLimit;
    }
    public void setMonthlyTokenLimit(long monthlyTokenLimit) {
        this.monthlyTokenLimit = monthlyTokenLimit;
    }
    public boolean isActive() {
        return active;
    }
    public void setActive(boolean active) {
        this.active = active;
    }
    


}
