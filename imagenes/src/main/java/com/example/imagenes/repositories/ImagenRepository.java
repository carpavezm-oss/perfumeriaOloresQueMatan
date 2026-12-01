package com.example.imagenes.repositories;
import com.example.imagenes.models.ImagenModel;
import com.example.imagenes.dto.ImagenDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
public interface ImagenRepository extends JpaRepository<ImagenModel, Long> {
    @Query("select new com.example.imagenes.dto.ImagenDto(i.id,i.productoId,i.nombre,i.tipo,i.tamano) from ImagenModel i order by i.id")
    List<ImagenDto> listar();
    @Query("select new com.example.imagenes.dto.ImagenDto(i.id,i.productoId,i.nombre,i.tipo,i.tamano) from ImagenModel i where i.productoId = :productoId order by i.id")
    List<ImagenDto> listarPorProducto(@org.springframework.data.repository.query.Param("productoId") Long productoId);
}
