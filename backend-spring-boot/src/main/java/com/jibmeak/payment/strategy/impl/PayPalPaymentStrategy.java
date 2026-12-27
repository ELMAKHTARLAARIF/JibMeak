//package com.jibmeak.payment.strategy.impl;
//
//import com.jibmeak.payment.entity.Paiement;
//import com.jibmeak.payment.entity.enums.MethodePaiement;
//import com.jibmeak.payment.exception.PaymentException;
//import com.jibmeak.payment.config.CurrencyConverter;
//import com.jibmeak.payment.config.PaymentProperties;
//import com.jibmeak.payment.dto.PaymentRequest;
//import com.jibmeak.payment.dto.PaymentResult;
//
//import java.math.BigDecimal;
//
//import com.jibmeak.payment.strategy.PaymentStrategy;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Component;
//
///**
// * PayPal en 2 temps :
// * 1) initiate : cree la commande et renvoie l'URL ou le client approuve (EN_ATTENTE)
// * 2) confirm  : apres l'approbation, capture l'argent (PAYE)
// */
//@Component
//@RequiredArgsConstructor
//public class PayPalPaymentStrategy implements PaymentStrategy {
//
//    private final PayPalClient client;
//    private final CurrencyConverter converter;
//    private final PaymentProperties props;
//
//    @Override
//    public MethodePaiement method() {
//        return MethodePaiement.PAYPAL;
//    }
//
//    @Override
//    public PaymentResult initiate(Paiement paiement, PaymentRequest request) {
//        PaymentProperties.PayPal cfg = props.paypal();
//        BigDecimal montant = converter.madToPayPal(paiement.getTotal());
//        PayPalClient.Order order = client.createOrder("JIBMEAK-PAY-" + paiement.getId(),
//                montant, cfg.currency(), cfg.returnUrl(), cfg.cancelUrl());
//        return PaymentResult.enAttente(order.id(), order.approvalUrl(),
//                "Redirigez le client vers PayPal pour approuver " + montant + " " + cfg.currency() + ".");
//    }
//
//    @Override
//    public PaymentResult confirm(Paiement paiement) {
//        PayPalClient.Capture capture = client.captureOrder(paiement.getReferenceExterne());
//        if (!"COMPLETED".equals(capture.status())) {
//            throw new PaymentException("Paiement PayPal non termine (statut : " + capture.status()
//                    + "). Le client a-t-il approuve la commande ?");
//        }
//        return PaymentResult.paye(paiement.getReferenceExterne(), capture.captureId(),
//                "Paiement PayPal capture.");
//    }
//
//    @Override
//    public PaymentResult refund(Paiement paiement) {
//        if (paiement.getReferenceCapture() == null) {
//            throw new PaymentException("Aucune capture PayPal a rembourser.");
//        }
//        String status = client.refundCapture(paiement.getReferenceCapture());
//        return PaymentResult.rembourse("Remboursement PayPal : " + status);
//    }
//}