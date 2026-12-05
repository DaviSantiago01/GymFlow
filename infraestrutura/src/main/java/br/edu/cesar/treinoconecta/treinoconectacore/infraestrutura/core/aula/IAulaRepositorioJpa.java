package br.edu.cesar.treinoconecta.treinoconectacore.infraestrutura.core.aula;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;import org.springframework.data.jpa.repository.Query;import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;

public interface IAulaRepositorioJpa extends JpaRepository<AulaJpa,Long> {
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select a from AulaJpa a where a.identificador=:id") Optional<AulaJpa> bloquear(Long id);
}
