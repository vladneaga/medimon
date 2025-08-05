package com.medimon.service;

import com.medimon.dto.request.CreateAdminRequestDto;
import com.medimon.dto.request.SignInRequestDto;
import com.medimon.entity.Account;
import com.medimon.entity.AccountDetails;
import com.medimon.repository.AccountRepository;
import com.medimon.security.AuthProviderImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * Service class responsible for handling authentication and authorization operations including user
 * registration, login, and token management.
 */
@Service
public class AuthService {

    private final JWTUtils jwtUtils;
    private final AccountDetailsService accountDetailsService;
    private final AuthProviderImpl authProvider;
    private final AdminService adminService;
    private final AccountRepository accountRepository;
    @Value("${admin.default.username}")
    private String defaultUsername;

    @Value("${admin.default.password}")
    private String defaultPassword;


    @Autowired
    public AuthService(
            JWTUtils jwtUtils,
            AccountDetailsService accountDetailsService,
            AuthProviderImpl authProvider, AdminService adminService, AccountRepository accountRepository) {
        this.jwtUtils = jwtUtils;
        this.accountDetailsService = accountDetailsService;
        this.authProvider = authProvider;
        this.adminService = adminService;
        this.accountRepository = accountRepository;
    }

    /**
     * Authenticates a user and generates a JWT token upon successful login.
     *
     * @param signinRequest the request containing login details
     * @return the generated JWT token if authentication is successful.
     */
    public String signIn(SignInRequestDto signinRequest) {
        var authentication =
                authProvider.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                signinRequest.getUsername(), signinRequest.getPassword()));
        AccountDetails accountDetails =
                (AccountDetails) accountDetailsService.loadUserByUsername(authentication.getName());
        return jwtUtils.generateToken(accountDetails);
    }

    /**
     * Initial setup for the application.
     * This method checks if a default admin account exists and registers it if not found.
     */
    public void setup() {
        CreateAdminRequestDto createAdminRequestDto = new CreateAdminRequestDto();
        if (accountRepository.findByUsername(defaultUsername).isEmpty()) {
            createAdminRequestDto.setUsername(defaultUsername);
            createAdminRequestDto.setFirstname(defaultPassword);
            createAdminRequestDto.setPassword("admin1");
            createAdminRequestDto.setLastname("admin1");
            createAdminRequestDto.setDateOfBirth(new Date());
            adminService.registerAdmin(createAdminRequestDto);
        }
    }

    /**
     * Gets an account for a specific username.
     *
     * @param username the username of the account
     * @return the corresponding {@link Account}
     */
    public Account getAccountByUsername(String username) {
        return accountRepository.findByUsername(username).orElse(null);
    }
}
