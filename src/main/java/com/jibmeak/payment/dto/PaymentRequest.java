package com.jibmeak.payment.dto;

import com.jibmeak.payment.entity.enums.MethodePaiement;
import jakarta.validation.constraints.NotNull;

public record PaymentRequest(
        @NotNull Long reservationId,
        @NotNull MethodePaiement methode,
        String cardToken) {
}