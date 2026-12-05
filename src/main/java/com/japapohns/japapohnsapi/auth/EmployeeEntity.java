package com.japapohns.japapohnsapi.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "EMPLOYEE")
public class EmployeeEntity {

    @Id
    @Column(name = "employeeID")
    private Integer id;

    @Column(name = "employeeUser")
    private String username;

    @Column(name = "employeePass")
    private String password;

    @Column(name = "isManager")
    private boolean manager;

    public EmployeeEntity() {
    }
}