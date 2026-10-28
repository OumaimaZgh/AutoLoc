
package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.exception.ResourceNotFoundException;

import java.util.List;

@RequiredArgsConstructor
public abstract class GenericServiceImpl<T, ID>
        implements IGenericService<T, ID> {

    protected final JpaRepository<T, ID> repository;

    // Méthodes abstraites spécifiques à chaque entité
    protected abstract String getEntityName();

    protected abstract ID getId(T entity);

    protected abstract void setFields(T source, T target);

    @Override
    public abstract boolean check(T entity, boolean isNew);

    // Créer une entité
    @Override
    public T create(T entity) {
        if (getId(entity) != null) {
            throw new IllegalArgumentException(
                    getEntityName() + " possède déjà un identifiant"
            );
        }

        if (!check(entity, true)) {
            throw new IllegalArgumentException(
                    getEntityName() + " invalide"
            );
        }

        return repository.save(entity);
    }

    // Rechercher une entité par son identifiant
    @Override
    public T findById(ID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        getEntityName(), String.valueOf(id)
                ));
    }

    // Récupérer toutes les entités
    @Override
    public List<T> findAll() {
        return repository.findAll();
    }

    // Modifier une entité existante
    @Override
    public T update(ID id, T entity) {
        T existing = findById(id);

        if (!check(entity, false)) {
            throw new IllegalArgumentException(
                    getEntityName() + " invalide"
            );
        }

        setFields(entity, existing);

        return repository.save(existing);
    }

    // Supprimer une entité
    @Override
    public void deleteById(ID id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException(
                    getEntityName() + " introuvable : " + id
            );
        }

        repository.deleteById(id);
    }
}
