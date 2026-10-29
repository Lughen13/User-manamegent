package com.example.gestione_utenti.repository;

import com.example.gestione_utenti.model.Utente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UtenteRepository extends JpaRepository<Utente, Long> {
}