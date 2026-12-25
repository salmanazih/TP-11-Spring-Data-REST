package ma.rest.spring.web;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ma.rest.spring.entities.Compte;
import ma.rest.spring.entities.TypeCompte;
import ma.rest.spring.repositories.CompteRepository;
import ma.rest.spring.util.Montants;

@RestController
@RequestMapping("/api/statistiques")
public class StatistiquesController {

    private final CompteRepository compteRepository;

    public StatistiquesController(CompteRepository compteRepository) {
        this.compteRepository = compteRepository;
    }

    @GetMapping("/comptes")
    public StatistiquesComptes statistiques() {
        List<Compte> comptes = compteRepository.findAll();
        Map<TypeCompte, Long> nombreParType = new EnumMap<>(TypeCompte.class);
        Map<TypeCompte, Double> encoursParType = new EnumMap<>(TypeCompte.class);

        for (TypeCompte type : TypeCompte.values()) {
            nombreParType.put(type, 0L);
            encoursParType.put(type, 0.0);
        }

        double encoursTotal = 0.0;
        for (Compte compte : comptes) {
            TypeCompte type = compte.getType();
            nombreParType.merge(type, 1L, Long::sum);
            encoursParType.merge(type, compte.getSolde(), Double::sum);
            encoursTotal += compte.getSolde();
        }

        for (TypeCompte type : TypeCompte.values()) {
            encoursParType.put(type, Montants.arrondir(encoursParType.get(type)));
        }

        double moyenne = comptes.isEmpty() ? 0.0 : encoursTotal / comptes.size();
        return new StatistiquesComptes(
                comptes.size(),
                Montants.arrondir(encoursTotal),
                Montants.arrondir(moyenne),
                nombreParType,
                encoursParType);
    }
}
