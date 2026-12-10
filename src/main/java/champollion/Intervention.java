package champollion;

import java.util.Date;

/**
 * Une intervention planifiée d'un enseignant, dans une UE, une salle, à une date donnée.
 */
public class Intervention {
    private final Salle lieu;
    private final UE matiere;
    private final Enseignant intervenant;
    private final TypeIntervention type;
    private Date debut;
    private int duree;
    private boolean annulee = false;
    private int heureDebut;

    /**
     * @param lieu la salle de l'intervention
     * @param matiere l'UE concernée
     * @param intervenant l'enseignant qui effectue l'intervention
     * @param type le type d'intervention (CM, TD, TP)
     * @param debut la date de l'intervention
     * @param duree la durée de l'intervention, en heures (strictement positive)
     * @param heureDebut l'heure de début
     */
    public Intervention(Salle lieu, UE matiere, Enseignant intervenant, TypeIntervention type,
            Date debut, int duree, int heureDebut) {
        if (duree <= 0) {
            throw new IllegalArgumentException("La durée doit être strictement positive");
        }
        this.lieu = lieu;
        this.matiere = matiere;
        this.intervenant = intervenant;
        this.type = type;
        this.debut = debut;
        this.duree = duree;
        this.heureDebut = heureDebut;
    }

    public Salle getLieu() {
        return lieu;
    }

    public UE getMatiere() {
        return matiere;
    }

    public Enseignant getIntervenant() {
        return intervenant;
    }

    public TypeIntervention getType() {
        return type;
    }

    public Date getDebut() {
        return debut;
    }

    public void setDebut(Date debut) {
        this.debut = debut;
    }

    public int getDuree() {
        return duree;
    }

    public boolean isAnnulee() {
        return annulee;
    }

    public void setAnnulee(boolean annulee) {
        this.annulee = annulee;
    }

    public int getHeureDebut() {
        return heureDebut;
    }

    public void setHeureDebut(int heureDebut) {
        this.heureDebut = heureDebut;
    }
}
