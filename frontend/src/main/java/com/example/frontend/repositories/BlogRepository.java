package com.example.frontend.repositories;
import com.example.frontend.models.BlogModel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface BlogRepository extends JpaRepository<BlogModel,Long> {
    List<BlogModel> findByActivoTrueOrderByFechaDescIdDesc();
}
