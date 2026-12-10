package me.ellebelle;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "instructor")
public class Instructor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    private String phone;


    @OneToMany(mappedBy = "instructor")
    private List<WorkoutClass> workoutClasses = new ArrayList<>();



    // Getters o Setters (bara getters för Id och WorkoutClasses)

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Integer getId() {
        return id;
    }

    public List<WorkoutClass> getWorkoutClasses() {
        return workoutClasses;
    }



    // Hjälpmetod för att koppla ett nytt träningspass till en instruktör
    public void addWorkoutClass(WorkoutClass workoutClass) {
        this.workoutClasses.add(workoutClass);
        workoutClass.setInstructor(this);
    }
}
