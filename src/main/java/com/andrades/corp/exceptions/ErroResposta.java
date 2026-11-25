package com.andrades.corp.exceptions;

import java.time.LocalDateTime;

public record ErroResposta(int status, String mensagem, LocalDateTime horario) {}
