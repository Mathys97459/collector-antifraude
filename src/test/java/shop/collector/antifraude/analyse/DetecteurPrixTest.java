package shop.collector.antifraude.analyse;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DetecteurPrixTest {

    private final DetecteurPrix detecteur = new DetecteurPrix(new SeuilsProperties(50, 70, 3));

    private static BigDecimal p(String v) {
        return new BigDecimal(v);
    }

    @ParameterizedTest
    @CsvSource({"100, 150, false", "100, 150.01, true", "100, 30, false", "100, 29.99, true"})
    void lesSeuilsDeHausseEtDeBaisseSontRespectes(String ancien, String nouveau, boolean suspect) {
        assertThat(detecteur.motif(p(ancien), p(nouveau), 1).isPresent()).isEqualTo(suspect);
    }

    @Test
    void troisChangementsDansLHeureSontToleresPasQuatre() {
        assertThat(detecteur.motif(p("100"), p("101"), 3)).isEmpty();
        assertThat(detecteur.motif(p("100"), p("101"), 4)).get().asString().contains("4 changements");
    }

    @Test
    void laVariationEstCalculeeEnPourcentage() {
        assertThat(DetecteurPrix.variation(p("80"), p("100"))).isEqualByComparingTo("25.00");
        assertThat(DetecteurPrix.variation(p("200"), p("50"))).isEqualByComparingTo("-75.00");
    }
}
