package com.andrades.corp.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

@Component
public class AutenticacaoInterceptor implements HandlerInterceptor {
    private final JWTService jwtService;

    public AutenticacaoInterceptor(JWTService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod)) return true;

        HandlerMethod handlerMethod = (HandlerMethod) handler;

        if ("OPTIONS".equals(request.getMethod())) return true;

        if (handlerMethod.getMethodAnnotation(Publico.class) != null) return true;

        String cabecalho = request.getHeader("Authorization");

        if (cabecalho == null || !cabecalho.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token não informado.");
        }

        Autenticado autenticado = jwtService.validar(cabecalho.substring(7));

        Papeis papeis = handlerMethod.getMethodAnnotation(Papeis.class);
        if (papeis == null)  {
            papeis = handlerMethod.getBeanType().getAnnotation(Papeis.class);
        }

        if (papeis != null && !Arrays.asList(papeis.value()).contains(autenticado.papel())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não tem permissão para esta ação.");
        }

        request.setAttribute("autenticado", autenticado);
        return true;
    }
}
