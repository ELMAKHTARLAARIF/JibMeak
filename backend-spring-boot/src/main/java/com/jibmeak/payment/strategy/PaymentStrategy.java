package com.jibmeak.payment.strategy;

import com.jibmeak.payment.entity.Paiement;
import com.jibmeak.payment.entity.enums.MethodePaiement;
import com.jibmeak.payment.dto.PaymentRequest;
import com.jibmeak.payment.dto.PaymentResult;

public interface PaymentStrategy {

    /** La methode geree par cette strategie. */
    MethodePaiement method();

    /** Demarre le paiement (peut le terminer, ou le laisser EN_ATTENTE). */
    PaymentResult initiate(Paiement paiement, PaymentRequest request);

    /** Termine un paiement EN_ATTENTE (capture PayPal, especes recues...). */
    PaymentResult confirm(Paiement paiement);

    /** Rembourse un paiement PAYE. */
    PaymentResult refund(Paiement paiement);
}