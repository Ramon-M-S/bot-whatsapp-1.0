package com.ramon.backendjava.repository;

import com.ramon.backendjava.model.Conversa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConversaRepository extends JpaRepository<Conversa, Long> {
    Optional<Conversa> findByNumeroCliente(String numeroCliente);
}