package cl.duoc.gasvolcan.categorias.controller;

import cl.duoc.gasvolcan.categorias.model.HeroSlide;
import cl.duoc.gasvolcan.categorias.service.HomeHeroService;
import java.net.URI;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/home/hero")
public class HomeHeroController {

    private final HomeHeroService hero;

    public HomeHeroController(HomeHeroService hero) {
        this.hero = hero;
    }

    @GetMapping
    public List<HeroSlide.Vista> listar() {
        return hero.listarPublico();
    }

    @GetMapping("/admin")
    public List<HeroSlide.Vista> listarAdmin() {
        return hero.listarAdmin();
    }

    @GetMapping("/imagen/{nombre}")
    public ResponseEntity<Resource> imagen(@PathVariable String nombre) {
        Path ruta = hero.resolverArchivo(nombre);
        Resource recurso = new FileSystemResource(ruta);
        MediaType tipo = MediaTypeFactory.getMediaType(recurso).orElse(MediaType.APPLICATION_OCTET_STREAM);
        return ResponseEntity.ok()
                .contentType(tipo)
                .cacheControl(CacheControl.maxAge(30, TimeUnit.DAYS).cachePublic())
                .body(recurso);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<HeroSlide.Vista> crear(
            @RequestParam("imagen") MultipartFile imagen,
            @RequestParam(value = "alt", required = false) String alt,
            @RequestParam(value = "orden", required = false) Integer orden,
            @RequestParam(value = "activo", required = false) Boolean activo) {
        HeroSlide.Vista creada = hero.crear(imagen, alt, orden, activo);
        return ResponseEntity.created(URI.create("/api/v1/home/hero/" + creada.id())).body(creada);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable long id) {
        hero.eliminar(id);
    }
}
