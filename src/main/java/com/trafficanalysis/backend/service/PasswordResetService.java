package com.trafficanalysis.backend.service;

import com.trafficanalysis.backend.model.PasswordResetToken;
import com.trafficanalysis.backend.model.User;
import com.trafficanalysis.backend.repository.PasswordResetTokenRepository;
import com.trafficanalysis.backend.repository.UserRepository;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class PasswordResetService {

    private final PasswordResetTokenRepository tokenRepo;
    private final UserRepository userRepo;
    private final JavaMailSender mailSender;
    private final PasswordEncoder passwordEncoder;
    private final String frontendUrl;
    private final String fromEmail;

    public PasswordResetService(
            PasswordResetTokenRepository tokenRepo,
            UserRepository userRepo,
            JavaMailSender mailSender,
            PasswordEncoder passwordEncoder,
            @Value("${app.frontend-url}") String frontendUrl,
            @Value("${spring.mail.username}") String fromEmail) {
        this.tokenRepo = tokenRepo;
        this.userRepo = userRepo;
        this.mailSender = mailSender;
        this.passwordEncoder = passwordEncoder;
        this.frontendUrl = frontendUrl;
        this.fromEmail = fromEmail;
    }

    @Transactional
    public void requestReset(String email) {
        Optional<User> userOpt = userRepo.findByEmail(email);
        if (userOpt.isEmpty()) {
            return; 
        }

        tokenRepo.deleteByEmail(email);

        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = new PasswordResetToken(
                token,
                email,
                LocalDateTime.now().plusHours(1)
        );
        tokenRepo.save(resetToken);

        sendResetEmail(email, token);
    }

    private void sendResetEmail(String to, String token) {
        try {
            String resetLink = frontendUrl + "/reset-password?token=" + token;

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject("NYC Trafik Risk - Şifre Sıfırlama");

            String htmlBody = """
                <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px;">
                    <h2 style="color: #1a73e8;">Şifre Sıfırlama Talebi</h2>
                    <p>Merhaba,</p>
                    <p>NYC Trafik Risk Analizi hesabınız için şifre sıfırlama talebi aldık.</p>
                    <p>Yeni şifrenizi belirlemek için aşağıdaki bağlantıya tıklayın:</p>
                    <p style="margin: 30px 0;">
                        <a href="%s" style="background-color: #1a73e8; color: white; padding: 12px 24px; text-decoration: none; border-radius: 6px; display: inline-block;">Şifremi Sıfırla</a>
                    </p>
                    <p style="color: #666; font-size: 14px;">Bu bağlantı 1 saat boyunca geçerlidir.</p>
                    <p style="color: #666; font-size: 14px;">Eğer bu talebi siz yapmadıysanız bu maili görmezden gelebilirsiniz.</p>
                    <hr style="border: none; border-top: 1px solid #eee; margin: 30px 0;">
                    <p style="color: #999; font-size: 12px;">NYC Trafik Kaza Risk Analizi · Işık Üniversitesi YBS Bitirme Projesi</p>
                </div>
                """.formatted(resetLink);

            helper.setText(htmlBody, true);
            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Mail gönderilemedi: " + e.getMessage(), e);
        }
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepo.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Geçersiz token"));

        if (!resetToken.isValid()) {
            throw new RuntimeException("Token süresi dolmuş veya kullanılmış");
        }

        validatePassword(newPassword);

        User user = userRepo.findByEmail(resetToken.getEmail())
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepo.save(user);

        resetToken.setUsed(true);
        tokenRepo.save(resetToken);
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < 8)
            throw new RuntimeException("Şifre en az 8 karakter olmalıdır.");
        if (!password.matches(".*[A-Z].*"))
            throw new RuntimeException("Şifre en az 1 büyük harf içermelidir.");
        if (!password.matches(".*[0-9].*"))
            throw new RuntimeException("Şifre en az 1 rakam içermelidir.");
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*"))
            throw new RuntimeException("Şifre en az 1 özel karakter içermelidir (!@#$%^&* vb.).");
    }
}