package shop.collector.antifraude.analyse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.test.web.servlet.MockMvc;

import shop.collector.antifraude.EnvoiKafka;
import shop.collector.antifraude.Jetons;
import shop.collector.antifraude.TestDeService;
import shop.collector.antifraude.evenements.Topics;

/** Critères d'acceptation de l'US11 (Mathys97459/collector-app#18). */
@TestDeService
class AntifraudeTest {

    @Autowired
    EmbeddedKafkaBroker broker;

    @Autowired
    AnalyseRepository analyses;

    @Autowired
    KafkaListenerEndpointRegistry consommateurs;

    @Autowired
    MockMvc mvc;

    private void changementDePrix(UUID article, String ancien, String nouveau, Instant le) throws Exception {
        EnvoiKafka.envoyer(broker, Topics.PRIX_MODIFIE, article.toString(), """
            {"articleId":"%s","vendeurId":"v-30","categorieId":"%s","titre":"Montre","ancienPrix":%s,"nouveauPrix":%s,
             "modifieLe":"%s"}""".formatted(article, UUID.randomUUID(), ancien, nouveau, le));
    }

    private void attendreAnalyses(UUID article, int nombre) {
        await().atMost(Duration.ofSeconds(20)).until(() -> analyses.findByArticleId(article).size() == nombre);
    }

    @Test
    void uneHausseAuDelaDuSeuilEstMarqueeSuspecte() throws Exception {
        UUID article = UUID.randomUUID();
        changementDePrix(article, "100", "300", Instant.now());
        attendreAnalyses(article, 1);

        Analyse analyse = analyses.findByArticleId(article).getFirst();
        assertThat(analyse.isSuspect()).isTrue();
        assertThat(analyse.getMotif()).startsWith("Hausse de 200.00 %");
    }

    @Test
    void uneBaisseOrdinaireNEstPasSuspecte() throws Exception {
        UUID article = UUID.randomUUID();
        changementDePrix(article, "100", "90", Instant.now());
        attendreAnalyses(article, 1);

        assertThat(analyses.findByArticleId(article).getFirst().isSuspect()).isFalse();
    }

    @Test
    void chaqueEvenementEstRecuMemeSiLAntifraudeAEteArreteePuisRelancee() throws Exception {
        MessageListenerContainer consommateur = consommateurs.getListenerContainer("antifraude-prix");
        UUID article = UUID.randomUUID();
        consommateur.stop();
        try {
            Instant debut = Instant.now();
            for (int i = 0; i < 3; i++) {
                changementDePrix(article, "100", "95", debut.plusSeconds(i * 600L));
            }
            Thread.sleep(1000);
            assertThat(analyses.findByArticleId(article)).isEmpty();
        } finally {
            consommateur.start();
        }
        attendreAnalyses(article, 3);
    }

    @Test
    void unEvenementRejoueNestAnalyseQuUneFois() throws Exception {
        UUID article = UUID.randomUUID();
        Instant le = Instant.now();
        changementDePrix(article, "100", "95", le);
        changementDePrix(article, "100", "95", le);
        attendreAnalyses(article, 1);
        Thread.sleep(1000);

        assertThat(analyses.findByArticleId(article)).hasSize(1);
    }

    @Test
    void desChangementsTropFrequentsSontSuspects() throws Exception {
        UUID article = UUID.randomUUID();
        Instant debut = Instant.now();
        for (int i = 0; i < 4; i++) {
            changementDePrix(article, "100", "99", debut.plusSeconds(i * 60L));
        }
        attendreAnalyses(article, 4);

        assertThat(analyses.findByArticleId(article)).filteredOn(Analyse::isSuspect).singleElement()
            .extracting(Analyse::getMotif).asString().startsWith("4 changements");
    }

    @Test
    void seulLAdministrateurVoitLesAlertes() throws Exception {
        mvc.perform(get("/api/antifraude/alertes")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/antifraude/alertes").with(Jetons.vendeur("v-30"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/antifraude/alertes").with(Jetons.admin())).andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }
}
