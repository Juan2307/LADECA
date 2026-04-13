package org.example.persistence.repository;

import jakarta.transaction.Transactional;
import org.example.persistence.entity.UsuarioEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
@Transactional
public interface UsuarioRepository extends JpaRepository<UsuarioEntity, String> {

    @Query("""
            SELECT g FROM UsuarioEntity g
            WHERE (:usuarioId IS NULL OR g.usuarioId = :usuarioId)
             AND (:cedula IS NULL OR g.cedula = :cedula)
             AND (:estadoRegistro IS NULL OR g.estadoRegistro = :estadoRegistro)
            ORDER BY g.usuarioId
            """)
    Page<UsuarioEntity> getInformationBasic(@Param("usuarioId") String usuarioId,
                                            @Param("cedula") BigDecimal cedula,
                                            @Param("estadoRegistro") String estadoRegistro,
                                            Pageable pageable
    );

}
