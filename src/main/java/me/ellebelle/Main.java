package me.ellebelle;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.Map;
import java.time.LocalTime;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        try (EntityManagerFactory emf =
                     Persistence.createEntityManagerFactory("gymdb",
                             Map.of("jakarta.persistence.jdbc.password",
                                     System.getenv("MYSQL_PASS")))) {

            WorkoutClassRepository repository =
                    new WorkoutClassRepository(emf);

            Instructor instructor;

            try (EntityManager em = emf.createEntityManager()) {
                instructor = em.find(Instructor.class, 1);
            }




            WorkoutClass workoutClass = new WorkoutClass();

            workoutClass.setName("Pilates");
            workoutClass.setWeekday(2);
            workoutClass.setStartTime(LocalTime.of(10, 30));
            workoutClass.setMaxSpots(15);
            workoutClass.setInstructor(instructor);

            repository.create(workoutClass);

            System.out.println("Skapat träningspass: " + workoutClass.getName());
            System.out.println("ID: " + workoutClass.getId());





            WorkoutClass foundWorkoutClass = repository.findById(workoutClass.getId());

            System.out.println("Hämtat träningspass: " + foundWorkoutClass.getName());





            List<WorkoutClass> workoutClasses = repository.findAll();

            System.out.println("Alla träningspass:");

            for (WorkoutClass wc : workoutClasses) {
                System.out.println(wc.getId() + " - " + wc.getName());
            }




            foundWorkoutClass.setName("Pilates Advanced");

            repository.update(foundWorkoutClass);

            WorkoutClass updatedWorkoutClass =
                    repository.findById(foundWorkoutClass.getId());

            System.out.println("Uppdaterat träningspass: " + updatedWorkoutClass.getName());





            List<WorkoutClass> weekdayClasses = repository.findByWeekday(2);

            System.out.println("Träningspass på tisdagar:");

            for (WorkoutClass wc : weekdayClasses) {
                System.out.println(wc.getId() + " - " + wc.getName());
            }





            repository.delete(workoutClass.getId());

            WorkoutClass deletedWorkoutClass =
                    repository.findById(workoutClass.getId());

            if (deletedWorkoutClass == null) {
                System.out.println("Träningspasset har tagits bort.");
            } else {
                System.out.println("Träningspasset finns fortfarande kvar.");
            }
        }
    }
}