package pe.gorelim.servicedesk.infrastructure.seguridad;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

/**
 * Seguridad (RNF05): la API interna exige el token técnico, la API de tickets usa HTTP Basic y el
 * portal usa inicio de sesión con formulario. Solo USUARIO_FINAL puede registrar incidencias.
 */
@Configuration
@EnableWebSecurity
public class SeguridadConfig {

    public static final String CABECERA_TOKEN = "X-Internal-Token";
    public static final String ROL_USUARIO_FINAL = "USUARIO_FINAL";
    /** Usuarios de prueba (uno por rol) que admite el cambio rápido de usuario del portal. */
    public static final List<String> USUARIOS_PRUEBA = List.of("ufinal", "tecn1", "tecn2", "sup");

    /** API interna IJobsSLA: sin sesión ni usuario; solo el token técnico (401 si falta o es incorrecto). */
    @Bean
    @Order(1)
    public SecurityFilterChain cadenaJobsInternos(HttpSecurity http,
                                                  @Value("${servicedesk.jobs.token}") String token) throws Exception {
        http.securityMatcher("/internal/**")
                .authorizeHttpRequests(autorizacion -> autorizacion.anyRequest().access((autenticacion, contexto) ->
                        new AuthorizationDecision(tokenValido(token, contexto.getRequest().getHeader(CABECERA_TOKEN)))))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(errores -> errores
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));
        return http.build();
    }

    /** API de tickets ITicketsREST: HTTP Basic, sin estado (401 sin credenciales, 403 con otro rol). */
    @Bean
    @Order(2)
    public SecurityFilterChain cadenaApiTickets(HttpSecurity http) throws Exception {
        http.securityMatcher("/api/**")
                .authorizeHttpRequests(autorizacion -> autorizacion
                        .requestMatchers(HttpMethod.POST, "/api/tickets").hasRole(ROL_USUARIO_FINAL)
                        .anyRequest().denyAll())
                .httpBasic(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        return http.build();
    }

    /** Portal MVC: inicio de sesión con formulario y protección CSRF. */
    @Bean
    @Order(3)
    public SecurityFilterChain cadenaPortal(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(autorizacion -> autorizacion
                        .requestMatchers("/login", "/css/**", "/webjars/**", "/error").permitAll()
                        // Solo existen en el perfil demo (reloj desplazable y consola H2).
                        .requestMatchers("/demo/**", "/h2-console/**").permitAll()
                        .requestMatchers("/incidencias/**").hasRole(ROL_USUARIO_FINAL)
                        // Monitor SLA: evidencia de solo lectura de CU09 y CU10 para los receptores de sus avisos.
                        .requestMatchers("/monitor/**").hasAnyRole("TECNICO_N1", "TECNICO_N2", "SUPERVISOR_OTI")
                        .anyRequest().authenticated())
                .formLogin(formulario -> formulario
                        .loginPage("/login")
                        .successHandler(SeguridadConfig::redirigirSegunRol)
                        .permitAll())
                .logout(salida -> salida.logoutSuccessHandler(SeguridadConfig::redirigirTrasSalida).permitAll())
                .csrf(csrf -> csrf.ignoringRequestMatchers("/demo/**", "/h2-console/**"))
                .headers(cabeceras -> cabeceras.frameOptions(opciones -> opciones.sameOrigin()));
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Usuarios de prueba, uno por rol (contraseñas documentadas en el README). */
    @Bean
    public UserDetailsService usuarios(PasswordEncoder codificador) {
        return new InMemoryUserDetailsManager(
                User.withUsername("ufinal").password(codificador.encode("ufinal123")).roles(ROL_USUARIO_FINAL).build(),
                User.withUsername("tecn1").password(codificador.encode("tecn1123")).roles("TECNICO_N1").build(),
                User.withUsername("tecn2").password(codificador.encode("tecn2123")).roles("TECNICO_N2").build(),
                User.withUsername("sup").password(codificador.encode("sup123")).roles("SUPERVISOR_OTI").build());
    }

    /** El Usuario Final empieza en el registro (CU01); los demás roles, en el Monitor SLA. */
    private static void redirigirSegunRol(HttpServletRequest peticion, HttpServletResponse respuesta,
                                          Authentication autenticacion) throws IOException {
        boolean usuarioFinal = autenticacion.getAuthorities().stream()
                .anyMatch(autoridad -> ("ROLE_" + ROL_USUARIO_FINAL).equals(autoridad.getAuthority()));
        respuesta.sendRedirect(peticion.getContextPath() + (usuarioFinal ? "/incidencias/nueva" : "/monitor"));
    }

    /** Tras cerrar sesión vuelve al login; con «cambiarA» precarga otro usuario de prueba (lista cerrada). */
    private static void redirigirTrasSalida(HttpServletRequest peticion, HttpServletResponse respuesta,
                                            Authentication autenticacion) throws IOException {
        String siguiente = peticion.getParameter("cambiarA");
        String destino = USUARIOS_PRUEBA.contains(siguiente) ? "/login?salida&usuario=" + siguiente : "/login?salida";
        respuesta.sendRedirect(peticion.getContextPath() + destino);
    }

    private static boolean tokenValido(String esperado, String recibido) {
        return recibido != null && MessageDigest.isEqual(
                esperado.getBytes(StandardCharsets.UTF_8), recibido.getBytes(StandardCharsets.UTF_8));
    }
}
