package monpackage;



public class Personne {
    protected String nom;
    protected int age;

    public Personne(String nom, int age) {
        this.nom = nom;
        setAge(age);
    }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public int getAge() { return age; }

    public void setAge(int age) {
        if (age < 0 || age > 130) {
            throw new IllegalArgumentException("Age invalide (recu : " + age + "), doit etre entre 0 et 130.");
        }
        this.age = age;
    }

    public void afficher() {
        System.out.println("Nom : " + nom);
        System.out.println("Age : " + age);
    }
}