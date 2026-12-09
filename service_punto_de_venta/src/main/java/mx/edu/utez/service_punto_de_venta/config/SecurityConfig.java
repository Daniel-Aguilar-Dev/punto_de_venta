package mx.edu.utez.service_punto_de_venta.config;

import mx.edu.utez.service_punto_de_venta.usuario.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;
import java.util.List;

@Configuration
public class SecurityConfig {
    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    @Bean
    public UserDetailsService userDetailsService(UsuarioRepository usuarios) {
        return username -> usuarios.findByUsername(username)
                .filter(u -> Boolean.TRUE.equals(u.getActivo()))
                .map(u -> User.withUsername(u.getUsername())
                        .password(u.getPassword())
                        .roles(u.getRol().getNombre())
                        .build())
                .orElseThrow(() -> new UsernameNotFoundException("Usuario inválido o inactivo"));
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/login", "/api/auth/refresh", "/api/auth/logout").permitAll()
                        .requestMatchers("/api/usuarios/**", "/api/categorias/**", "/api/entradas/**",
                                "/api/reportes/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/ventas/mias", "/api/ventas/mias/**").authenticated()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/ventas/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/caja/cortes").hasRole("ADMINISTRADOR")
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/caja/cortes/mios").authenticated()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/envases/prestamos/mias").authenticated()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/envases/prestamos").hasRole("ADMINISTRADOR")
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/productos/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/productos/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(org.springframework.http.HttpMethod.PATCH, "/api/productos/**").hasRole("ADMINISTRADOR")
                        .requestMatchers("/api/inventario/ajustes").hasRole("ADMINISTRADOR")
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/envases/tipos/**").hasRole("ADMINISTRADOR")
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/envases/devoluciones").hasRole("ADMINISTRADOR")
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/envases/tipos/**").authenticated()
                        .anyRequest().authenticated())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(org.springframework.http.HttpStatus.UNAUTHORIZED)))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
