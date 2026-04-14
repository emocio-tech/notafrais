package fr.alderanconseil.notafrais.services;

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

    static final String ORS_API_KEY = "5b3ce35978d1ac0a1b2c3d4e5f67890123456789abcdef0123456789abcdef01";
    private static final String GEOCODE_URL = "https://api.openrouteservice.org/geocode/search";
    private static final String DIRECTIONS_URL = "https://api.openrouteservice.org/v2/directions/driving-car";
    private static final double INDEMNITE_PAR_KM = 0.529;

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private String appel(String url) throws Exception {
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
        String params = "api_key=" + ORS_API_KEY
                + "&text=" + URLEncoder.encode(adresse, StandardCharsets.UTF_8)
                + "&boundary.country=FR";
        return appel(GEOCODE_URL + "?" + params);
    }

    /**
     * Distance routière en kilomètres entre deux couples de coordonnées "lon,lat".
     */
    public double distanceKm(String depart, String arrivee) throws Exception {
        String params = "api_key=" + ORS_API_KEY
                + "&start=" + URLEncoder.encode(depart, StandardCharsets.UTF_8)
                + "&end=" + URLEncoder.encode(arrivee, StandardCharsets.UTF_8);
        return extraireDistance(appel(DIRECTIONS_URL + "?" + params));
    }

    public double indemniteKm(double distanceKm) {
        return Math.round(distanceKm * INDEMNITE_PAR_KM * 100) / 100.0;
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
