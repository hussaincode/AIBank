package com.bank.cards.controller;

import com.bank.cards.model.Card;
import com.bank.cards.service.CardService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cards")
public class CardController {
    private final CardService service;

    public CardController(CardService service) {
        this.service = service;
    }

    @PostMapping
    public Card create(@RequestBody Card entity) {
        return service.create(entity);
    }

    @GetMapping("/{id}")
    public Card get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping
    public List<Card> list(@RequestParam Long userId) {
        return service.listByField(userId);
    }

    @PutMapping("/{id}")
    public Card update(@PathVariable Long id, @RequestBody Card entity) {
        return service.update(id, entity);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

}
