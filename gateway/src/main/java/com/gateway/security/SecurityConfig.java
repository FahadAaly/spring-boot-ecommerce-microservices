//package com.gateway.security;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.core.convert.converter.Converter;
//import org.springframework.security.authentication.AbstractAuthenticationToken;
//import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
//import org.springframework.security.config.web.server.ServerHttpSecurity;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.oauth2.jwt.Jwt;
//import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
//import org.springframework.security.web.server.SecurityWebFilterChain;
//import reactor.core.publisher.Flux;
//import reactor.core.publisher.Mono;
//
//import java.util.List;
//import java.util.Map;
//
////@Configuration
////@EnableWebFluxSecurity
//public class SecurityConfig {
//
////    @Bean
//    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
//        return http
//                .csrf(ServerHttpSecurity.CsrfSpec::disable)
//                .authorizeExchange(exchange -> exchange
////                        .pathMatchers("/products/**").hasRole("PRODUCT")
////                        .pathMatchers("/orders/**").hasRole("ORDER")
////                        .pathMatchers("/users/**").hasRole("USER")
//                        .anyExchange()
//                        .authenticated())
//                .oauth2ResourceServer(oauth2 ->
//                        oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(grantedAuthoritiesConverter())))
//                .build();
//    }
//
//    private Converter<Jwt, Mono<AbstractAuthenticationToken>> grantedAuthoritiesConverter() {
//        ReactiveJwtAuthenticationConverter jwtAuthenticationConverter = new ReactiveJwtAuthenticationConverter();
//
//        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(jwt -> {
//            Map<String, Object> resourceAccess = jwt.getClaimAsMap("resource_access");
//            if (resourceAccess == null) {
//                return Flux.empty();
//            }
//
//            @SuppressWarnings("unchecked")
//            List<String> roles = resourceAccess.entrySet().stream()
//                    .filter(entry -> "oauth2-pkce".equals(entry.getKey()))
//                    .flatMap(entry -> {
//                        Map<String, Object> clientAccess = (Map<String, Object>) entry.getValue();
//                        List<String> clientRoles = (List<String>) clientAccess.get("roles");
//                        return clientRoles != null ? clientRoles.stream() : java.util.stream.Stream.empty();
//                    })
//                    .toList();
//
//            System.out.println("Extracted Roles: " + roles);
//
//            // Map each role string to a SimpleGrantedAuthority prefixed with "ROLE_"
//            // so .hasRole("PRODUCT") checks for "ROLE_PRODUCT"
//            return Flux.fromIterable(roles)
//                    .map(role -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + role));
//        });
//
//        return jwtAuthenticationConverter;
//    }
//}