//package com.jibmeak.payment.strategy;
//
//import com.jibmeak.payment.entity.enums.MethodePaiement;
//import com.jibmeak.payment.exception.PaymentException;
//import java.util.EnumMap;
//import java.util.List;
//import java.util.Map;
//import org.springframework.stereotype.Component;
//
///** Spring injecte TOUTES les strategies ; la factory choisit la bonne selon la methode. */
//@Component
//public class PaymentStrategyFactory {
//
//    private final Map<MethodePaiement, PaymentStrategy> strategies = new EnumMap<>(MethodePaiement.class);
//
//    public PaymentStrategyFactory(List<PaymentStrategy> all) {
//        for (PaymentStrategy s : all) {
//            strategies.put(s.method(), s);
//        }
//    }
//
//    public PaymentStrategy get(MethodePaiement method) {
//        PaymentStrategy s = strategies.get(method);
//        if (s == null) {
//            throw new PaymentException("Methode de paiement non supportee : " + method);
//        }
//        return s;
//    }
//}