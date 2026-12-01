package com.example.frontend;
import com.example.frontend.models.BlogModel;
import com.example.frontend.repositories.BlogRepository;
import com.example.frontend.services.BlogService;
import com.example.frontend.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class BlogServiceTest {
    @Test void rechazaTituloVacio() {
        BlogRepository repo = mock(BlogRepository.class);
        assertThrows(IllegalArgumentException.class, () -> new BlogService(repo).save(new BlogModel()));
        verifyNoInteractions(repo);
    }
    @Test void ocultaBlogInactivo() {
        BlogRepository repo = mock(BlogRepository.class);
        BlogModel blog = new BlogModel(); blog.setActivo(false);
        when(repo.findById(1L)).thenReturn(Optional.of(blog));
        assertThrows(ResourceNotFoundException.class, () -> new BlogService(repo).findActivo(1L));
    }
}
