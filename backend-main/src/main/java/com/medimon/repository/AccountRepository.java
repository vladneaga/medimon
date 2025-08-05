package com.medimon.repository;

import com.medimon.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for {@link Account} entities. Provides methods to find accounts by username,
 * email, or phone number.
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    /**
     * Finds an account by username.
     *
     * @param username the username to search for.
     * @return an Optional containing the account if found.
     */
    Optional<Account> findByUsername(String username);
}
