package com.trafficanalysis.backend;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@EnableScheduling
public class BackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(BackendApplication.class, args);
	}

	
	@Bean
	public ApplicationRunner initAdmin(
			com.trafficanalysis.backend.repository.UserRepository userRepository,
			PasswordEncoder encoder) {
		return args -> {
			if (!userRepository.existsByUsername("admin")) {
				String adminPassword = System.getenv("ADMIN_PASSWORD");
				if (adminPassword == null || adminPassword.isBlank()) {
					adminPassword = "Admin@2026!";
				}
				com.trafficanalysis.backend.model.User admin =
					new com.trafficanalysis.backend.model.User();
				admin.setUsername("admin");
				admin.setEmail("admin@nyc-traffic.com");
				admin.setPassword(encoder.encode(adminPassword));
				admin.setRole(com.trafficanalysis.backend.model.Role.ADMIN);
				userRepository.save(admin);
				System.out.println(
					"[DEMO] Varsayılan admin hesabı oluşturuldu. " +
					"Kullanıcı: admin — Şifre env:ADMIN_PASSWORD veya Admin@2026! " +
					"(Üretimde ADMIN_PASSWORD değişkenini ayarlayın)"
				);
			}
		};
	}

}