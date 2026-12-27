package com.jibmeak.payment.dto;

import com.jibmeak.payment.entity.enums.StatutPaiement;

public record PaymentResult(
        StatutPaiement statut,
        String referenceExterne,
        String referenceCapture,
        String approvalUrl,
        String message) {

    public static PaymentResult enAttente(String ref, String approvalUrl, String message) {
        return new PaymentResult(StatutPaiement.EN_ATTENTE, ref, null, approvalUrl, message);
    }

    public static PaymentResult paye(String ref, String capture, String message) {
        return new PaymentResult(StatutPaiement.PAYE, ref, capture, null, message);
    }

    public static PaymentResult rembourse(String message) {
        return new PaymentResult(StatutPaiement.REMBOURSE, null, null, null, message);
    }

    public static PaymentResult echoue(String message) {
        return new PaymentResult(StatutPaiement.ECHOUE, null, null, null, message);
    }
}