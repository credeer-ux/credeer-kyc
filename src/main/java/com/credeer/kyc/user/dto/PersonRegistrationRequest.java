package com.credeer.kyc.user.dto;

import com.credeer.kyc.user.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.Date;

@Data
public class PersonRegistrationRequest {
    
    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name must be less than 50 characters")
    private String firstName;
    
    @Size(max = 50, message = "Middle name must be less than 50 characters")
    private String middleName;
    
    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name must be less than 50 characters")
    private String lastName;
    
    @NotBlank(message = "Date of birth is required")
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "Date of birth must be in format YYYY-MM-DD")
    private String dateOfBirth;
    
    @NotNull(message = "Gender is required")
    private Gender gender;
    
    @NotBlank(message = "Nationality is required")
    private String nationality;
    
    @Valid
    @NotNull(message = "Address information is required")
    private AddressDto address;
    
    @Valid
    @NotNull(message = "Contact information is required")
    private ContactDto contact;
    
    @Valid
    @NotNull(message = "Identity information is required")
    private IdentityDto identity;
    
    @Valid
    private EmploymentDto employment;
    
    @Data
    public static class AddressDto {
        @NotBlank(message = "Street address is required")
        private String street;
        
        @NotBlank(message = "Parish is required")
        private String parish;
        
        @NotBlank(message = "Country is required")
        private String country = "Jamaica";
    }
    
    @Data
    public static class ContactDto {
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;
        
        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "\\+1876\\d{7}|876\\d{7}|\\d{7}", 
                message = "Invalid Jamaica phone number format")
        private String phoneNumber;
    }
    
    @Data
    public static class IdentityDto {
        @NotNull(message = "ID type is required")
        private IDType idType;
        
        @Pattern(regexp = "\\d{9}", message = "TRN must be 9 digits")
        private String trn;
        
        @NotBlank(message = "ID number is required")
        private String idNumber;
        
        private Date expiryDate;
    }
    
    @Data
    public static class EmploymentDto {
        private String employerName;
        private String occupation;
        
        @Min(value = 0, message = "Annual income must be non-negative")
        private double annualIncome;
        
        @NotNull(message = "Employment status is required")
        private EmploymentStatus status;
    }
}