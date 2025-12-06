package com.credeer.kyc.user.service;

import com.credeer.kyc.user.*;
import com.credeer.kyc.user.dto.*;
import com.credeer.kyc.user.repository.PersonRepository;
import com.credeer.kyc.integration.service.KycVerificationOrchestrator;
import com.credeer.kyc.integration.dto.KycVerificationResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PersonService {
    
    private final PersonRepository personRepository;
    private final KycVerificationOrchestrator verificationOrchestrator;
    
    public PersonResponse registerPerson(PersonRegistrationRequest request) {
        log.info("Registering new person with TRN: {}", request.getIdentity().getTrn());
        
        // Check for duplicates
        validateUniqueConstraints(request);
        
        Person person = mapToPerson(request);
        person.setStatus(KYCStatus.PENDING); // Initial status
        
        Person savedPerson = personRepository.save(person);
        log.info("Person registered successfully with ID: {}", savedPerson.getId());
        
        return mapToResponse(savedPerson);
    }
    
    @Transactional(readOnly = true)
    public Optional<PersonResponse> getPersonById(Long id) {
        return personRepository.findById(id)
                .map(this::mapToResponse);
    }
    
    @Transactional(readOnly = true)
    public Optional<PersonResponse> getPersonByTrn(String trn) {
        return personRepository.findByTrn(trn)
                .map(this::mapToResponse);
    }
    
    @Transactional(readOnly = true)
    public List<PersonResponse> getPersonsByStatus(KYCStatus status) {
        return personRepository.findByStatus(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    
    @Transactional(readOnly = true)
    public Page<PersonResponse> getAllPersons(Pageable pageable) {
        return personRepository.findAll(pageable)
                .map(this::mapToResponse);
    }
    
    public PersonResponse updateKycStatus(Long personId, KYCStatusUpdateRequest request) {
        Person person = personRepository.findById(personId)
                .orElseThrow(() -> new RuntimeException("Person not found with ID: " + personId));
        
        log.info("Updating KYC status for person ID: {} to status: {}", personId, request.getKycStatus());
        
        person.setStatus(request.getKycStatus());
        
        if (request.getIdentityVerificationStatus() != null && person.getIdentity() != null) {
            person.getIdentity().setStatus(request.getIdentityVerificationStatus());
        }
        
        Person updatedPerson = personRepository.save(person);
        return mapToResponse(updatedPerson);
    }
    
    public CompletableFuture<KycVerificationResult> performFullVerification(Long personId) {
        Person person = personRepository.findById(personId)
                .orElseThrow(() -> new RuntimeException("Person not found with ID: " + personId));
        
        log.info("Starting full verification for person ID: {}", personId);
        
        return verificationOrchestrator.performFullVerification(person)
                .thenApply(result -> {
                    // Auto-update KYC status based on verification result
                    if (result.isFullyVerified()) {
                        person.setStatus(KYCStatus.VERIFIED);
                        if (person.getIdentity() != null) {
                            person.getIdentity().setStatus(VerificationStatus.VERIFIED);
                        }
                        personRepository.save(person);
                        log.info("Auto-updated person {} status to VERIFIED based on verification result", personId);
                    } else if (result.isPartiallyVerified()) {
                        person.setStatus(KYCStatus.PENDING);
                        if (person.getIdentity() != null) {
                            person.getIdentity().setStatus(VerificationStatus.PENDING);
                        }
                        personRepository.save(person);
                        log.info("Auto-updated person {} status to PENDING based on partial verification", personId);
                    } else if (result.hasFailed()) {
                        person.setStatus(KYCStatus.REJECTED);
                        if (person.getIdentity() != null) {
                            person.getIdentity().setStatus(VerificationStatus.REJECTED);
                        }
                        personRepository.save(person);
                        log.info("Auto-updated person {} status to REJECTED based on failed verification", personId);
                    }
                    
                    return result;
                });
    }
    
    public PersonResponse updatePersonDetails(Long personId, PersonRegistrationRequest request) {
        Person person = personRepository.findById(personId)
                .orElseThrow(() -> new RuntimeException("Person not found with ID: " + personId));
        
        log.info("Updating details for person ID: {}", personId);
        
        updatePersonFromRequest(person, request);
        Person updatedPerson = personRepository.save(person);
        
        return mapToResponse(updatedPerson);
    }
    
    @Transactional(readOnly = true)
    public KycStatistics getKycStatistics() {
        long totalPersons = personRepository.count();
        long verifiedCount = personRepository.countByStatus(KYCStatus.VERIFIED);
        long pendingCount = personRepository.countByStatus(KYCStatus.PENDING);
        long rejectedCount = personRepository.countByStatus(KYCStatus.REJECTED);
        
        return KycStatistics.builder()
                .totalPersons(totalPersons)
                .verifiedCount(verifiedCount)
                .pendingCount(pendingCount)
                .rejectedCount(rejectedCount)
                .build();
    }
    
    private void validateUniqueConstraints(PersonRegistrationRequest request) {
        // Check TRN uniqueness
        if (request.getIdentity().getTrn() != null) {
            personRepository.findByTrn(request.getIdentity().getTrn())
                    .ifPresent(p -> {
                        throw new RuntimeException("Person with TRN " + request.getIdentity().getTrn() + " already exists");
                    });
        }
        
        // Check ID number uniqueness
        personRepository.findByIdNumber(request.getIdentity().getIdNumber())
                .ifPresent(p -> {
                    throw new RuntimeException("Person with ID number " + request.getIdentity().getIdNumber() + " already exists");
                });
        
        // Check email uniqueness
        personRepository.findByEmail(request.getContact().getEmail())
                .ifPresent(p -> {
                    throw new RuntimeException("Person with email " + request.getContact().getEmail() + " already exists");
                });
    }
    
    private Person mapToPerson(PersonRegistrationRequest request) {
        Person person = new Person();
        person.setFirstName(request.getFirstName());
        person.setMiddleName(request.getMiddleName());
        person.setLastName(request.getLastName());
        person.setDateOfBirth(request.getDateOfBirth());
        person.setGender(request.getGender());
        person.setNationality(request.getNationality());
        
        // Map Address
        Address address = new Address();
        address.setStreet(request.getAddress().getStreet());
        address.setParish(request.getAddress().getParish());
        address.setCountry(request.getAddress().getCountry());
        person.setAddress(address);
        
        // Map Contact
        Contact contact = new Contact();
        contact.setEmail(request.getContact().getEmail());
        contact.setPhoneNumber(request.getContact().getPhoneNumber());
        person.setContact(contact);
        
        // Map Identity
        Identity identity = new Identity();
        identity.setIdType(request.getIdentity().getIdType());
        identity.setTrn(request.getIdentity().getTrn());
        identity.setIdNumber(request.getIdentity().getIdNumber());
        identity.setExpiryDate(request.getIdentity().getExpiryDate());
        identity.setStatus(VerificationStatus.UNVERIFIED);
        person.setIdentity(identity);
        
        // Map Employment (if provided)
        if (request.getEmployment() != null) {
            Employment employment = new Employment();
            employment.setEmployerName(request.getEmployment().getEmployerName());
            employment.setOccupation(request.getEmployment().getOccupation());
            employment.setAnnualIncome(request.getEmployment().getAnnualIncome());
            employment.setStatus(request.getEmployment().getStatus());
            person.setEmployment(employment);
        }
        
        return person;
    }
    
    private void updatePersonFromRequest(Person person, PersonRegistrationRequest request) {
        person.setFirstName(request.getFirstName());
        person.setMiddleName(request.getMiddleName());
        person.setLastName(request.getLastName());
        person.setDateOfBirth(request.getDateOfBirth());
        person.setGender(request.getGender());
        person.setNationality(request.getNationality());
        
        // Update Address
        if (person.getAddress() != null) {
            person.getAddress().setStreet(request.getAddress().getStreet());
            person.getAddress().setParish(request.getAddress().getParish());
            person.getAddress().setCountry(request.getAddress().getCountry());
        }
        
        // Update Contact
        if (person.getContact() != null) {
            person.getContact().setEmail(request.getContact().getEmail());
            person.getContact().setPhoneNumber(request.getContact().getPhoneNumber());
        }
        
        // Update Employment
        if (request.getEmployment() != null && person.getEmployment() != null) {
            person.getEmployment().setEmployerName(request.getEmployment().getEmployerName());
            person.getEmployment().setOccupation(request.getEmployment().getOccupation());
            person.getEmployment().setAnnualIncome(request.getEmployment().getAnnualIncome());
            person.getEmployment().setStatus(request.getEmployment().getStatus());
        }
    }
    
    private PersonResponse mapToResponse(Person person) {
        return PersonResponse.builder()
                .id(person.getId())
                .firstName(person.getFirstName())
                .middleName(person.getMiddleName())
                .lastName(person.getLastName())
                .dateOfBirth(person.getDateOfBirth())
                .gender(person.getGender())
                .nationality(person.getNationality())
                .status(person.getStatus())
                .address(mapAddressToResponse(person.getAddress()))
                .contact(mapContactToResponse(person.getContact()))
                .identity(mapIdentityToResponse(person.getIdentity()))
                .employment(mapEmploymentToResponse(person.getEmployment()))
                .build();
    }
    
    private PersonResponse.AddressResponse mapAddressToResponse(Address address) {
        if (address == null) return null;
        return PersonResponse.AddressResponse.builder()
                .id(address.getId())
                .street(address.getStreet())
                .parish(address.getParish())
                .country(address.getCountry())
                .build();
    }
    
    private PersonResponse.ContactResponse mapContactToResponse(Contact contact) {
        if (contact == null) return null;
        return PersonResponse.ContactResponse.builder()
                .id(contact.getId())
                .email(contact.getEmail())
                .phoneNumber(contact.getPhoneNumber())
                .build();
    }
    
    private PersonResponse.IdentityResponse mapIdentityToResponse(Identity identity) {
        if (identity == null) return null;
        return PersonResponse.IdentityResponse.builder()
                .id(identity.getId())
                .idType(identity.getIdType())
                .trn(identity.getTrn())
                .idNumber(identity.getIdNumber())
                .expiryDate(identity.getExpiryDate())
                .status(identity.getStatus())
                .build();
    }
    
    private PersonResponse.EmploymentResponse mapEmploymentToResponse(Employment employment) {
        if (employment == null) return null;
        return PersonResponse.EmploymentResponse.builder()
                .id(employment.getId())
                .employerName(employment.getEmployerName())
                .occupation(employment.getOccupation())
                .annualIncome(employment.getAnnualIncome())
                .status(employment.getStatus())
                .build();
    }
}