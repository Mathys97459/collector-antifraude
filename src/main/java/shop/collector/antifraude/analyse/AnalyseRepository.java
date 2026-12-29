package shop.collector.antifraude.analyse;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AnalyseRepository extends JpaRepository<Analyse, UUID> {

    boolean existsByArticleIdAndModifieLe(UUID articleId, Instant modifieLe);

    long countByArticleIdAndModifieLeAfter(UUID articleId, Instant depuis);

    List<Analyse> findTop100BySuspectTrueOrderByAnalyseLeDesc();

    List<Analyse> findByArticleId(UUID articleId);
}
