package com.example.project.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "emp")
public class Employee implements Serializable {


    @Id
    @Column(name = "EMPNO")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer empNo;

    @Column(name = "ENAME")
    private String name;

    @Column(name = "JOB")
    private String job;

    @Column(name = "MGR")
    private Integer managerId;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "HIREDATE")
    private LocalDate hireDate;

    @Column(name = "SAL")
    private Double salary;

    @Column(name = "COMM")
    private Double commission;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "DEPTNO")
    private Department  department;


    // Görsel dosya yolu (HDFS için)
    @Column(name = "IMAGE_PATH")
    private String imagePath;

}
