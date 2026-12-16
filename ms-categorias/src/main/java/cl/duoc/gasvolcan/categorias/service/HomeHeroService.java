package cl.duoc.gasvolcan.categorias.service;

import cl.duoc.gasvolcan.categorias.model.HeroSlide;
import cl.duoc.gasvolcan.categorias.repository.HeroSlideRepository;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class HomeHeroService {

    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final Set<String> TIPOS = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");

    private final HeroSlideRepository slides;
    private final Path directorio;

    public HomeHeroService(HeroSlideRepository slides, @Value("${app.home.upload-dir:uploads/home/hero}") String uploadDir) {
        this.slides = slides;
        this.directorio = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Transactional(readOnly = true)
    public List<HeroSlide.Vista> listarPublico() {
        return slides.findByActivoTrueOrderByOrdenAscFechaCreacionDescIdDesc().stream().map(this::vista).toList();
    }

    @Transactional(readOnly = true)
    public List<HeroSlide.Vista> listarAdmin() {
        return slides.findAllByOrderByOrdenAscFechaCreacionDescIdDesc().stream().map(this::vista).toList();
    }

    @Transactional
    public HeroSlide.Vista crear(MultipartFile imagen, String alt, Integer orden, Boolean activo) {
        if (imagen == null || imagen.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona una imagen.");
        }
        if (imagen.getSize() > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La imagen supera el máximo de 5 MB.");
        }
        String contentType = imagen.getContentType() == null ? "" : imagen.getContentType().toLowerCase(Locale.ROOT);
        if (!TIPOS.contains(contentType)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formato no permitido. Usa JPG, PNG, WEBP o GIF.");
        }
        String nombre = guardarArchivo(imagen);
        try {
            String altLimpio = alt == null ? "" : alt.strip();
            if (altLimpio.length() > 160) altLimpio = altLimpio.substring(0, 160);
            HeroSlide slide = new HeroSlide(nombre, altLimpio, orden, activo);
            return vista(slides.save(slide));
        } catch (RuntimeException e) {
            borrarArchivo(nombre);
            throw e;
        }
    }

    @Transactional
    public void eliminar(long id) {
        HeroSlide slide = slides.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró la foto del hero."));
        slides.delete(slide);
        borrarArchivo(slide.getImagenNombre());
    }

    public Path resolverArchivo(String nombre) {
        if (nombre == null || nombre.isBlank() || nombre.contains("..") || nombre.contains("/") || nombre.contains("\\")) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagen no encontrada.");
        }
        Path ruta = directorio.resolve(nombre).normalize();
        if (!ruta.startsWith(directorio) || !Files.exists(ruta)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagen no encontrada.");
        }
        return ruta;
    }

    private HeroSlide.Vista vista(HeroSlide slide) {
        return slide.vista("/api/v1/home/hero/imagen/" + slide.getImagenNombre());
    }

    private String guardarArchivo(MultipartFile imagen) {
        String extension = extension(imagen);
        String nombre = UUID.randomUUID() + extension;
        try {
            Files.createDirectories(directorio);
            Path destino = directorio.resolve(nombre).normalize();
            try (InputStream entrada = imagen.getInputStream()) {
                Files.copy(entrada, destino, StandardCopyOption.REPLACE_EXISTING);
            }
            return nombre;
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo guardar la imagen.");
        }
    }

    private void borrarArchivo(String nombre) {
        try {
            if (nombre == null || nombre.isBlank()) return;
            Path ruta = directorio.resolve(nombre).normalize();
            if (ruta.startsWith(directorio)) Files.deleteIfExists(ruta);
        } catch (IOException ignored) {
        }
    }

    private String extension(MultipartFile imagen) {
        String original = imagen.getOriginalFilename();
        if (original != null) {
            int punto = original.lastIndexOf('.');
            if (punto >= 0) {
                String ext = original.substring(punto).toLowerCase(Locale.ROOT);
                if (Set.of(".jpg", ".jpeg", ".png", ".webp", ".gif").contains(ext)) {
                    return ext.equals(".jpeg") ? ".jpg" : ext;
                }
            }
        }
        String tipo = imagen.getContentType() == null ? "" : imagen.getContentType().toLowerCase(Locale.ROOT);
        return switch (tipo) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            default -> ".jpg";
        };
    }
}
