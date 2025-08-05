package com.medimon.service;

import com.medimon.dto.request.CreatePhysicianRequestDto;

import com.medimon.entity.*;
import com.medimon.repository.AccountRepository;
import com.medimon.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * Service class for managing physician.
 * This includes creating, retrieving, updating, and deleting physician accounts.
 */
@Service
@Transactional
public class PhysicianService {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    @Autowired
    public PhysicianService(AccountRepository accountRepository, PasswordEncoder passwordEncoder,
                            UserRepository userRepository) {

        this.accountRepository = accountRepository;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    /**
     * Creates a new physician and an account. This involves creating a {@link User} entity
     * for personal details and an {@link Account} entity for authentication.
     *
     * @param dto The {@link CreatePhysicianRequestDto} containing the physician's details.
     * @return The saved {@link Account} entity if the physician is successfully created,
     * or {@code null} if required fields are missing or the username already exists.
     */
    public Account createPhysician(CreatePhysicianRequestDto dto) {
        if (dto.getUsername() == null
                || dto.getPassword() == null
                || dto.getFirstname() == null
                || dto.getLastname() == null
                || dto.getDateOfBirth() == null) {
            return null;
        }

        if (accountRepository.findByUsername(dto.getUsername()).isPresent()) {
            return null;
        }

        // Create Physician
        User physician = new User();
        physician.setFirstname(dto.getFirstname());
        physician.setLastname(dto.getLastname());
        physician.setDateOfBirth(dto.getDateOfBirth());

        // Create Account
        Account account = new Account();
        account.setUsername(dto.getUsername());
        account.setPassword(passwordEncoder.encode(dto.getPassword()));
        account.setCreationDate(new Date());
        account.setRole("ROLE_PHYSICIAN");

        // Set bidirectional links
        account.setUser(physician);
        physician.setAccount(account);
        return accountRepository.save(account);
    }

    /**
     * Edits the details of a physician.
     * This operation also handles changes to the associated account's username and password.
     *
     * @param physicianId The id of the physician to edit.
     * @param dto         The {@link CreatePhysicianRequestDto} containing the updated physician details.
     * @return The updated and saved {@link Account} entity of the physician,
     * or {@code null} if the physician is not found or the new username conflicts with an existing one.
     */
    public Account editPhysician(Long physicianId, CreatePhysicianRequestDto dto) {
        Optional<User> optionalPhysician = userRepository.findById(physicianId);
        if (optionalPhysician.isEmpty()) {
            return null;
        }
        User physician = optionalPhysician.get();

        if (dto.getUsername() != null) {
            if (!physician.getAccount().getUsername().equals(dto.getUsername())
                    && accountRepository.findByUsername(dto.getUsername()).isPresent()) {
                return null;
            }
        }

        if (dto.getFirstname() != null) {
            physician.setFirstname(dto.getFirstname());
        }
        if (dto.getLastname() != null) {
            physician.setLastname(dto.getLastname());
        }
        if (dto.getDateOfBirth() != null) {
            physician.setDateOfBirth(dto.getDateOfBirth());
        }

        Account account = physician.getAccount();
        if (dto.getUsername() != null) {
            account.setUsername(dto.getUsername());
        }
        if (dto.getPassword() != null) {
            account.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        return accountRepository.save(account);
    }

    /**
     * Finds a physician by their id.
     *
     * @param physicianId The id of the physician to find.
     * @return An {@link Optional} containing the {@link User} entity if found, or empty otherwise.
     */
    public Optional<User> findById(Long physicianId) {
        return userRepository.findById(physicianId);
    }

    /**
     * Retrieves a list of all registered physicians.
     *
     * @return a list of all {@link User} entities that are physicians.
     */
    public List<User> findAll() {
        return userRepository.findAllByAccountRole("ROLE_PHYSICIAN");
    }

    /**
     * Deletes a physician and their account details by the physician's id.
     *
     * @param physicianId The id of the physician to delete.
     * @return {@code true} if the physician and their account were successfully deleted,
     * {@code false} if the physician was not found.
     */
    public boolean deletePhysicianById(Long physicianId) {
        Optional<User> physicianOpt = userRepository.findById(physicianId);
        if (physicianOpt.isEmpty()) {
            return false;
        }

        Account account = physicianOpt.get().getAccount();
        accountRepository.delete(account);
        return true;
    }
}
