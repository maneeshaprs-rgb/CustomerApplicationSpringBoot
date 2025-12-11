package com.example.maneesha1.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class InvestmentRow {
    private int year;
    private double startingAmount;
    private double interest;
    private double endingBalance;

    public InvestmentRow(int year, double startingAmount, double interest, double endingBalance) {
        this.year = year;
        this.startingAmount = startingAmount;
        this.interest = interest;
        this.endingBalance = endingBalance;
    }

    // getters
}
