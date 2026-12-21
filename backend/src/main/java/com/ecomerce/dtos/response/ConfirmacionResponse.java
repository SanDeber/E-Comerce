package com.ecomerce.dtos.response;

import java.time.Instant;

/** @param codigo hay que devolverlo para completar la acción; sirve una sola vez */
public record ConfirmacionResponse(String codigo, Instant vence) {}
