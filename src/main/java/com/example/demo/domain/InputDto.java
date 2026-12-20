package com.example.demo.domain;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class InputDto {
    private String name;
    @NotNull
    private BigDecimal value;
}
