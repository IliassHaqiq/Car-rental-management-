package ma.fstm.ilisi.location.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "location")
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="client_id", nullable=false)
    private Client client;

    @ManyToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="vehicule_id", nullable=false)
    private Vehicule vehicule;

    @Column(name="date_debut", nullable=false)
    private LocalDate dateDebut;

    @Column(name="date_fin", nullable=false)
    private LocalDate dateFin;

    @Column(name="date_retour")
    private LocalDate dateRetour;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private StatutLocation statut = StatutLocation.RESERVEE;

    @Column(name="montant_total", nullable=false)
    private double montantTotal;

    @Column(name="penalite_retard", nullable=false)
    private double penaliteRetard = 0.0;

    @Column(name="coef_retard", nullable=false)
    private double coefRetard = 1.5;

    @Column(name="total_a_payer", nullable=false)
    private double totalAPayer = 0.0;

    public Location() {}

    public Long getId() { return id; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public Vehicule getVehicule() { return vehicule; }
    public void setVehicule(Vehicule vehicule) { this.vehicule = vehicule; }

    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }

    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }

    public LocalDate getDateRetour() { return dateRetour; }
    public void setDateRetour(LocalDate dateRetour) { this.dateRetour = dateRetour; }

    public StatutLocation getStatut() { return statut; }
    public void setStatut(StatutLocation statut) { this.statut = statut; }

    public double getMontantTotal() { return montantTotal; }
    public void setMontantTotal(double montantTotal) { this.montantTotal = montantTotal; }

    public double getPenaliteRetard() { return penaliteRetard; }
    public void setPenaliteRetard(double penaliteRetard) { this.penaliteRetard = penaliteRetard; }

    public double getCoefRetard() { return coefRetard; }
    public void setCoefRetard(double coefRetard) { this.coefRetard = coefRetard; }

    public double getTotalAPayer() { return totalAPayer; }
    public void setTotalAPayer(double totalAPayer) { this.totalAPayer = totalAPayer; }
}
