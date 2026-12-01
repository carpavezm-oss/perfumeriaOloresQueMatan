package com.example.frontend.repositories;
import com.example.frontend.models.SeccionModel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SeccionRepository extends JpaRepository<SeccionModel,Long> {
    List<SeccionModel> findByActivoTrueOrderByOrdenAscIdAsc();
}
