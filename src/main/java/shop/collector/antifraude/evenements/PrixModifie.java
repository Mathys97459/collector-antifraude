package shop.collector.antifraude.evenements;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** Champs lus dans article.prix-modifie, contrat public publié par le service articles. */
public record PrixModifie(UUID articleId, String vendeurId, BigDecimal ancienPrix, BigDecimal nouveauPrix,
                          Instant modifieLe) {
}
