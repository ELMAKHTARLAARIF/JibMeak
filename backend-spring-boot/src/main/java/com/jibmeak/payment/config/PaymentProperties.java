//package com.jibmeak.payment.config;
//
//import java.math.BigDecimal;
//import org.springframework.boot.context.properties.ConfigurationProperties;
//
//@ConfigurationProperties(prefix = "jibmeak.payment")
//public record PaymentProperties(BigDecimal platformFeeRate, Card card, PayPal paypal) {
//
//    public record Card(String provider) {
//    }
//
//    public record PayPal(
//            String baseUrl,
//            String clientId,
//            String clientSecret,
//            String currency,        // devise envoyee a PayPal (ex: EUR)
//            BigDecimal madPerUnit,  // combien de MAD pour 1 unite de cette devise
//            String returnUrl,
//            String cancelUrl) {
//    }
//}