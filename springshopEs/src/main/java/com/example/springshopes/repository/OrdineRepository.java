package com.example.springshopes.repository;

import com.example.springshopes.model.Ordine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface OrdineRepository extends JpaRepository<Ordine, Integer> {

    List<Ordine> findByUtenteIdOrderByIdDesc(Integer utenteId);

    /** JOIN FETCH carica ordine e righe insieme. Il filtro sull'utente impedisce di vedere ordini altrui. */
    @Query("SELECT o FROM Ordine o JOIN FETCH o.righe WHERE o.id = :id AND o.utente.id = :utenteId")
    Optional<Ordine> trovaConRighe(Integer id, Integer utenteId);
}
