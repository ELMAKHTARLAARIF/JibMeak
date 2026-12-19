package com.jibmeak.payment.strategy.impl;

import com.jibmeak.payment.entity.Paiement;
import com.jibmeak.payment.entity.enums.MethodePaiement;
import com.jibmeak.payment.exception.PaymentException;
import com.jibmeak.payment.dto.PaymentRequest;
import com.jibmeak.payment.dto.PaymentResult;
import java.util.UUID;

import com.jibmeak.payment.strategy.PaymentStrategy;
import org.springframework.stereotype.Component;

/**
 * Especes : rien n'est debite en ligne. Le paiement reste EN_ATTENTE
 * jusqu'a ce que le conducteur confirme avoir recu l'argent a la remise.
 */
@Component
public class CashPaymentStrategy implements PaymentStrategy {

    @Override
    public MethodePaiement method() {
        return MethodePaiement.CASH;
    }

    @Override
    public PaymentResult initiate(Paiement paiement, PaymentRequest request) {
        return PaymentResult.enAttente("CASH-" + UUID.randomUUID(), null,
                "A regler en especes au moment de la remise.");
    }

    @Override
    public PaymentResult confirm(Paiement paiement) {
        return PaymentResult.paye(paiement.getReferenceExterne(), null,
                "Especes recues par le conducteur.");
    }

    @Override
    public PaymentResult refund(Paiement paiement) {
        throw new PaymentException(
                "Un paiement en especes ne se rembourse pas par la plateforme : reglement direct entre les parties.");
    }
}