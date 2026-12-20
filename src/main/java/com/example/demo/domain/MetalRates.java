package com.example.demo.domain;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Getter
@NoArgsConstructor
@AllArgsConstructor
public class MetalRates {
    @JsonAlias("USD")
    private double usd;
    @JsonAlias("XAG")
    private double xag;
    @JsonAlias("XAU")
    private double xau;
    @JsonAlias("XPD")
    private double xpd;
    @JsonAlias("XPT")
    private double xpt;
    @JsonAlias("XRH")
    private double xrh;
}
