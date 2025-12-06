package com.credeer.kyc.user.dto;

import com.credeer.kyc.user.*;
import lombok.Data;
import lombok.Builder;

import java.util.Date;

@Data
@Builder
public class PersonResponse {
    private Long id;
    private String firstName;
    private String middleName;
    private String lastName;
    private String dateOfBirth;
    private Gender gender;
    private String nationality;
    private KYCStatus status;
    private AddressResponse address;
    private ContactResponse contact;
    private IdentityResponse identity;
    private EmploymentResponse employment;
    
    @Data
    @Builder
    public static class AddressResponse {
        private Long id;
        private String street;
        private String parish;
        private String country;
    }
    
    @Data
    @Builder
    public static class ContactResponse {
        private Long id;
        private String email;
        private String phoneNumber;
    }
    
    @Data
    @Builder
    public static class IdentityResponse {
        private Long id;
        private IDType idType;
        private String trn;
        private String idNumber;
        private Date expiryDate;
        private VerificationStatus status;
    }
    
    @Data
    @Builder
    public static class EmploymentResponse {
        private Long id;
        private String employerName;
        private String occupation;
        private double annualIncome;
        private EmploymentStatus status;
    }
}