package com.campushub.patterns.structural.decorator;

import java.math.BigDecimal;

import com.campushub.domain.AddOn;

public class CertificateDecorator extends PriceDecorator{
    CertificateDecorator(BookingPrice price) {
        super(price);
    }

    @Override
    protected String description() {
        return AddOn.CERTIFICATE.label();
    }

    @Override
    protected BigDecimal amount() {
        return new BigDecimal("5.00");
    }
}