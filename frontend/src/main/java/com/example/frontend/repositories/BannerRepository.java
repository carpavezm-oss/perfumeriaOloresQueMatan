package com.example.frontend.repositories;
import com.example.frontend.models.BannerModel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface BannerRepository extends JpaRepository<BannerModel,Long> {
    List<BannerModel> findByActivoTrueOrderByOrdenAscIdAsc();
}
