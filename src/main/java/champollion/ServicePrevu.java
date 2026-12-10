package champollion;

/**
 * Le service prévu d'un enseignant dans une UE : volumes horaires de CM, TD et TP.
 * Classe-association entre Enseignant et UE.
 */
public class ServicePrevu {
    private final Enseignant enseignant;
    private final UE ue;
    private int volumeCM;
    private int volumeTD;
    private int volumeTP;

    public ServicePrevu(Enseignant enseignant, UE ue, int volumeCM, int volumeTD, int volumeTP) {
        this.enseignant = enseignant;
        this.ue = ue;
        this.volumeCM = volumeCM;
        this.volumeTD = volumeTD;
        this.volumeTP = volumeTP;
    }

    public Enseignant getEnseignant() {
        return enseignant;
    }

    public UE getUe() {
        return ue;
    }

    public int getVolumeCM() {
        return volumeCM;
    }

    public int getVolumeTD() {
        return volumeTD;
    }

    public int getVolumeTP() {
        return volumeTP;
    }

    /**
     * Ajoute des volumes horaires à ce service prévu.
     */
    public void ajouteVolumes(int cm, int td, int tp) {
        volumeCM += cm;
        volumeTD += td;
        volumeTP += tp;
    }

    /**
     * @param type le type d'intervention
     * @return le volume prévu pour ce type d'intervention
     */
    public int getVolume(TypeIntervention type) {
        return switch (type) {
            case CM -> volumeCM;
            case TD -> volumeTD;
            case TP -> volumeTP;
        };
    }

    /**
     * @return le volume de ce service en "heures équivalent TD" (non arrondi)
     */
    public double equivalentTD() {
        return 1.5 * volumeCM + volumeTD + 0.75 * volumeTP;
    }
}
