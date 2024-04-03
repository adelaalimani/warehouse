package com.adela.warehouse.user.auth;

import com.adela.warehouse.token.TokenType;
import com.adela.warehouse.user.User;
import com.adela.warehouse.user.UserRepository;
import com.adela.warehouse.user.request.ChangePasswordRequest;
import com.adela.warehouse.user.response.AuthenticationResponse;
import com.adela.warehouse.user.request.LoginRequest;
import com.adela.warehouse.user.request.PersistUserRequest;
import com.adela.warehouse.config.JwtService;
import com.adela.warehouse.token.Token;
import com.adela.warehouse.token.TokenRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.util.List;

@Service
public class AuthenticationService {

    private static final Logger LOGGER = LogManager.getLogger(AuthenticationService.class);

    private final UserRepository repository;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthenticationService(UserRepository repository, TokenRepository tokenRepository,
                                 PasswordEncoder passwordEncoder, JwtService jwtService, AuthenticationManager authenticationManager) {
        this.repository = repository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthenticationResponse registerUser(PersistUserRequest request) {
        //checks if a user with the given email from the request already exists or not
        boolean isAlreadyRegistered = repository.existsByEmail(request.getEmail());
        if (isAlreadyRegistered){
            throw new IllegalStateException(String.format("User with email %s already exists", request.getEmail()));
        }

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .build();

        User savedUser = repository.save(user);
        String jwtToken = jwtService.generateToken(user);

        LOGGER.info("Generated JWT token {}", jwtToken);

        saveUserToken(savedUser, jwtToken);
        LOGGER.info("User registered successfully: {}", request.getEmail());

        return AuthenticationResponse.builder()
                .accessToken(jwtToken)
                .build();
    }

    public AuthenticationResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        User user = repository.findByEmail(request.getEmail())
                .orElseThrow();
        String  jwtToken = jwtService.generateToken(user);
        revokeAllUserTokens(user);
        saveUserToken(user, jwtToken);
        return AuthenticationResponse.builder()
                .accessToken(jwtToken)
                .build();
    }

    public void changePassword(ChangePasswordRequest request, Principal connectedUser) {
        LOGGER.info("Changing password for user: {}", connectedUser.getName());

        User user = (User) ((UsernamePasswordAuthenticationToken) connectedUser).getPrincipal();
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new IllegalStateException("Wrong password");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        repository.save(user);
        LOGGER.info("Password changed successfully for user: {}", connectedUser.getName());
    }

    private void saveUserToken(User user, String jwtToken) {
        Token token = Token.builder()
                .user(user)
                .token(jwtToken)
                .tokenType(TokenType.BEARER)
                .expired(false)
                .revoked(false)
                .build();
        tokenRepository.save(token);
    }


    /****** finds all Valid Tokens for a User and then it revokes them ****/
    private void revokeAllUserTokens(User user) {
        List<Token> validUserTokens = tokenRepository.findAllValidTokenByUser(user.getId());
        if (validUserTokens.isEmpty())
            return;
        validUserTokens.forEach(token -> {
            token.setExpired(true);
            token.setRevoked(true);
        });
        tokenRepository.saveAll(validUserTokens);
    }
}
