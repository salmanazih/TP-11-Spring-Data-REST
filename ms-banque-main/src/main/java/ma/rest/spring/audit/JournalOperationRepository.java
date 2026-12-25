package ma.rest.spring.audit;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.data.rest.core.annotation.RestResource;

import java.util.List;

@RepositoryRestResource(path = "journal", collectionResourceRel = "operations", itemResourceRel = "operation")
public interface JournalOperationRepository extends JpaRepository<JournalOperation, Long> {

    @RestResource(path = "parEntite", rel = "parEntite")
    List<JournalOperation> findByEntiteOrderByHorodatageDesc(@Param("entite") String entite);

    @Override
    @RestResource(exported = false)
    void deleteAll();

    @Override
    @RestResource(exported = false)
    void deleteById(Long id);
}
