package pl.robert.hexagonal.adapter.out.persistence;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface ConversionHistoryJpaRepository extends JpaRepository<ConversionHistoryEntity, Long> {
    List<ConversionHistoryEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
