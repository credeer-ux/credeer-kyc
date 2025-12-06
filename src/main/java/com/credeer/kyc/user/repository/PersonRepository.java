package com.credeer.kyc.user.repository;

import com.credeer.kyc.user.Person;
import com.credeer.kyc.user.KYCStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PersonRepository extends JpaRepository<Person, Long> {
    
    List<Person> findByStatus(KYCStatus status);
    
    @Query("SELECT p FROM Person p WHERE p.identity.trn = :trn")
    Optional<Person> findByTrn(@Param("trn") String trn);
    
    @Query("SELECT p FROM Person p WHERE p.identity.idNumber = :idNumber")
    Optional<Person> findByIdNumber(@Param("idNumber") String idNumber);
    
    @Query("SELECT p FROM Person p WHERE p.contact.email = :email")
    Optional<Person> findByEmail(@Param("email") String email);
    
    @Query("SELECT p FROM Person p WHERE p.firstName = :firstName AND p.lastName = :lastName AND p.dateOfBirth = :dateOfBirth")
    List<Person> findByNameAndDob(@Param("firstName") String firstName, 
                                  @Param("lastName") String lastName, 
                                  @Param("dateOfBirth") String dateOfBirth);
    
    @Query("SELECT COUNT(p) FROM Person p WHERE p.status = :status")
    Long countByStatus(@Param("status") KYCStatus status);
}