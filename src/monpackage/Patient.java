package monpackage;

public class Patient extends Personne {

    private String id;
    private String maladie;
    private String medecinId;   // id du medecin qui suit ce patient (peut etre vide)

    public Patient(String id, String nom, int age, String maladie, String medecinId) {
        super(nom, age);
        this.id = id;
        this.maladie = maladie;
        this.medecinId = medecinId;
    }

    public String getId() { return id; }
    public String getMaladie() { return maladie; }
    public void setMaladie(String maladie) { this.maladie = maladie; }
    public String getMedecinId() { return medecinId; }
    public void setMedecinId(String medecinId) { this.medecinId = medecinId; }

    @Override
    public void afficher() {
        super.afficher();
        System.out.println("Maladie : " + maladie);
        System.out.println("Medecin traitant : " + (medecinId == null || medecinId.isEmpty() ? "aucun" : medecinId));
    }
}