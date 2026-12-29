package shop.collector.antifraude.analyse;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Back-office : l'administrateur consulte les changements de prix suspects. */
@RestController
@RequestMapping("/api/antifraude/alertes")
public class AlerteController {

    public record AlerteVue(UUID articleId, String vendeurId, BigDecimal ancienPrix, BigDecimal nouveauPrix,
                            BigDecimal variation, String motif, Instant modifieLe) {
    }

    private final AnalyseRepository analyses;

    public AlerteController(AnalyseRepository analyses) {
        this.analyses = analyses;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<AlerteVue> alertes() {
        return analyses.findTop100BySuspectTrueOrderByAnalyseLeDesc().stream()
            .map(a -> new AlerteVue(a.getArticleId(), a.getVendeurId(), a.getAncienPrix(), a.getNouveauPrix(),
                a.getVariation(), a.getMotif(), a.getModifieLe()))
            .toList();
    }
}
