
package hct.torres.martinez.ana.repository;

import hct.torres.martinez.ana.model.Envio;
import hct.torres.martinez.ana.model.EstadoRegistro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EnvioRepository extends JpaRepository<Envio, Long> {

    Optional<Envio> findByCodigoSeguimiento(String codigoSeguimiento);

    boolean existsByCodigoSeguimiento(String codigoSeguimiento);

    List<Envio> findByEstadoRegistroOrderByFechaRegistroDesc(
            EstadoRegistro estadoRegistro
    );

    @Query("""
        SELECT e FROM Envio e
        WHERE (:busqueda IS NULL OR
            LOWER(e.codigoSeguimiento) LIKE LOWER(CONCAT('%', :busqueda, '%'))
            OR LOWER(e.destinatario) LIKE LOWER(CONCAT('%', :busqueda, '%'))
            OR LOWER(e.remitente) LIKE LOWER(CONCAT('%', :busqueda, '%'))
            OR e.documentoDestinatario LIKE CONCAT('%', :busqueda, '%'))
        AND (:departamento IS NULL OR LOWER(e.departamento) = LOWER(:departamento))
        AND (:provincia IS NULL OR LOWER(e.provincia) = LOWER(:provincia))
        AND (:distrito IS NULL OR LOWER(e.distrito) = LOWER(:distrito))
        ORDER BY e.fechaRegistro DESC
    """)
    List<Envio> buscarEnvios(
            @Param("busqueda") String busqueda,
            @Param("departamento") String departamento,
            @Param("provincia") String provincia,
            @Param("distrito") String distrito
    );
}
