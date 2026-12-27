package com.example.springshopes.repository;

import com.example.springshopes.model.Utente;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UtenteRepository extends JpaRepository<Utente, Integer> {

    // Spring Data genera la query dal nome del metodo
    Optional<Utente> findByUsername(String username);

    /** SELECT ... FOR UPDATE: due checkout contemporanei vengono eseguiti uno alla volta. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM Utente u WHERE u.id = :id")
    Optional<Utente> blocca(Integer id);
}
