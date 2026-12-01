package com.example.imagenes;
import com.example.imagenes.models.ImagenModel;
import com.example.imagenes.repositories.ImagenRepository;
import com.example.imagenes.services.*;
import com.example.imagenes.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class ImagenServiceTest {
    private final ImagenRepository repository=mock(ImagenRepository.class);
    private final ProductoClient productos=mock(ProductoClient.class);
    private final ImagenService service=new ImagenService(repository,productos);
    @Test void rechazaArchivoNoImagen() {
        var archivo=new MockMultipartFile("archivo","prueba.txt","text/plain",new byte[]{1,2,3});
        assertThrows(IllegalArgumentException.class,()->service.save(1L,archivo));
        verify(repository,never()).save(any());
    }
    @Test void imagenInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,()->service.findById(99L));
    }
    @Test void registraPng() {
        byte[] png=java.util.Base64.getDecoder().decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jR1sAAAAASUVORK5CYII=");
        when(repository.save(any(ImagenModel.class))).thenAnswer(inv->{ImagenModel i=inv.getArgument(0);i.setId(7L);return i;});
        var result=service.save(1L,new MockMultipartFile("archivo","perfume.png","image/png",png));
        assertEquals(7L,result.id()); assertEquals("image/png",result.tipo()); assertEquals(1L,result.productoId());
        verify(productos).verificar(1L);
    }
}
