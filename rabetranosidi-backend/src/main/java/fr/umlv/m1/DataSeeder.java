package fr.umlv.m1;


import fr.umlv.m1.model.Exercise;
import fr.umlv.m1.model.Professor;
import fr.umlv.m1.model.Student;
import fr.umlv.m1.repository.ExerciseRepository;
import fr.umlv.m1.repository.ProfessorRepository;
import fr.umlv.m1.repository.StudentRepository;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class DataSeeder {

    @Inject
    StudentRepository studentRepo;
    @Inject
    ProfessorRepository professorRepo;
    @Inject
    ExerciseRepository exerciseRepository;

    @Transactional
    void onStart(@Observes StartupEvent ev) {

        if (professorRepo.count() == 0) {
            professorRepo.persist(new Professor("Forax", "Rémi"));
            professorRepo.persist(new Professor("RABETRANO", "Mathieu"));
            professorRepo.persist(new Professor("SIDI", "Mouayad"));
        }
        if (studentRepo.count() == 0) {
            studentRepo.persist(new Student("Doe", "John"));
            studentRepo.persist(new Student("Dupont", "Alice"));
        }

        // ====== Ajout Exos Simulation ======
        var p = professorRepo.find("lastname", "Rémi").firstResult();
        if (p == null) p = professorRepo.findById(1L);

        addExo("Affichage console",
                "Affichez 'Hello world' sur la console",
                "public class Example {\n" +
                        "  public static void main(String[] args) {\n" +
                        "    // TODO afficher Hello World\n" +
                        "  }\n" +
                        "}",
                "L1",
                "public class Example {\n" +
                        "  public static void main(String[] args) {\n" +
                        "    System.out.println(\"Hello World\");\n" +
                        "  }\n" +
                        "}",
                p);

        addExo("Somme tableau",
                "Écrire une fonction qui renvoie la somme d'un tableau d'entiers.",
                "public int sum(int[] arr) {\n" +
                        "  // TODO\n" +
                        "}",
                "L2",
                "public int sum(int[] arr) {\n" +
                        "  int s = 0;\n" +
                        "  for(int v: arr) s+=v;\n" +
                        "  return s;\n" +
                        "}",
                p);

        addExo("Deuxième maximum",
                "Écrire une fonction qui renvoie le deuxième plus grand nombre d'un tableau.",
                "public int secondMax(int[] arr) {\n" +
                        "  // TODO\n" +
                        "}",
                "L3",
                "public int secondMax(int[] arr) {\n" +
                        "  int m1=Integer.MIN_VALUE, m2=Integer.MIN_VALUE;\n" +
                        "  for(int v:arr){if(v>m1){m2=m1; m1=v;} else if(v>m2 && v<m1){m2=v;}}\n" +
                        "  return m2;\n" +
                        "}",
                p);

        addExo("Threads concurrent",
                "Créer un programme utilisant deux threads qui affichent chacun 100 fois un mot différent.",
                "class Main {\n" +
                        "  public static void main(String[] args){\n" +
                        "    // TODO créer et démarrer 2 threads\n" +
                        "  }\n" +
                        "}",
                "M1",
                "class Main {\n" +
                        "  public static void main(String[] args){\n" +
                        "    Thread t1 = new Thread(() -> { for(int i=0;i<100;i++) System.out.println(\"A\");});\n" +
                        "    Thread t2 = new Thread(() -> { for(int i=0;i<100;i++) System.out.println(\"B\");});\n" +
                        "    t1.start(); t2.start();\n" +
                        "  }\n" +
                        "}",
                p);
    }

    private void addExo(String title, String statement, String skeletonCode, String difficulty, String solutionExample, Professor prof){
        var exo = new Exercise(title, statement, difficulty);
        exo.setSkeletonCode(skeletonCode);
        exo.setSolutionExample(solutionExample);
        exo.setProfessor(prof);
        exerciseRepository.persist(exo);
    }

}

