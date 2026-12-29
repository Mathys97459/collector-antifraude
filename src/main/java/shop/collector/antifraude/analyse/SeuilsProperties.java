package shop.collector.antifraude.analyse;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Seuils de détection (hypothèses du POC, à confirmer avec la MOA et la sécurité).
 *
 * @param hausseMaxPourcent    hausse de prix, en %, au-delà de laquelle le changement est suspect
 * @param baisseMaxPourcent    baisse de prix, en %, au-delà de laquelle le changement est suspect (prix d'appel)
 * @param changementsMaxParHeure nombre de changements de prix d'un article en une heure au-delà duquel il est suspect
 */
@ConfigurationProperties("antifraude.seuils")
public record SeuilsProperties(double hausseMaxPourcent, double baisseMaxPourcent, int changementsMaxParHeure) {
}
