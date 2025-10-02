package br.com.hst.interniship.security;

import java.io.IOException;

import br.com.hst.interniship.OperationCode.OperationCode;
import br.com.hst.interniship.service.AccessTokenService;
import br.com.hst.interniship.service.BaseResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import br.com.hst.interniship.service.AuthService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class SecurityFilter extends OncePerRequestFilter {

    @Autowired
    AccessTokenService accessTokenService;

    @Autowired
    AuthService authService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI();

        if (path.equals("/access/login") || path.equals("/access/register")) {
            System.out.println("Pulando filtro para " + path);
            filterChain.doFilter(request, response);
            return;
        }

        var token = this.recoverToken(request);

        if (token == null || accessTokenService.validateToken(token).isEmpty()) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType("application/json");

            BaseResponse baseResponse = new BaseResponse(
                    null,
                    OperationCode.ACCESS_Denied.getCode(),
                    OperationCode.ACCESS_Denied.getDescription() + ": Token ausente ou inválido",
                    null,
                    OperationCode.ACCESS_Denied.getHttpStatus()
            );

            response.getWriter().write(new ObjectMapper().writeValueAsString(baseResponse));
            return;
        }

        var login = accessTokenService.validateToken(token);
        UserDetails access = authService.loadUserByLogin(login);
        var authentication = new UsernamePasswordAuthenticationToken(access, null, access.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }

    private String recoverToken(HttpServletRequest request) {
        var authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }

        return authHeader.replace("Bearer ", "");
    }
}
