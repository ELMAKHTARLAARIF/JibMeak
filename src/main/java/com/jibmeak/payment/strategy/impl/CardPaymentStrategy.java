//package com.jibmeak.payment.strategy.impl;
//
//import com.jibmeak.payment.entity.Paiement;
//import com.jibmeak.payment.entity.enums.MethodePaiement;
//import com.jibmeak.payment.exception.PaymentException;
//import com.jibmeak.payment.dto.PaymentRequest;
//import com.jibmeak.payment.dto.PaymentResult;
//import com.jibmeak.payment.strategy.PaymentStrategy;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Component;
//
///** Carte bancaire : debit immediat via un CardGateway (jamais de numero de carte chez nous). */
//@Component
//@RequiredArgsConstructor
//public class CardPaymentStrategy implements PaymentStrategy {
//
//    private final CardGateway gateway;
//
//    @Override
//    public MethodePaiement method() {
//        return MethodePaiement.CARD;
//    }
//
//    @Override
//    public PaymentResult initiate(Paiement paiement, PaymentRequest request) {
//        if (request.cardToken() == null || request.cardToken().isBlank()) {
//            throw new PaymentException("Le jeton de carte est obligatoire pour un paiement par carte.");
//        }
//        GatewayResponse r = gateway.charge(request.cardToken(), paiement.getTotal(),
//                paiement.getDevise(), "jibmeak-pay-" + paiement.getId());
//        return r.success()
//                ? PaymentResult.paye(r.transactionId(), null, r.message())
//                : PaymentResult.echoue(r.message());
//    }
//
//    @Override
//    public PaymentResult confirm(Paiement paiement) {
//        throw new PaymentException("Un paiement par carte est confirme immediatement, rien a confirmer.");
//    }
//
//    @Override
//    public PaymentResult refund(Paiement paiement) {
//        GatewayResponse r = gateway.refund(paiement.getReferenceExterne(), paiement.getTotal());
//        if (!r.success()) {
//            throw new PaymentException("Remboursement refuse : " + r.message());
//        }
//        return PaymentResult.rembourse(r.message());
//    }
//}