package com.trafficanalysis.backend.service;

import com.trafficanalysis.backend.model.*;
import com.trafficanalysis.backend.repository.UserRepository;
import com.trafficanalysis.backend.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse register(AuthRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Bu kullanıcı adı zaten kullanılıyor");
        }
        if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Bu e-posta zaten kayıtlı");
        }
        validatePassword(request.getPassword());
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);
        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
        return new AuthResponse(token, user.getUsername(), user.getRole().name(), user.getId());
    }

    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Kullanıcı adı veya şifre hatalı"));

        if (!user.isActive()) {
            throw new RuntimeException("Bu hesap devre dışı bırakılmış");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Kullanıcı adı veya şifre hatalı");
        }
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
        return new AuthResponse(token, user.getUsername(), user.getRole().name(), user.getId());
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < 8) {
            throw new RuntimeException("Şifre en az 8 karakter olmalıdır.");
        }
        if (!password.matches(".*[A-Z].*")) {
            throw new RuntimeException("Şifre en az 1 büyük harf içermelidir.");
        }
        if (!password.matches(".*[0-9].*")) {
            throw new RuntimeException("Şifre en az 1 rakam içermelidir.");
        }
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
            throw new RuntimeException("Şifre en az 1 özel karakter içermelidir (!@#$%^&* vb.).");
        }
    }

    public void changePassword(String username, String currentPassword, String newPassword) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı."));
        if (!passwordEncoder.matches(currentPassword, user.getPassword()))
            throw new RuntimeException("Mevcut şifre hatalı.");
        validatePassword(newPassword);
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public java.util.Map<String, Object> getProfile(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı."));
        java.util.Map<String, Object> profile = new java.util.HashMap<>();
        profile.put("username", user.getUsername());
        profile.put("email",    user.getEmail() != null ? user.getEmail() : "");
        profile.put("role",     user.getRole());
        profile.put("createdAt", user.getCreatedAt() != null ? user.getCreatedAt().toString() : "");
        return profile;
    }
}