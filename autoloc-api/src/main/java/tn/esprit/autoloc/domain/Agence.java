package tn.esprit.autoloc.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Agence {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAgence;

    private String nom;

    private String ville;

    private String adresse;

    private String telephone;

    @Column(name = "effectif")
    private Integer effectif = 0;

    @OneToMany(mappedBy = "agence", fetch = FetchType.EAGER, cascade = CascadeType.PERSIST)
    private Set<Vehicule> vehicules = new HashSet<>();

    // WRITE_ONLY : lu depuis le JSON reçu (structure imbriquée), jamais renvoyé
    @OneToMany(mappedBy = "agence", fetch = FetchType.LAZY)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Set<Employe> employees = new HashSet<>();

    // Méthodes de symétrie (étape 10)
    public void addEmploye(Employe e) {
        employees.add(e);
        e.setAgence(this);
    }

    public void removeEmploye(Employe e) {
        employees.remove(e);
        e.setAgence(null);
    }
}