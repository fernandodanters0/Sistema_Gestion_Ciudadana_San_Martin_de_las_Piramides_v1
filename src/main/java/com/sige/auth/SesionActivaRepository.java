package com.sige.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Repository
public interface SesionActivaRepository extends JpaRepository<SesionActiva, Long> {

    boolean existsByTokenHash(String tokenHash);

    Optional<SesionActiva> findByTokenHash(String tokenHash);

    @Transactional
    void deleteByIdUsuario(Integer idUsuario);

    @Transactional
    void deleteByTokenHash(String tokenHash);  // Asegúrate de tener este método
}