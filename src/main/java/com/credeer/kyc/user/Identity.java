package com.credeer.kyc.user;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
@Entity
@Getter@Setter
public class Identity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Enumerated(EnumType.STRING)
    private IDType idType;
    private String trn;
    private String idNumber;
    private Date expiryDate;
    @Enumerated(EnumType.STRING)
    private VerificationStatus status;
}
