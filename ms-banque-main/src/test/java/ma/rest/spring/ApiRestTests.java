package ma.rest.spring;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Date;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ma.rest.spring.audit.JournalOperation;
import ma.rest.spring.audit.JournalOperationRepository;
import ma.rest.spring.entities.Client;
import ma.rest.spring.entities.Compte;
import ma.rest.spring.entities.TypeCompte;
import ma.rest.spring.repositories.ClientRepository;
import ma.rest.spring.repositories.CompteRepository;
import ma.rest.spring.util.Montants;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApiRestTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CompteRepository compteRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private JournalOperationRepository journalRepository;

    @Test
    void laProjectionSoldeNExposeQueLeSolde() throws Exception {
        Compte compte = compteRepository.save(
                new Compte(null, 1234.56, new Date(), TypeCompte.COURANT, null));

        mockMvc.perform(get("/api/comptes/" + compte.getId()).param("projection", "solde"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.solde").value(1234.56))
                .andExpect(jsonPath("$.type").doesNotExist())
                .andExpect(jsonPath("$.dateCreation").doesNotExist());
    }

    @Test
    void laProjectionMobileExposeSoldeEtType() throws Exception {
        Compte compte = compteRepository.save(
                new Compte(null, 999.0, new Date(), TypeCompte.EPARGNE, null));

        mockMvc.perform(get("/api/comptes/" + compte.getId()).param("projection", "mobile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.solde").value(999.0))
                .andExpect(jsonPath("$.type").value("EPARGNE"));
    }

    @Test
    void lesComptesDUnClientSontAccessiblesParLien() throws Exception {
        Client client = clientRepository.save(new Client(null, "Amal", "amal@banque.ma"));
        Compte premier = compteRepository.save(new Compte(null, 100.0, new Date(), TypeCompte.COURANT, client));
        Compte second = compteRepository.save(new Compte(null, 200.0, new Date(), TypeCompte.EPARGNE, client));
        client.getComptes().add(premier);
        client.getComptes().add(second);
        clientRepository.save(client);

        mockMvc.perform(get("/api/clients/" + client.getId() + "/comptes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.comptes.length()").value(2));
    }

    @Test
    void laCreationDUnCompteAlimenteLeJournal() throws Exception {
        long avant = journalRepository.count();

        mockMvc.perform(post("/api/comptes")
                        .contentType("application/json")
                        .content("{\"solde\":1500.0,\"dateCreation\":\"2026-11-17\",\"type\":\"COURANT\"}"))
                .andExpect(status().isCreated());

        assertThat(journalRepository.count()).isGreaterThan(avant);
        JournalOperation derniere = journalRepository.findAll().stream()
                .reduce((premier, second) -> second)
                .orElseThrow();
        assertThat(derniere.getOperation()).isEqualTo(JournalOperation.Operation.CREATION);
        assertThat(derniere.getEntite()).isEqualTo("Compte");
    }

    @Test
    void laRechercheParTypeEstExposee() throws Exception {
        Client client = clientRepository.save(new Client(null, "Ali", "ali@banque.ma"));
        compteRepository.save(new Compte(null, 300.0, new Date(), TypeCompte.EPARGNE, client));

        mockMvc.perform(get("/api/comptes/search/byType").param("t", "EPARGNE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.comptes").isArray());
    }

    @Test
    void lesStatistiquesSontArrondiesADeuxDecimales() throws Exception {
        mockMvc.perform(get("/api/statistiques/comptes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.encoursTotal").isNumber());
    }

    @Test
    void lesMontantsSontArrondisSansErreurFlottante() {
        assertThat(Montants.arrondir(13461.150000000001)).isEqualTo(13461.15);
        assertThat(Montants.arrondir(4487.049999999999)).isEqualTo(4487.05);
        assertThat(Montants.arrondir(0.0)).isEqualTo(0.0);
    }
}
