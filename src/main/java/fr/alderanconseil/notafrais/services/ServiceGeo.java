package fr.alderanconseil.notafrais.services;

import fr.alderanconseil.notafrais.erreurs.ErreurMetier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Calcul de distance domicile-client pour les frais kilométriques,
 * via les API de géocodage et d'itinéraire OpenRouteService.
 */
@Service
public class ServiceGeo {

    private static final String GEOCODE_URL = "https://api.openrouteservice.org/geocode/search";
    private static final String DIRECTIONS_URL = "https://api.openrouteservice.org/v2/directions/driving-car";

    @Value("${GEO_API_KEY:}")
    private String cleApi;

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private final ServiceIndemnitesKm serviceIndemnitesKm;

    public ServiceGeo(ServiceIndemnitesKm serviceIndemnitesKm) {
        this.serviceIndemnitesKm = serviceIndemnitesKm;
    }

    /**
     * Récupère la clé d'API de géocodage.
     *
     * @throws ErreurMetier si la variable d'environnement GEO_API_KEY n'est pas renseignée
     */
    private String recupererCleApi() {
        if (cleApi == null || cleApi.isBlank()) {
            throw new ErreurMetier(
                    "Clé d'API de géocodage absente : renseigner la variable d'environnement GEO_API_KEY.");
        }
        return cleApi;
    }

    private String appeler(String url) throws Exception {
        HttpRequest requete = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(5))
                .GET()
                .build();
        HttpResponse<String> reponse = client.send(requete, HttpResponse.BodyHandlers.ofString());
        return reponse.body();
    }

    /**
     * Géocode une adresse et renvoie la réponse brute de l'API.
     */
    public String geocoder(String adresse) throws Exception {
        String params = "api_key=" + recupererCleApi()
                + "&text=" + URLEncoder.encode(adresse, StandardCharsets.UTF_8)
                + "&boundary.country=FR";
        return appeler(GEOCODE_URL + "?" + params);
    }

    /**
     * Calcule la distance routière en kilomètres entre deux couples de coordonnées "lon,lat".
     */
    public double calculerDistanceKm(String depart, String arrivee) throws Exception {
        String params = "api_key=" + recupererCleApi()
                + "&start=" + URLEncoder.encode(depart, StandardCharsets.UTF_8)
                + "&end=" + URLEncoder.encode(arrivee, StandardCharsets.UTF_8);
        return extraireDistance(appeler(DIRECTIONS_URL + "?" + params));
    }

    /**
     * Calcule l'indemnité kilométrique d'une distance donnée, selon le barème
     * de la puissance fiscale du véhicule.
     *
     * @throws fr.alderanconseil.notafrais.erreurs.BaremeInconnu si aucun barème ne couvre cette puissance
     */
    public double calculerIndemniteKm(int puissanceFiscale, double distanceKm) {
        return serviceIndemnitesKm.calculerIndemnite(puissanceFiscale, distanceKm);
    }

    private double extraireDistance(String reponse) {
        int i = reponse.indexOf("\"distance\":");
        if (i < 0) {
            return 0.0;
        }
        int debut = i + "\"distance\":".length();
        int fin = debut;
        while (fin < reponse.length() && "-0123456789.eE".indexOf(reponse.charAt(fin)) >= 0) {
            fin++;
        }
        double metres = Double.parseDouble(reponse.substring(debut, fin));
        return Math.round(metres / 100.0) / 10.0;
    }
}
