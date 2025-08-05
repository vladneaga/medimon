package com.medimon.service;

import com.medimon.dto.request.CreateAdminRequestDto;
import com.medimon.entity.Account;
import com.medimon.entity.User;
import com.medimon.repository.AccountRepository;
import com.medimon.repository.UserRepository;
import com.medimon.util.MyPasswordEncoderFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Date;
import java.util.List;

/**
 * Service class responsible for admin operations, especially for
 * creating and managing admins user accounts.
 */
@Service
@Transactional
public class AdminService {
    private final AccountRepository accountRepository;
    private final MyPasswordEncoderFactory myPasswordEncoderFactory;
    private final UserRepository userRepository;

    public AdminService(
            AccountRepository accountRepository,
            MyPasswordEncoderFactory myPasswordEncoderFactory,
            UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.myPasswordEncoderFactory = myPasswordEncoderFactory;
        this.userRepository = userRepository;
    }


    /**
     * Registers a new admin.
     * This involves creating both a {@link User} entity for personal details
     * and an {@link Account} entity for authentication purposes.
     *
     * @param req The {@link CreateAdminRequestDto} containing the details for the new admin.
     * @return The saved {@link Account} entity if registration is successful,
     * or {@code null} if input validation fails or a username already exists.
     */
    public Account registerAdmin(CreateAdminRequestDto req) {
        if (req.getUsername() == null
                || req.getPassword() == null
                || req.getFirstname() == null
                || req.getLastname() == null
                || req.getDateOfBirth() == null) {
            return null; // if enough time, turn to a exception
        }

        // 1. Check for existing username
        if (accountRepository.findByUsername(req.getUsername()).isPresent()) {
            return null; // if enough time, turn to a exception
        }

        // 1. Create Admin
        User admin = new User();
        admin.setFirstname(req.getFirstname());
        admin.setLastname(req.getLastname());
        admin.setDateOfBirth(req.getDateOfBirth());

        // 2. Create Account
        Account account = new Account();
        account.setUsername(req.getUsername());
        account.setPassword(myPasswordEncoderFactory.getInstance().encode(req.getPassword()));
        account.setCreationDate(Date.from(Instant.now()));
        account.setRole("ROLE_ADMIN");

        // 3. Set bidirectional links
        account.setUser(admin);
        admin.setAccount(account);

        // (due to CascadeType.ALL)
        return accountRepository.save(account);
    }

    /**
     * Retrieves a list of all registered admin users.
     * This fetches {@link User} entities that have an associated account with the "ROLE_ADMIN" role.
     *
     * @return A {@link List} of {@link User} entities representing administrators.
     */
    public List<User> getAdmins() {
        return userRepository.findAllByAccountRole("ROLE_ADMIN");
    }
}
