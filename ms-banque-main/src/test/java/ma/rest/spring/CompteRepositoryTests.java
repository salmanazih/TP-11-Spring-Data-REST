package ma.rest.spring;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Date;

import javax.persistence.EntityManager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import ma.rest.spring.entities.Client;
import ma.rest.spring.entities.Compte;
import ma.rest.spring.entities.TypeCompte;
import ma.rest.spring.repositories.ClientRepository;
import ma.rest.spring.repositories.CompteRepository;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CompteRepositoryTests {

    @Autowired
    private CompteRepository compteRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private RepositoryRestConfiguration restConfiguration;

    @Autowired
    private EntityManager entityManager;

    @Test
    void lesIdentifiantsSontExposesDansLesReponsesJson() {
        assertThat(restConfiguration.isIdExposedFor(Compte.class)).isTrue();
        assertThat(restConfiguration.isIdExposedFor(Client.class)).isTrue();
    }

    @Test
    void laRechercheParTypeRetourneUniquementLeTypeDemande() {
        Client client = clientRepository.save(new Client(null, "Testeur", "test@banque.ma"));
        compteRepository.save(new Compte(null, 1000.0, new Date(), TypeCompte.COURANT, client));
        compteRepository.save(new Compte(null, 2000.0, new Date(), TypeCompte.EPARGNE, client));
        compteRepository.save(new Compte(null, 3000.0, new Date(), TypeCompte.EPARGNE, client));
        entityManager.flush();

        assertThat(compteRepository.findByType(TypeCompte.EPARGNE))
                .hasSize(2)
                .allMatch(compte -> compte.getType() == TypeCompte.EPARGNE);

        assertThat(compteRepository.findByType(TypeCompte.COURANT))
                .hasSize(1)
                .allMatch(compte -> compte.getType() == TypeCompte.COURANT);
    }

    @Test
    void unCompteEstRattacheASonClient() {
        Client client = clientRepository.save(new Client(null, "Amal", "amal@banque.ma"));
        Compte compte = compteRepository.save(new Compte(null, 500.0, new Date(), TypeCompte.COURANT, client));

        Compte recharge = compteRepository.findById(compte.getId()).orElseThrow();
        assertThat(recharge.getClient()).isNotNull();
        assertThat(recharge.getClient().getNom()).isEqualTo("Amal");
    }
}
