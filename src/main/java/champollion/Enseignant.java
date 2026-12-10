package champollion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Un enseignant est caractérisé par les informations suivantes : son nom, son adresse email, et son service prévu,
 * et son emploi du temps.
 */
public class Enseignant extends Personne {

    /** Seuil (en heures équivalent TD) en dessous duquel un enseignant est en sous-service */
    public static final int SERVICE_STATUTAIRE = 192;

    /** Le service prévu, par UE */
    private final Map<UE, ServicePrevu> enseignements = new LinkedHashMap<>();

    /** Les interventions planifiées */
    private final List<Intervention> interventionsPlanifiees = new ArrayList<>();

    public Enseignant(String nom, String email) {
        super(nom, email);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant en "heures équivalent TD" Pour le calcul : 1 heure
     * de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure de TP vaut 0,75h
     * "équivalent TD"
     *
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevues() {
        double total = 0;
        for (ServicePrevu s : enseignements.values()) {
            total += s.equivalentTD();
        }
        return (int) Math.round(total);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant dans l'UE spécifiée en "heures équivalent TD" Pour
     * le calcul : 1 heure de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure
     * de TP vaut 0,75h "équivalent TD"
     *
     * @param ue l'UE concernée
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevuesPourUE(UE ue) {
        ServicePrevu s = enseignements.get(ue);
        return s == null ? 0 : (int) Math.round(s.equivalentTD());
    }

    /**
     * Ajoute un enseignement au service prévu pour cet enseignant
     *
     * @param ue l'UE concernée
     * @param volumeCM le volume d'heures de cours magistral
     * @param volumeTD le volume d'heures de TD
     * @param volumeTP le volume d'heures de TP
     * @throws IllegalArgumentException si l'UE est null ou si un volume est négatif
     */
    public void ajouteEnseignement(UE ue, int volumeCM, int volumeTD, int volumeTP) {
        if (ue == null) {
            throw new IllegalArgumentException("L'UE ne peut pas être null");
        }
        if (volumeCM < 0 || volumeTD < 0 || volumeTP < 0) {
            throw new IllegalArgumentException("Les volumes horaires doivent être positifs ou nuls");
        }
        ServicePrevu s = enseignements.get(ue);
        if (s == null) {
            enseignements.put(ue, new ServicePrevu(this, ue, volumeCM, volumeTD, volumeTP));
        } else {
            s.ajouteVolumes(volumeCM, volumeTD, volumeTP);
        }
    }

    /**
     * Ajoute une intervention planifiée pour cet enseignant. On vérifie que l'intervention ne fait pas dépasser le
     * service prévu pour cet enseignant, cette UE et ce type d'intervention.
     *
     * @param inter l'intervention à ajouter
     * @throws IllegalArgumentException si l'intervention est null, concerne un autre enseignant, ou porte sur une UE
     * ne faisant pas partie du service prévu
     * @throws IllegalStateException si l'intervention fait dépasser le service prévu
     */
    public void ajouteIntervention(Intervention inter) {
        if (inter == null) {
            throw new IllegalArgumentException("L'intervention ne peut pas être null");
        }
        if (inter.getIntervenant() != this) {
            throw new IllegalArgumentException("Cette intervention concerne un autre enseignant");
        }
        if (!enseignements.containsKey(inter.getMatiere())) {
            throw new IllegalArgumentException(
                    "L'UE " + inter.getMatiere() + " ne fait pas partie du service prévu de " + getNom());
        }
        int reste = resteAPlanifier(inter.getMatiere(), inter.getType());
        if (inter.getDuree() > reste) {
            throw new IllegalStateException(String.format(
                    "Service prévu dépassé pour %s en %s (%s) : reste %dh, intervention de %dh",
                    getNom(), inter.getMatiere(), inter.getType(), reste, inter.getDuree()));
        }
        interventionsPlanifiees.add(inter);
    }

    /**
     * Calcule le nombre d'heures restant à planifier pour cet enseignant, dans l'UE et pour le type d'intervention
     * donnés. Les interventions annulées ne sont pas comptées.
     *
     * @param ue l'UE concernée
     * @param type le type d'intervention
     * @return la différence entre le volume prévu et le volume planifié
     */
    public int resteAPlanifier(UE ue, TypeIntervention type) {
        ServicePrevu s = enseignements.get(ue);
        int prevu = s == null ? 0 : s.getVolume(type);
        int planifie = 0;
        for (Intervention i : interventionsPlanifiees) {
            if (!i.isAnnulee() && i.getMatiere() == ue && i.getType() == type) {
                planifie += i.getDuree();
            }
        }
        return prevu - planifie;
    }

    /**
     * @return true si l'enseignant a moins de 192 heures prévues (équivalent TD)
     */
    public boolean enSousService() {
        return heuresPrevues() < SERVICE_STATUTAIRE;
    }

    /**
     * @return les interventions planifiées pour cet enseignant (lecture seule)
     */
    public List<Intervention> getInterventionsPlanifiees() {
        return Collections.unmodifiableList(interventionsPlanifiees);
    }

    /**
     * @return le service prévu de cet enseignant, par UE (lecture seule)
     */
    public Map<UE, ServicePrevu> getEnseignements() {
        return Collections.unmodifiableMap(enseignements);
    }
}
