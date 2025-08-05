package com.medimon.controller;

import com.medimon.dto.request.SignInRequestDto;
import com.medimon.dto.response.SignInResponseDto;
import com.medimon.entity.Account;
import com.medimon.service.AuthService;
import jakarta.persistence.Access;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * AuthController handles authentication-related endpoints for the application. This includes
 * patient registration, physician registration, and sign-in functionality.
 */
@RestController
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8082"})
@RequestMapping("/auth")
public class AuthController {
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;
    @Autowired
    private AuthService registrationService;

    // not sure if needed, testing cause of cross origin stuff - remove later if it works without
    @RequestMapping(value = "/signin", method = RequestMethod.OPTIONS)
    public ResponseEntity<?> options() {
        logger.info("OPTIONS /auth/signin - Handling preflight request");
        return ResponseEntity.ok().build();
    }

    /**
     * Authenticates the user with the credentials.
     *
     * @param signinRequest {@link SignInRequestDto} containing user's username + password
     * @return {@link SignInResponseDto} with the JWT toke if the authentication was successful. If the
     * authentication fails, an error message is returned.
     */
    @PostMapping("/signin")
    public ResponseEntity<SignInResponseDto> signIn(@RequestBody SignInRequestDto signinRequest) {
        logger.info("POST /auth/signin - Attempting sign in for username: {}", signinRequest.getUsername());

        SignInResponseDto response = new SignInResponseDto();
        try {
            String token = authService.signIn(signinRequest);
            response.setToken(token);
            response.setExpirationTime("24Hr");
            response.setMessage("Successfully Signed In");

            Account account = authService.getAccountByUsername(signinRequest.getUsername());
            if (account != null) {
                response.setRole(account.getRole());
            }

            logger.info("POST /auth/signin - Successfully signed in user: {}", signinRequest.getUsername());
            return ResponseEntity.ok(response);

        } catch (BadCredentialsException | UsernameNotFoundException e) {
            logger.warn("POST /auth/signin - Invalid credentials for username: {}", signinRequest.getUsername());
            response.setToken(null);
            response.setExpirationTime(null);
            response.setMessage("Invalid username or password");
            return new ResponseEntity<>(response, HttpStatus.UNAUTHORIZED);

        } catch (Exception ex) {
            logger.error("POST /auth/signin - Unexpected error during sign in for username: {}", signinRequest.getUsername(), ex);
            response.setToken(null);
            response.setExpirationTime(null);
            response.setMessage("Unexpected error - Please try again");
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
