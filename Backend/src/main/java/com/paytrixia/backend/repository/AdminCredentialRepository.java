package com.paytrixia.backend.repository;

import com.paytrixia.backend.model.AdminCredential;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface AdminCredentialRepository extends MongoRepository<AdminCredential, String> {
    Optional<AdminCredential> findByEmailIgnoreCase(String email);
}
