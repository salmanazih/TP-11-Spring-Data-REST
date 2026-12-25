package ma.rest.spring.audit;

import org.springframework.data.rest.core.annotation.HandleAfterCreate;
import org.springframework.data.rest.core.annotation.HandleAfterDelete;
import org.springframework.data.rest.core.annotation.HandleAfterSave;
import org.springframework.data.rest.core.annotation.RepositoryEventHandler;
import org.springframework.stereotype.Component;

import ma.rest.spring.entities.Compte;
import ma.rest.spring.entities.TypeCompte;
import ma.rest.spring.util.CompteFormat;

@Component
@RepositoryEventHandler
public class CompteAuditHandler {

    private final JournalOperationRepository journal;

    public CompteAuditHandler(JournalOperationRepository journal) {
        this.journal = journal;
    }

    @HandleAfterCreate
    public void apresCreation(Compte compte) {
        journal.save(new JournalOperation(
                JournalOperation.Operation.CREATION,
                "Compte",
                compte.getId(),
                "Solde " + CompteFormat.montant(compte.getSolde()) + " · " + libelle(compte.getType())));
    }

    @HandleAfterSave
    public void apresModification(Compte compte) {
        journal.save(new JournalOperation(
                JournalOperation.Operation.MODIFICATION,
                "Compte",
                compte.getId(),
                "Nouveau solde " + CompteFormat.montant(compte.getSolde())));
    }

    @HandleAfterDelete
    public void apresSuppression(Compte compte) {
        journal.save(new JournalOperation(
                JournalOperation.Operation.SUPPRESSION,
                "Compte",
                compte.getId(),
                "Compte " + compte.getId() + " supprimé"));
    }

    private String libelle(TypeCompte type) {
        if (type == null) {
            return "type inconnu";
        }
        return type == TypeCompte.EPARGNE ? "épargne" : "courant";
    }
}
