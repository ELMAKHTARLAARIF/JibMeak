package com.jibmeak.payment.dto;

import com.jibmeak.payment.entity.enums.MethodePaiement;
import com.jibmeak.payment.entity.enums.StatutPaiement;
import java.math.BigDecimal;

public record PaymentResponse(
        Long id,
        MethodePaiement methode,
        StatutPaiement statut,
        BigDecimal total,
        String devise,
        String approvalUrl,
        String message) {
}