package ma.fstm.ilisi.location.model;

import jakarta.persistence.*;

@Entity
@Table(name = "vehicule", uniqueConstraints = @UniqueConstraint(columnNames = {"matricule"}))
public class Vehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private String matricule;

    @Column(nullable=false)
    private String marque;

    @Column(nullable=false)
    private String modele;

    @Column(name="prix_jour", nullable=false)
    private double prixJour;

    @Column(nullable=false)
    private boolean disponible = true;

    public Vehicule() {}

    public Long getId() { return id; }

    public String getMatricule() { return matricule; }
    public void setMatricule(String matricule) { this.matricule = matricule; }

    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }

    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }

    public double getPrixJour() { return prixJour; }
    public void setPrixJour(double prixJour) { this.prixJour = prixJour; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    @Override
    public String toString() {
        return matricule + " - " + marque + " " + modele + " (" + prixJour + "/jour)";
    }
}
