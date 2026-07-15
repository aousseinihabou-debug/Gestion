package monpackage;


public class Medecin extends Personne {

    private String id;
    private String specialite;

    public Medecin(String id, String nom, int age, String specialite) {
        super(nom, age);
        this.id = id;
        this.specialite = specialite;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSpecialite() { return specialite; }
    public void setSpecialite(String specialite) { this.specialite = specialite; }

    @Override
    public void afficher() {
        super.afficher();
        System.out.println("Specialite : " + specialite);
    }
    	
    }