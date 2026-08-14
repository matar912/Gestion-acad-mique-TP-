package sn.supdeco.gestion_academique.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/css/**", "/js/**", "/login").permitAll()

                // Admin uniquement
                .requestMatchers("/register", "/utilisateurs/**").hasRole("ADMIN")
                .requestMatchers("/etudiants/nouveau", "/etudiants/*/modifier",
                                  "/etudiants/*/supprimer", "/etudiants/enregistrer").hasRole("ADMIN")
                .requestMatchers("/cours/nouveau", "/cours/*/modifier",
                                  "/cours/*/supprimer", "/cours/enregistrer").hasRole("ADMIN")
                .requestMatchers("/inscriptions/nouveau", "/inscriptions/enregistrer",
                                  "/inscriptions/*/supprimer").hasRole("ADMIN")

                // Lecture seule des notes pour Admin et Enseignant
                .requestMatchers("/notes", "/notes/inscription/*").hasAnyRole("ADMIN", "ENSEIGNANT")

                // Ajout, modification, suppression de notes réservés UNIQUEMENT aux enseignants
                .requestMatchers("/notes/nouveau/**", "/notes/*/modifier/**", "/notes/enregistrer", "/notes/*/supprimer/**").hasRole("ENSEIGNANT")

                // Dashboards rôle-spécifiques
                .requestMatchers("/dashboard/etudiant").hasRole("ETUDIANT")
                .requestMatchers("/dashboard/enseignant").hasRole("ENSEIGNANT")

                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .csrf(AbstractHttpConfigurer::disable);

        return http.build();
    }
}