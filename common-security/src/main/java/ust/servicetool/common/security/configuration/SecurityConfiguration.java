package ust.servicetool.common.security.configuration;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.web.cors.CorsConfiguration;
import ust.servicetool.common.security.configuration.filter.JwtFilter;
import ust.servicetool.common.security.configuration.filter.XApiKeyFilter;
import ust.servicetool.common.security.configuration.properties.CorsProperties;
import ust.servicetool.common.security.constant.CustomSecurityHttpHeaders;
import ust.servicetool.common.security.endpoint.registry.TechnicalEndpointRegistry;
import ust.servicetool.common.security.endpoint.registry.UnsecuredEndpointRegistry;
import ust.servicetool.common.security.handler.SpaCsrfTokenRequestHandler;
import ust.servicetool.common.services.exception.handler.CustomAccessDeniedHandler;
import ust.servicetool.common.services.exception.handler.CustomAuthenticationEntryPoint;

import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;

@Configuration
@RequiredArgsConstructor
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)
@Profile("!local & !local_to_dev")
public class SecurityConfiguration {

    private static final String CSRF_COOKIE_PATH = "/";

    private final CorsProperties corsProperties;
    private final XApiKeyFilter xApiKeyFilter;
    private final JwtFilter jwtFilter;
    private final UnsecuredEndpointRegistry unsecuredEndpointRegistry;
    private final TechnicalEndpointRegistry technicalEndpointRegistry;
    private final CustomAuthenticationEntryPoint customAuthenticationEntryPoint;
    private final CustomAccessDeniedHandler customAccessDeniedHandler;

    @Bean
    @SuppressWarnings("java:S3330")
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .httpBasic(AbstractHttpConfigurer::disable)
                .csrf(csrf -> csrf
                        .csrfTokenRepository(buildCsrfTokenRepository())
                        .csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler())
                        .ignoringRequestMatchers(technicalEndpointRegistry.getRegisteredEndpointMatchers())
                        .ignoringRequestMatchers(unsecuredEndpointRegistry.getCsrfIgnoredEndpointMatchers()))
                .cors(cors -> cors.configurationSource(request -> buildCorsConfiguration()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(unsecuredEndpointRegistry.getRegisteredEndpointMatchers()).permitAll()
                        .anyRequest().authenticated()
                )
                .addFilterAfter(xApiKeyFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(jwtFilter, XApiKeyFilter.class)
                .exceptionHandling(exceptionHandling -> exceptionHandling
                        .authenticationEntryPoint(customAuthenticationEntryPoint)
                        .accessDeniedHandler(customAccessDeniedHandler))
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .build();
    }

    private CsrfTokenRepository buildCsrfTokenRepository() {
        var csrfTokenRepository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrfTokenRepository.setCookiePath(CSRF_COOKIE_PATH);
        return csrfTokenRepository;
    }

    private CorsConfiguration buildCorsConfiguration() {
        var corsConfiguration = new CorsConfiguration();
        corsConfiguration.setAllowedOrigins(corsProperties.getAllowedOrigins());
        corsConfiguration.setAllowedOriginPatterns(corsProperties.getAllowedOriginPatterns());
        corsConfiguration.setAllowCredentials(true);
        corsConfiguration.setAllowedHeaders(List.of(HttpHeaders.CONTENT_TYPE, HttpHeaders.AUTHORIZATION,
                CustomSecurityHttpHeaders.X_API_KEY, CustomSecurityHttpHeaders.X_XSRF_TOKEN));
        corsConfiguration.setAllowedMethods(
                Stream.of(HttpMethod.GET, HttpMethod.POST, HttpMethod.PUT, HttpMethod.DELETE, HttpMethod.PATCH,
                                HttpMethod.OPTIONS)
                        .map(HttpMethod::name)
                        .toList()
        );
        corsConfiguration.setMaxAge(Duration.ofSeconds(3600L));
        return corsConfiguration;
    }
}
