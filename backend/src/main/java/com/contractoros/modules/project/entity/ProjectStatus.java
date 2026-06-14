package com.contractoros.modules.project.entity;



import com.contractoros.modules.auth.entity.User;

import jakarta.persistence.*;



import java.time.Instant;



@Entity

@Table(name = "project_statuses")

public class ProjectStatus {



    @Id

    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;



    @ManyToOne(fetch = FetchType.LAZY)

    @JoinColumn(name = "owner_id")

    private User owner;



    @Column(nullable = false, length = 100)

    private String name;



    private String color;



    @Column(name = "sort_order", nullable = false)

    private Integer sortOrder = 0;



    @Column(name = "is_system", nullable = false)

    private Boolean isSystem = false;



    @Column(name = "created_at", nullable = false, updatable = false)

    private Instant createdAt = Instant.now();



    public ProjectStatus() {

    }



    public Long getId() {

        return id;

    }



    public void setId(Long id) {

        this.id = id;

    }



    public User getOwner() {

        return owner;

    }



    public void setOwner(User owner) {

        this.owner = owner;

    }



    public String getName() {

        return name;

    }



    public void setName(String name) {

        this.name = name;

    }



    public String getColor() {

        return color;

    }



    public void setColor(String color) {

        this.color = color;

    }



    public Integer getSortOrder() {

        return sortOrder;

    }



    public void setSortOrder(Integer sortOrder) {

        this.sortOrder = sortOrder;

    }



    public Boolean getIsSystem() {

        return isSystem;

    }



    public void setIsSystem(Boolean isSystem) {

        this.isSystem = isSystem;

    }



    public Instant getCreatedAt() {

        return createdAt;

    }



    public void setCreatedAt(Instant createdAt) {

        this.createdAt = createdAt;

    }

}


