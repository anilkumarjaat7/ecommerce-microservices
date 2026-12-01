package com.p1.service;



import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.p1.dto.AuthResponse;
import com.p1.dto.LoginRequest;
import com.p1.dto.RegisterRequest;
import com.p1.entity.AuthUser;
import com.p1.enums.Role;
import com.p1.repository.AuthUserRepository;



@Service
public class AuthService {

    private final AuthUserRepository userRepository;

    private final RedisTokenStore tokenStore;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    private final JavaMailSender mailSender;

    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.jwt.refresh-expiration}")
    private long refreshExpiration;

    @Value("${app.otp.expiration-seconds:300}")
    private long otpExpirationSeconds;

    @Value("${app.mail.from}")
    private String mailFrom;

    public AuthService(
            AuthUserRepository userRepository,
            RedisTokenStore tokenStore,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            JavaMailSender mailSender) {

        this.userRepository = userRepository;
        this.tokenStore = tokenStore;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.mailSender = mailSender;
    }

    // REGISTER

    @Transactional
    public void register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email already registered");
        }

        AuthUser user = new AuthUser();

        user.setEmail(email);
        user.setPassword(
                passwordEncoder.encode(request.getPassword()));

        // Public registration always creates USER.
        user.setRole(Role.USER);
        userRepository.save(user);

        String otp = String.format("%06d", secureRandom.nextInt(1_000_000));
        tokenStore.storeOtpHash(
                email,
                passwordEncoder.encode(otp),
                Duration.ofSeconds(otpExpirationSeconds));

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailFrom);
        message.setTo(email);
        message.setSubject("Verify your email");
        message.setText("Your email verification OTP is " + otp
                + ". It expires in 5 minutes.");
        mailSender.send(message);
    }

    @Transactional
    public void verifyEmail(String emailAddress, String otp) {
        String email = emailAddress.trim().toLowerCase();
        AuthUser user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid email or OTP"));

        String storedOtpHash = tokenStore.getOtpHash(email);

        if (storedOtpHash == null
                || !passwordEncoder.matches(otp, storedOtpHash)) {
            throw new IllegalArgumentException("Invalid or expired OTP");
        }

        user.setEmailVerified(true);
        userRepository.save(user);
        tokenStore.deleteOtpHash(email);
    }

    // LOGIN

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        AuthUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid email or password"));

        if (!user.isEmailVerified()) {
            throw new IllegalArgumentException("Please verify your email before logging in");
        }

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.getPassword()
                )
        );

        return createTokens(user);
    }


    
    
    // GENERATE ACCESS + REFRESH TOKEN

    private AuthResponse createTokens(AuthUser user) {

        String accessToken = jwtService.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        String refreshToken = generateRefreshToken();

        tokenStore.storeRefreshToken(
                hashToken(refreshToken),
                user.getId(),
                Duration.ofMillis(refreshExpiration));

        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                jwtService.getExpiration(),
                user.getEmail(),
                user.getRole().name()
        );
    }

    // REFRESH TOKEN

    @Transactional
    public AuthResponse refresh(String rawToken) {

        String tokenHash = hashToken(rawToken);

        String userId = tokenStore.consumeRefreshToken(tokenHash);
        if (userId == null) {
            throw new IllegalArgumentException(
                    "Invalid or expired refresh token");
        }

        AuthUser user = userRepository.findById(Long.parseLong(userId))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid refresh token"));

        if (!user.isEmailVerified()) {
            throw new IllegalArgumentException(
                    "Please verify your email before logging in");
        }

        if (!user.isEnabled()) {
            throw new IllegalArgumentException(
                    "User account is disabled");
        }

        return createTokens(user);
    }

    // LOGOUT

    @Transactional
    public void logout(String rawToken) {

        String tokenHash = hashToken(rawToken);

        tokenStore.deleteRefreshToken(tokenHash);
    }

    // GENERATE SECURE RANDOM TOKEN

    private String generateRefreshToken() {

        byte[] bytes = new byte[64];

        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    // HASH REFRESH TOKEN

    private String hashToken(String token) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder()
                    .encodeToString(hash);

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Unable to hash refresh token", e);
        }
    }
}