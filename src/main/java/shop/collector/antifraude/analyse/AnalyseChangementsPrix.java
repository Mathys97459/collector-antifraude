package shop.collector.antifraude.analyse;

import java.time.Duration;
import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;

import shop.collector.antifraude.evenements.PrixModifie;
import shop.collector.antifraude.evenements.PublieurEvenements;
import shop.collector.antifraude.evenements.Topics;

/**
 * Lit article.prix-modifie dans son propre groupe de consommateurs « antifraude ».
 * Les positions de lecture sont gardées par Kafka : arrêtée puis relancée, l'antifraude
 * reprend où elle s'était arrêtée, sans rien perdre et sans ralentir le service articles.
 * Un outil antifraude acheté s'abonnerait au même topic, dans son propre groupe, sans toucher au service articles.
 */
@Component
public class AnalyseChangementsPrix {

    private static final Logger LOG = LoggerFactory.getLogger(AnalyseChangementsPrix.class);

    private final AnalyseRepository analyses;
    private final DetecteurPrix detecteur;
    private final PublieurEvenements evenements;
    private final Counter suspects;
    private final Counter analysesFaites;

    public AnalyseChangementsPrix(AnalyseRepository analyses, DetecteurPrix detecteur, PublieurEvenements evenements,
                                  MeterRegistry metriques) {
        this.analyses = analyses;
        this.detecteur = detecteur;
        this.evenements = evenements;
        this.suspects = Counter.builder("antifraude.changements.suspects")
            .description("Changements de prix marqués suspects").register(metriques);
        this.analysesFaites = Counter.builder("antifraude.changements.analyses")
            .description("Changements de prix analysés").register(metriques);
    }

    @KafkaListener(id = "antifraude-prix", topics = Topics.PRIX_MODIFIE)
    @Transactional
    public void analyser(String message) {
        PrixModifie e = evenements.lire(message, PrixModifie.class);
        Instant modifieLe = e.modifieLe() == null ? Instant.now() : e.modifieLe();
        if (analyses.existsByArticleIdAndModifieLe(e.articleId(), modifieLe)) {
            LOG.info("Changement de prix déjà analysé pour l'article {}", e.articleId());
            return;
        }
        long dansLHeure = analyses.countByArticleIdAndModifieLeAfter(e.articleId(), modifieLe.minus(Duration.ofHours(1))) + 1;
        String motif = detecteur.motif(e.ancienPrix(), e.nouveauPrix(), dansLHeure).orElse(null);
        analyses.save(new Analyse(e.articleId(), e.vendeurId(), e.ancienPrix(), e.nouveauPrix(),
            DetecteurPrix.variation(e.ancienPrix(), e.nouveauPrix()), motif, modifieLe));
        analysesFaites.increment();
        if (motif != null) {
            suspects.increment();
            LOG.warn("Changement de prix suspect, article {}, vendeur {} : {}", e.articleId(), e.vendeurId(), motif);
        }
    }
}
