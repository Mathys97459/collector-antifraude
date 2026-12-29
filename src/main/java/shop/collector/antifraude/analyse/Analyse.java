package shop.collector.antifraude.analyse;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "analyse_prix")
public class Analyse {

    @Id
    private UUID id;

    @Column(name = "article_id", nullable = false)
    private UUID articleId;

    @Column(name = "vendeur_id", nullable = false)
    private String vendeurId;

    @Column(name = "ancien_prix", nullable = false, precision = 10, scale = 2)
    private BigDecimal ancienPrix;

    @Column(name = "nouveau_prix", nullable = false, precision = 10, scale = 2)
    private BigDecimal nouveauPrix;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal variation;

    @Column(nullable = false)
    private boolean suspect;

    private String motif;

    @Column(name = "modifie_le", nullable = false)
    private Instant modifieLe;

    @Column(name = "analyse_le", nullable = false)
    private Instant analyseLe;

    protected Analyse() {
    }

    public Analyse(UUID articleId, String vendeurId, BigDecimal ancienPrix, BigDecimal nouveauPrix,
                   BigDecimal variation, String motif, Instant modifieLe) {
        this.id = UUID.randomUUID();
        this.articleId = articleId;
        this.vendeurId = vendeurId;
        this.ancienPrix = ancienPrix;
        this.nouveauPrix = nouveauPrix;
        this.variation = variation;
        this.suspect = motif != null;
        this.motif = motif;
        this.modifieLe = modifieLe;
        this.analyseLe = Instant.now();
    }

    public UUID getArticleId() {
        return articleId;
    }

    public String getVendeurId() {
        return vendeurId;
    }

    public BigDecimal getAncienPrix() {
        return ancienPrix;
    }

    public BigDecimal getNouveauPrix() {
        return nouveauPrix;
    }

    public BigDecimal getVariation() {
        return variation;
    }

    public boolean isSuspect() {
        return suspect;
    }

    public String getMotif() {
        return motif;
    }

    public Instant getModifieLe() {
        return modifieLe;
    }

    public Instant getAnalyseLe() {
        return analyseLe;
    }
}
