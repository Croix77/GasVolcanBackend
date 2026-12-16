package cl.duoc.gasvolcan.categorias.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "hero_slides")
public class HeroSlide {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 180)
    private String imagenNombre;

    @Column(length = 160)
    private String alt;

    @Column(nullable = false)
    private Integer orden = 0;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    protected HeroSlide() {
    }

    public HeroSlide(String imagenNombre, String alt, Integer orden, Boolean activo) {
        this.imagenNombre = imagenNombre;
        this.alt = alt;
        this.orden = orden == null ? 0 : orden;
        this.activo = activo == null || activo;
        this.fechaCreacion = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getImagenNombre() { return imagenNombre; }
    public String getAlt() { return alt; }
    public Integer getOrden() { return orden; }
    public Boolean getActivo() { return activo; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }

    public Vista vista(String imagenUrl) {
        return new Vista(id, imagenUrl, alt, orden, activo, fechaCreacion);
    }

    public record Vista(Long id, String imagenUrl, String alt, Integer orden, Boolean activo, LocalDateTime fechaCreacion) {
    }
}
