package com.medimon.security;

import com.medimon.entity.AccountDetails;
import com.medimon.service.AccountDetailsService;
import com.medimon.util.MyPasswordEncoderFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

/**
 * Custom implementation of the AuthenticationProvider interface that handles user authentication
 * using either email or phone number. It verifies user credentials against stored account details.
 */
@Service
@Component
public class AuthProviderImpl implements AuthenticationProvider {
    private final AccountDetailsService personDetailsService;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    public AuthProviderImpl(
            AccountDetailsService personDetailsService,
            MyPasswordEncoderFactory myPasswordEncoderFactory) {
        this.personDetailsService = personDetailsService;
        this.bCryptPasswordEncoder = myPasswordEncoderFactory.getInstance();
    }

    /**
     * Authenticates the user by checking their credentials. It allows users to log in using either an
     * email. The password is verified using BCrypt hashing.
     *
     * @param authentication the authentication request containing the user's credentials
     * @return a fully populated Authentication object if authentication is successful
     * @throws AuthenticationException if authentication fails, e.g., user not found or incorrect
     *                                 password
     */
    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {

        String username = authentication.getName();

        AccountDetails personDetails =
                (AccountDetails) personDetailsService.loadUserByUsername(username);
        String password = authentication.getCredentials().toString();
        if (!bCryptPasswordEncoder.matches(password, personDetails.getPassword())) {
            throw new BadCredentialsException("Incorrect password");
        }
        if (!personDetails.isAccountNonLocked()) {
            throw new BadCredentialsException("Account is blocked");
        }

        return new UsernamePasswordAuthenticationToken(
                personDetails, password, personDetails.getAuthorities());
        // list of user's rights

    }

    /**
     * Indicates whether this AuthenticationProvider supports the specified authentication class.
     *
     * @param authentication the class of the authentication object to check
     * @return true if this provider can process the authentication, false otherwise
     */
    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(UsernamePasswordAuthenticationToken.class);
    }
}
