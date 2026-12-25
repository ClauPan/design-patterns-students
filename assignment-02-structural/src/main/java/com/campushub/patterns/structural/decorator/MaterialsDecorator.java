package com.campushub.patterns.structural.decorator;

import java.math.BigDecimal;

import com.campushub.domain.AddOn;

public class MaterialsDecorator extends PriceDecorator{
    MaterialsDecorator(BookingPrice price) {
        super(price);
    }

    @Override
    protected String description() {
        return AddOn.MATERIALS.label();
    }

    @Override
    protected BigDecimal amount() {
        return new BigDecimal("3.00");
    }
}
