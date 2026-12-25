package ma.rest.spring.web;

import java.util.Map;

import ma.rest.spring.entities.TypeCompte;

public record StatistiquesComptes(
        int nombreComptes,
        double encoursTotal,
        double soldeMoyen,
        Map<TypeCompte, Long> nombreParType,
        Map<TypeCompte, Double> encoursParType) {
}
