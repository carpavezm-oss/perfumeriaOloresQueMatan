package com.example.backend.repositories;
import com.example.backend.models.BoletaModel;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface BoletaRepository extends JpaRepository<BoletaModel,Long> {
    List<BoletaModel> findByCorreoOrderByIdDesc(String correo);
    List<BoletaModel> findAllByOrderByIdDesc();
    Optional<BoletaModel> findByCorreoAndReferencia(String correo,String referencia);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from BoletaModel b where b.id=:id")
    Optional<BoletaModel> bloquear(@Param("id") Long id);
}
