package com.contractoros.modules.auth.entity;



import com.contractoros.common.entity.AuditableEntity;

import com.contractoros.modules.role.entity.Role;

import jakarta.persistence.*;



import java.util.HashSet;

import java.util.Set;



@Entity

@Table(name = "users")

public class User extends AuditableEntity {



    @Id

    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;



    @Column(nullable = false, unique = true)

    private String email;



    @Column(name = "password_hash", nullable = false)

    private String passwordHash;



    @Column(name = "first_name", nullable = false)

    private String firstName;



    @Column(name = "last_name", nullable = false)

    private String lastName;



    private String phone;



    @Column(name = "company_name")

    private String companyName;



    @Column(nullable = false)

    private Boolean enabled = true;



    @ManyToMany(fetch = FetchType.EAGER)

    @JoinTable(

            name = "user_roles",

            joinColumns = @JoinColumn(name = "user_id"),

            inverseJoinColumns = @JoinColumn(name = "role_id")

    )

    private Set<Role> roles = new HashSet<>();



    public User() {

    }



    public Long getId() {

        return id;

    }



    public void setId(Long id) {

        this.id = id;

    }



    public String getEmail() {

        return email;

    }



    public void setEmail(String email) {

        this.email = email;

    }



    public String getPasswordHash() {

        return passwordHash;

    }



    public void setPasswordHash(String passwordHash) {

        this.passwordHash = passwordHash;

    }



    public String getFirstName() {

        return firstName;

    }



    public void setFirstName(String firstName) {

        this.firstName = firstName;

    }



    public String getLastName() {

        return lastName;

    }



    public void setLastName(String lastName) {

        this.lastName = lastName;

    }



    public String getPhone() {

        return phone;

    }



    public void setPhone(String phone) {

        this.phone = phone;

    }



    public String getCompanyName() {

        return companyName;

    }



    public void setCompanyName(String companyName) {

        this.companyName = companyName;

    }



    public Boolean getEnabled() {

        return enabled;

    }



    public void setEnabled(Boolean enabled) {

        this.enabled = enabled;

    }



    public Set<Role> getRoles() {

        return roles;

    }



    public void setRoles(Set<Role> roles) {

        this.roles = roles;

    }

}


