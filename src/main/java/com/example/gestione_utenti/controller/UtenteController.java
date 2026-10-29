package com.example.gestione_utenti.controller;

import com.example.gestione_utenti.model.Utente;
import com.example.gestione_utenti.service.UtenteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/utenti")
public class UtenteController {

    private final UtenteService utenteService;

    public UtenteController(UtenteService utenteService) {
        this.utenteService = utenteService;
    }

    @GetMapping
    public List<Utente> getUtenti() {
        return utenteService.getUtenti();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Utente> getUtenteById(@PathVariable Long id) {
        Utente utente = utenteService.getUtenteById(id);

        if (utente == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(utente);
    }

    @PostMapping
    public Utente creaUtente(@RequestBody Utente utente) {
        return utenteService.creaUtente(utente);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Utente> aggiornaUtente(@PathVariable Long id,
                                                 @RequestBody Utente datiUtente) {
        Utente utenteAggiornato = utenteService.aggiornaUtente(id, datiUtente);

        if (utenteAggiornato == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(utenteAggiornato);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminaUtente(@PathVariable Long id) {
        boolean eliminato = utenteService.eliminaUtente(id);

        if (!eliminato) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}