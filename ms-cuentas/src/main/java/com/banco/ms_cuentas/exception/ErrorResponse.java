package com.banco.ms_cuentas.exception;

import java.time.Instant;

public record ErrorResponse(int status, String message, Instant timestamp) {}