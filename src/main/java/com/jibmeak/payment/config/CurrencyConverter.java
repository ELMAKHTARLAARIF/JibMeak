//package com.jibmeak.payment.config;
//
//import java.math.BigDecimal;
//import java.math.RoundingMode;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Component;
//
//@Component
//@RequiredArgsConstructor
//public class CurrencyConverter {
//
//    private final PaymentProperties props;
//
//    /** MAD -> devise PayPal (taux fixe lu dans la configuration). */
//    public BigDecimal madToPayPal(BigDecimal montantMad) {
//        return montantMad.divide(props.paypal().madPerUnit(), 2, RoundingMode.HALF_UP);
//    }
//}