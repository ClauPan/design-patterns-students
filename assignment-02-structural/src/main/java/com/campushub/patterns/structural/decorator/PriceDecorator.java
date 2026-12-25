package com.campushub.patterns.structural.decorator;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.campushub.dto.BookingContracts.PriceLine;

abstract class PriceDecorator implements BookingPrice{
    private final BookingPrice priceFinal;

    PriceDecorator(BookingPrice price) {
        this.priceFinal = price;
    }
    protected abstract String description();
    protected abstract BigDecimal amount();

    @Override
    public BigDecimal total() {
        return priceFinal.total().add(amount());
    }

    @Override
    public List<PriceLine> addons() {
        List<PriceLine> lines = new ArrayList<>(priceFinal.addons());
        lines.add(new PriceLine(description(), amount()));
        return lines;
    }
}
