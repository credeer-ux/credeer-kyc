package com.credeer.kyc.user;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Entity
@Setter@Getter
public class Employment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    private String employerName;
    private String occupation;
    private double annualIncome;
    @Enumerated(EnumType.STRING)
    private EmploymentStatus status;
}
