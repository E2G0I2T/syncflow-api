package com.syncflow.api.repository;

import com.syncflow.api.domain.Card;
import com.syncflow.api.domain.Label;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LabelRepository extends JpaRepository<Label, Long> {
    void deleteAllByCard(Card card);
}