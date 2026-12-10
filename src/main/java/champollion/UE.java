package champollion;

/**
 * Une Unité d'Enseignement (UE), caractérisée par son intitulé et ses volumes horaires de CM, TD et TP.
 */
public class UE {
    private final String myIntitule;
    private int heuresCM;
    private int heuresTD;
    private int heuresTP;

    public UE(String intitule) {
        myIntitule = intitule;
    }

    public UE(String intitule, int heuresCM, int heuresTD, int heuresTP) {
        this(intitule);
        this.heuresCM = heuresCM;
        this.heuresTD = heuresTD;
        this.heuresTP = heuresTP;
    }

    public String getIntitule() {
        return myIntitule;
    }

    public int getHeuresCM() {
        return heuresCM;
    }

    public void setHeuresCM(int heuresCM) {
        this.heuresCM = heuresCM;
    }

    public int getHeuresTD() {
        return heuresTD;
    }

    public void setHeuresTD(int heuresTD) {
        this.heuresTD = heuresTD;
    }

    public int getHeuresTP() {
        return heuresTP;
    }

    public void setHeuresTP(int heuresTP) {
        this.heuresTP = heuresTP;
    }

    @Override
    public String toString() {
        return myIntitule;
    }
}
