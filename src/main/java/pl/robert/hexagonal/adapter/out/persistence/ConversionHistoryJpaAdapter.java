package pl.robert.hexagonal.adapter.out.persistence;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import pl.robert.hexagonal.application.port.out.ConversionHistoryRepository;
import pl.robert.hexagonal.domain.model.ConversionRecord;

import java.util.List;

@Repository
public class ConversionHistoryJpaAdapter implements ConversionHistoryRepository {


    private final ConversionHistoryJpaRepository jpa;

    ConversionHistoryJpaAdapter(ConversionHistoryJpaRepository jpa) { this.jpa = jpa; }

    @Override
    public ConversionRecord save(ConversionRecord r) {
        return toDomain(jpa.save(toEntity(r)));
    }

    @Override
    public List<ConversionRecord> findRecent(int limit) {
        return jpa.findAllByOrderByCreatedAtDesc(PageRequest.of(0, limit))
                .stream().map(this::toDomain).toList();
    }

    private ConversionHistoryEntity toEntity(ConversionRecord r) {
        return new ConversionHistoryEntity(
                r.currency(),
                r.amount(),
                r.rate(),
                r.createdAt(),
                r.resultPln()
        );
    }

    private ConversionRecord toDomain(ConversionHistoryEntity entity) {
        return new ConversionRecord(
                entity.getId(),
                entity.getCurrency(),
                entity.getAmount(),
                entity.getRate(),
                entity.getResultPln(),
                entity.getCreatedAt()
        );
    }

}
