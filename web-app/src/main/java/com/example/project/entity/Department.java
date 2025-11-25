package com.example.project.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;

@Entity
@Data
@Table(name = "dept")
@NoArgsConstructor
@AllArgsConstructor
public class Department implements Serializable {

    @Id
    @Column(name = "DEPTNO")
    private Integer deptNo;

    @Column(name = "DNAME")
    private String name;

    @Column(name = "LOC")
    private String location;
}
