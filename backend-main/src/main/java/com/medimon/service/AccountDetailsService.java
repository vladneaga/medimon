package com.medimon.service;

import com.medimon.entity.Account;
import com.medimon.entity.AccountDetails;
import com.medimon.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Service class that implements the UserDetailsService interface to load user-specific data from
 * the database for authentication and authorization.
 */
@Service
public class AccountDetailsService implements UserDetailsService {

    private final AccountRepository accountRepository;

    @Autowired
    public AccountDetailsService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    /**
     * Loads a user by their username. If no user is found, a UsernameNotFoundException is thrown.
     *
     * @param username the username of the user to be loaded
     * @return UserDetails object containing user information
     * @throws UsernameNotFoundException if the user is not found
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<Account> person = accountRepository.findByUsername(username);
        if (person.isEmpty()) throw new UsernameNotFoundException("User not found!");

        return new AccountDetails(person.get());
    }
}
