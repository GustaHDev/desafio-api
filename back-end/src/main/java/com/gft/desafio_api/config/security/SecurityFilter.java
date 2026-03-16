package com.gft.desafio_api.config.security;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.gft.desafio_api.services.AuthorizationService;
import com.gft.desafio_api.services.JwtTokenService;

import io.jsonwebtoken.JwtException;
import io.micrometer.common.lang.NonNull;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class SecurityFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(SecurityFilter.class);

    private final JwtTokenService jwtTokenService;
    private final AuthorizationService authorizationService;

    public SecurityFilter(JwtTokenService jwtTokenService, AuthorizationService authorizationService) {
        this.jwtTokenService = jwtTokenService;
        this.authorizationService = authorizationService;
    }

    protected void doFilterInternal(@NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        log.info("[security filter] INICIO: URI = {} | Método = {}", request.getRequestURI(), request.getMethod());

        String token = this.recoverToken(request);

        if (token != null) {
            try { 
                log.debug("[SecurityFilter] Token encontrado. Validando...");
                
                String username = jwtTokenService.extractUsername(token); 
                
                UserDetails user = authorizationService.loadUserByUsername(username);

                if (jwtTokenService.isTokenValid(token, user)) {
                    log.debug("[SecurityFilter] Token válido para usuário: {}", username);
                    var authentication = new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } else {
                     log.warn("[SecurityFilter] Token INVÁLIDO (lógica de validade).");
                }
            
            } catch (JwtException e) {
                log.warn("[SecurityFilter] Erro ao validar token JWT: {} - URI: {}", e.getMessage(), request.getRequestURI());
            } catch (Exception e) {
                log.error("[SecurityFilter] Erro inesperado no filtro de segurança: {} - URI: {}", e.getMessage(), request.getRequestURI());
            }
        } else {
            log.debug("[SecurityFilter] Token NÃO encontrado. Seguindo cadeia de filtros.");
        }
        
        log.debug("[SecurityFilter] Chamando filterChain.doFilter...");
        filterChain.doFilter(request, response);
        log.info(">>> [SecurityFilter] FIM: URI = {}", request.getRequestURI());
    }

    private String recoverToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer")) {
            return null;
        }
        return authHeader.substring(7);
    }

}
