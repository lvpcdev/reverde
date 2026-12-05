package com.andrades.corp.security;

import com.andrades.corp.enums.Papel;

public record Autenticado(
        Long id,
        Papel papel
) {
}
