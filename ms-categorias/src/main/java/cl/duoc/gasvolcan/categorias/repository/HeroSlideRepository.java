package cl.duoc.gasvolcan.categorias.repository;

import cl.duoc.gasvolcan.categorias.model.HeroSlide;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HeroSlideRepository extends JpaRepository<HeroSlide, Long> {
    List<HeroSlide> findAllByOrderByOrdenAscFechaCreacionDescIdDesc();
    List<HeroSlide> findByActivoTrueOrderByOrdenAscFechaCreacionDescIdDesc();
}
