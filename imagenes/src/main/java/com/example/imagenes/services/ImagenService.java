package com.example.imagenes.services;
import com.example.imagenes.models.ImagenModel;
import com.example.imagenes.dto.ImagenDto;
import com.example.imagenes.repositories.ImagenRepository;
import com.example.imagenes.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;
@Service @Transactional
public class ImagenService {
    private final ImagenRepository repository;
    private final ProductoClient productos;
    public ImagenService(ImagenRepository repository, ProductoClient productos) { this.repository=repository; this.productos=productos; }
    @Transactional(readOnly=true)
    public List<ImagenDto> findAll() { return repository.listar(); }
    @Transactional(readOnly=true)
    public List<ImagenDto> findByProducto(Long id) { return repository.listarPorProducto(id); }
    @Transactional(readOnly=true)
    public ImagenModel contenido(Long id) { return repository.findById(id).orElseThrow(()->new ResourceNotFoundException("Imagen no encontrada")); }
    @Transactional(readOnly=true)
    public ImagenDto findById(Long id) { return dto(contenido(id)); }
    public ImagenDto save(Long productoId, MultipartFile archivo) {
        productos.verificar(productoId);
        ImagenModel imagen=new ImagenModel(); imagen.setProductoId(productoId); cargar(imagen,archivo);
        return dto(repository.save(imagen));
    }
    public ImagenDto update(Long id, Long productoId, MultipartFile archivo) {
        ImagenModel imagen=contenido(id); productos.verificar(productoId); imagen.setProductoId(productoId); cargar(imagen,archivo);
        return dto(repository.save(imagen));
    }
    public ImagenDto patch(Long id, Long productoId, String nombre) {
        ImagenModel imagen=contenido(id);
        if(productoId==null && nombre==null) throw new IllegalArgumentException("Indique productoId o nombre");
        if(productoId!=null) { productos.verificar(productoId); imagen.setProductoId(productoId); }
        if(nombre!=null) imagen.setNombre(validarNombre(nombre));
        return dto(repository.save(imagen));
    }
    public void delete(Long id) { repository.delete(contenido(id)); }
    private ImagenDto dto(ImagenModel i) { return new ImagenDto(i.getId(),i.getProductoId(),i.getNombre(),i.getTipo(),i.getTamano()); }
    private String validarNombre(String nombre) {
        if(nombre==null || nombre.isBlank() || nombre.length()>255 || nombre.chars().anyMatch(c->c<32 || c==127) || nombre.contains("/") || nombre.contains("\\")) throw new IllegalArgumentException("Nombre de imagen no valido");
        return nombre;
    }
    private void cargar(ImagenModel i, MultipartFile archivo) {
        if(archivo==null || archivo.isEmpty() || archivo.getSize()>5*1024*1024) throw new IllegalArgumentException("La imagen debe pesar entre 1 byte y 5 MB");
        try {
            byte[] b=archivo.getBytes(); String tipo=detectarTipo(b);
            i.setNombre(validarNombre(archivo.getOriginalFilename())); i.setTipo(tipo); i.setTamano((long)b.length); i.setDatos(b);
        } catch(IOException e) { throw new IllegalArgumentException("No se pudo leer el archivo"); }
    }
    private String detectarTipo(byte[] b) {
        if(b.length>=8 && (b[0]&255)==137 && b[1]==80 && b[2]==78 && b[3]==71 && b[4]==13 && b[5]==10 && b[6]==26 && b[7]==10) return "image/png";
        if(b.length>=3 && (b[0]&255)==255 && (b[1]&255)==216 && (b[2]&255)==255) return "image/jpeg";
        if(b.length>=12 && b[0]=='R' && b[1]=='I' && b[2]=='F' && b[3]=='F' && b[8]=='W' && b[9]=='E' && b[10]=='B' && b[11]=='P') return "image/webp";
        throw new IllegalArgumentException("Solo se permiten imagenes PNG, JPEG o WebP");
    }
}
