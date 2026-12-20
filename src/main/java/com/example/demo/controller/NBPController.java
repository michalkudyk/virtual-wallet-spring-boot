package com.example.demo.controller;

import com.example.demo.domain.ConversionDto;
import com.example.demo.domain.ExchangeHistoryDto;
import com.example.demo.domain.NBPExchangeDto;
import com.example.demo.domain.NBPGoldDto;
import com.example.demo.service.NBPService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@CrossOrigin("*")
@RestController
@RequestMapping("/exchange")
public class NBPController {

    private final NBPService service;

    public NBPController(NBPService service) {
        this.service = service;
    }

    @GetMapping("/history/{code}")
    public ExchangeHistoryDto history(@PathVariable @Pattern(regexp = "[a-zA-Z]{3}") String code,
                                      @RequestParam(defaultValue = "30") @Min(1) @Max(255) int days) {
        return service.history(code, days);
    }

    @GetMapping("/convert")
    public ConversionDto convert(@RequestParam String from, @RequestParam String to,
                                 @RequestParam @Positive BigDecimal amount) {
        return service.convert(from, to, amount);
    }

    @RequestMapping(method = RequestMethod.GET, value = "/full_information/{code}")
    public ResponseEntity<NBPExchangeDto> getExchange(@PathVariable String code) {
        return ResponseEntity.ok(service.currentExchange(code));
    }

    @RequestMapping(method = RequestMethod.GET, value = "/full_information")
    public ResponseEntity<NBPGoldDto[]> getGoldExchange() {
        return ResponseEntity.ok(service.currentGoldExchange());
    }

}
