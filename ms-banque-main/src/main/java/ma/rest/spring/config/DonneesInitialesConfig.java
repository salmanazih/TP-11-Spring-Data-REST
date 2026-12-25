package ma.rest.spring.config;

import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import ma.rest.spring.entities.Client;
import ma.rest.spring.entities.Compte;
import ma.rest.spring.entities.TypeCompte;
import ma.rest.spring.repositories.ClientRepository;
import ma.rest.spring.repositories.CompteRepository;

@Configuration
@Profile("!test")
public class DonneesInitialesConfig {

    private static final Logger log = LoggerFactory.getLogger(DonneesInitialesConfig.class);

    @Bean
    CommandLineRunner initialiserDonnees(CompteRepository compteRepository, ClientRepository clientRepository) {
        return args -> {
            if (compteRepository.count() > 0) {
                return;
            }

            Client amal = clientRepository.save(new Client(null, "Amal", "amal@banque.ma"));
            Client ali = clientRepository.save(new Client(null, "Ali", "ali@banque.ma"));

            compteRepository.save(new Compte(null, 4820.35, new Date(), TypeCompte.EPARGNE, amal));
            compteRepository.save(new Compte(null, 1290.00, new Date(), TypeCompte.COURANT, amal));
            compteRepository.save(new Compte(null, 7350.80, new Date(), TypeCompte.EPARGNE, ali));

            compteRepository.findAll().forEach(compte -> log.info("Compte initialisé : {}", compte));
        };
    }
}
