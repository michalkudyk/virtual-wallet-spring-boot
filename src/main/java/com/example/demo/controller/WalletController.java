package com.example.demo.controller;

import com.example.demo.domain.*;
import jakarta.validation.Valid;
import com.example.demo.service.DbFacade;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("/wallet")
public class WalletController {

    private final DbFacade dbFacade;

    public WalletController(DbFacade facade) {
        this.dbFacade = facade;
    }

    @GetMapping("/summary")
    public WalletSummaryDto getSummary() {
        return dbFacade.getSummary();
    }

    @RequestMapping(method = RequestMethod.GET, value = "/state_history")
    public ResponseEntity<List<WalletStateDto>> getWalletStatusHistory() {
        return ResponseEntity.ok(dbFacade.getStateHistory());
    }

    @RequestMapping(method = RequestMethod.GET, value = "/state/{id}")
    public ResponseEntity<WalletStateDto> getWalletStatus(@PathVariable Long id) {
        return ResponseEntity.ok(dbFacade.getWalletStatus(id));
    }

    @RequestMapping(method = RequestMethod.GET, value = "/transaction_history")
    public ResponseEntity<List<TransactionLoggerDto>> getTransactionHistory() {
        return ResponseEntity.ok(dbFacade.getTransactionHistory());
    }

    @RequestMapping(method = RequestMethod.GET, value = "/transaction/{id}")
    public ResponseEntity<TransactionLoggerDto> getTransaction(@PathVariable Long id) {
        return ResponseEntity.ok(dbFacade.getTransaction(id));
    }

    @RequestMapping(method = RequestMethod.POST, value = "/change_pln", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WalletStateDto> changePLN(@Valid @RequestBody InputDto input) throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.changePLN(input.getValue()));
    }

    @RequestMapping(method = RequestMethod.POST, value = "/change_usd", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WalletStateDto> changeUSD(@Valid @RequestBody InputDto input) throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.changeUSD(input.getValue()));
    }

    @RequestMapping(method = RequestMethod.POST, value = "/change_eur", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WalletStateDto> changeEUR(@Valid @RequestBody InputDto input) throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.changeEUR(input.getValue()));
    }

    @RequestMapping(method = RequestMethod.POST, value = "/change_gbp", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WalletStateDto> changeGBP(@Valid @RequestBody InputDto input) throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.changeGBP(input.getValue()));
    }

    @RequestMapping(method = RequestMethod.POST, value = "/change_chf", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WalletStateDto> changeCHF(@Valid @RequestBody InputDto input) throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.changeCHF(input.getValue()));
    }

    @RequestMapping(method = RequestMethod.POST, value = "/change_jpy", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WalletStateDto> changeJPY(@Valid @RequestBody InputDto input) throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.changeJPY(input.getValue()));
    }

    @RequestMapping(method = RequestMethod.POST, value = "/change_xau", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WalletStateDto> changeXAU(@Valid @RequestBody InputDto input) throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.changeXAU(input.getValue()));
    }

    @RequestMapping(method = RequestMethod.POST, value = "/change_xag", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WalletStateDto> changeXAG(@Valid @RequestBody InputDto input) throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.changeXAG(input.getValue()));
    }

    @RequestMapping(method = RequestMethod.PUT, value = "/update_pln_usd_exchange_rate")
    public ResponseEntity<WalletStateDto> updateExchange() throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.updatePlnToUsd());
    }

    @RequestMapping(method = RequestMethod.DELETE, value = "/cancel_transaction")
    public ResponseEntity<Void> cancelExchange() {
        dbFacade.cancelTransaction();
        return ResponseEntity.ok().build();
    }

    @RequestMapping(method = RequestMethod.POST, value = "/buy_usd", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WalletStateDto> buyUSD(@Valid @RequestBody InputDto input) throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.buyUSD(input.getValue()));
    }

    @RequestMapping(method = RequestMethod.POST, value = "/sell_usd", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WalletStateDto> sellUSD(@Valid @RequestBody InputDto input) throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.sellUSD(input.getValue()));
    }

    @RequestMapping(method = RequestMethod.POST, value = "/buy_eur", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WalletStateDto> buyEUR(@Valid @RequestBody InputDto input) throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.buyEUR(input.getValue()));
    }

    @RequestMapping(method = RequestMethod.POST, value = "/sell_eur", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WalletStateDto> sellEUR(@Valid @RequestBody InputDto input) throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.sellEUR(input.getValue()));
    }

    @RequestMapping(method = RequestMethod.POST, value = "/buy_gbp", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WalletStateDto> buyGBP(@Valid @RequestBody InputDto input) throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.buyGBP(input.getValue()));
    }

    @RequestMapping(method = RequestMethod.POST, value = "/sell_gbp", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WalletStateDto> sellGBP(@Valid @RequestBody InputDto input) throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.sellGBP(input.getValue()));
    }

    @RequestMapping(method = RequestMethod.POST, value = "/buy_jpy", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WalletStateDto> buyJPY(@Valid @RequestBody InputDto input) throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.buyJPY(input.getValue()));
    }

    @RequestMapping(method = RequestMethod.POST, value = "/sell_jpy", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WalletStateDto> sellJPY(@Valid @RequestBody InputDto input) throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.sellJPY(input.getValue()));
    }

    @RequestMapping(method = RequestMethod.POST, value = "/buy_chf", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WalletStateDto> buyCHF(@Valid @RequestBody InputDto input) throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.buyCHF(input.getValue()));
    }

    @RequestMapping(method = RequestMethod.POST, value = "/sell_chf", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WalletStateDto> sellCHF(@Valid @RequestBody InputDto input) throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.sellCHF(input.getValue()));
    }

    @RequestMapping(method = RequestMethod.POST, value = "/buy_xau", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WalletStateDto> buyXAU(@Valid @RequestBody InputDto input) throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.buyXAU(input.getValue()));
    }

    @RequestMapping(method = RequestMethod.POST, value = "/sell_xau", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<WalletStateDto> sellXAU(@Valid @RequestBody InputDto input) throws CloneNotSupportedException {
        return ResponseEntity.ok(dbFacade.sellXAU(input.getValue()));
    }

}
