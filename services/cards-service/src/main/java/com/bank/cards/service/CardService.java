package com.bank.cards.service;

import com.bank.cards.model.Card;
import com.bank.cards.repository.CardRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CardService {
    private final CardRepository repository;

    public CardService(CardRepository repository) {
        this.repository = repository;
    }

    public Card create(Card entity) {
        return repository.save(entity);
    }

    public Card get(Long id) {
        return repository.findById(id).orElseThrow();
    }

    public List<Card> listByField(Long value) {
        return repository.findByUserId(value);
    }

    public Card update(Long id, Card entity) {
        var existing = repository.findById(id).orElseThrow();
        entity.setId(id);
        entity.setCreatedAt(existing.getCreatedAt());
        return repository.save(entity);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

}
