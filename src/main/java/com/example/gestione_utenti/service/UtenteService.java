package com.example.gestione_utenti.service;

import com.example.gestione_utenti.model.Utente;
import com.example.gestione_utenti.repository.UtenteRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UtenteService {

    private final UtenteRepository utenteRepository;

    public UtenteService(UtenteRepository utenteRepository) {
        this.utenteRepository = utenteRepository;
    }

    public List<Utente> getUtenti() {
        return utenteRepository.findAll();
    }

    public Utente getUtenteById(Long id) {
        Optional<Utente> risultato = utenteRepository.findById(id);

        if (risultato.isPresent()) {
            return risultato.get();
        }

        return null;
    }

    public Utente creaUtente(Utente utente) {
        return utenteRepository.save(utente);
    }

    public Utente aggiornaUtente(Long id, Utente datiUtente) {
        Utente utente = getUtenteById(id);

        if (utente == null) {
            return null;
        }

        utente.setNome(datiUtente.getNome());
        utente.setEmail(datiUtente.getEmail());

        return utenteRepository.save(utente);
    }

    public boolean eliminaUtente(Long id) {
        if (!utenteRepository.existsById(id)) {
            return false;
        }

        utenteRepository.deleteById(id);
        return true;
    }
}
