## Uppgift 1 och 2
```sql
drop database if exists gymdb;
create database gymdb;
use gymdb;

create table instructor (
id int primary key auto_increment,
name varchar(255) not null,
phone varchar(255) not null
);
show tables;

create table workout_class (
id int primary key auto_increment,
name varchar(255) not null,
weekday int not null check (weekday between 1 and 7),
start_time time not null,
max_spots int not null check (max_spots > 0),
instructor_id int not null,
foreign key (instructor_id) references instructor(id)
);
describe workout_class;

insert into instructor (name, phone)
value ('Elise Elf', '0701111111'),
('Smulan Elf', '0702222222');
select * from instructor;

insert into workout_class (name, weekday, start_time, max_spots, instructor_id)
values ('Yoga', 1, '09:00:00', 15, 1),
('Spinning', 1,'17:00:00', 20, 1),
('Kickboxning', 3, '18:00:00', 15, 1),
('Bodypump', 5, '19:00:00', 20, 1);
select * from workout_class;
```

## Uppgift 3
```sql
select *
from workout_class
where weekday = 1
order by start_time asc;

select workout_class.name, instructor.name
from workout_class
join instructor
on workout_class.instructor_id = instructor.id;

select instructor.name, count(workout_class.id)
from instructor
left join workout_class
on instructor.id = workout_class.instructor_id
group by instructor.id, instructor.name;

select instructor.name
from instructor
left join workout_class
on instructor.id = workout_class.instructor_id
where workout_class.id is null;

-- med subfråga
select instructor.name
from instructor
where id not in (
select workout_class.instructor_id
from workout_class
);
```

1,Yoga,1,09:00:00,15,1
2,Spinning,1,17:00:00,20,1


Yoga,Elise Elf
Spinning,Elise Elf
Kickboxning,Elise Elf
Bodypump,Elise Elf


Elise Elf,4
Smulan Elf,0


Smulan Elf


-- -- -- -- -- -- -- -- -- -- -- -- -- -- -- -- -- 


## Uppgift 4 – Entiteter

### Instructor.java
```java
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
```

### WorkoutClass.java
```java
package me.ellebelle;

import jakarta.persistence.*;
import java.time.LocalTime;

@Entity
@Table(name = "workout_class")
public class WorkoutClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    private int weekday;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "max_spots")
    private int maxSpots;


    @ManyToOne
    @JoinColumn(name = "instructor_id")
    private Instructor instructor;



    // getters och setters (bara get för Id för att db genererar de)


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getWeekday() {
        return weekday;
    }

    public void setWeekday(int weekday) {
        this.weekday = weekday;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public int getMaxSpots() {
        return maxSpots;
    }

    public void setMaxSpots(int maxSpots) {
        this.maxSpots = maxSpots;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }

    public Integer getId() {
        return id;
    }
}
```

## Uppgift 5 – Repository

### WorkoutClassRepository.java
```java
package me.ellebelle;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class WorkoutClassRepository {

    private final EntityManagerFactory emf;

    public WorkoutClassRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }




    public void create(WorkoutClass workoutClass) {

        try (EntityManager em = emf.createEntityManager()) {

            EntityTransaction transaction = em.getTransaction();

            try {
                transaction.begin();

                em.persist(workoutClass);

                transaction.commit();

            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }



    public WorkoutClass findById(int id) {

        try (EntityManager em = emf.createEntityManager()) {
            return em.find(WorkoutClass.class, id);
        }
    }



    public List<WorkoutClass> findAll() {

        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery("SELECT w FROM WorkoutClass w", WorkoutClass.class)
                    .getResultList();
        }
    }



    public void update(WorkoutClass workoutClass) {

        try (EntityManager em = emf.createEntityManager()) {

            EntityTransaction transaction = em.getTransaction();

            try {
                transaction.begin();

                em.merge(workoutClass);

                transaction.commit();

            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }



    public void delete(int id) {

        try (EntityManager em = emf.createEntityManager()) {

            EntityTransaction transaction = em.getTransaction();

            try {
                transaction.begin();

                WorkoutClass workoutClass = em.find(WorkoutClass.class, id);

                if (workoutClass != null) {
                    em.remove(workoutClass);
                }

                transaction.commit();

            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }



    public List<WorkoutClass> findByWeekday(int weekday) {

        try (EntityManager em = emf.createEntityManager()) {
            return em.createQuery(
                            "SELECT w FROM WorkoutClass w WHERE w.weekday = :weekday",
                            WorkoutClass.class)
                    .setParameter("weekday", weekday)
                    .getResultList();
        }
    }
}
```

## Uppgift 6 – Main

### Main.java
```java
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
```


## Konfigurationsfiler

### pom.xml
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>me.ellebelle</groupId>
    <artifactId>Gym</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.source>25</maven.compiler.source>
        <maven.compiler.target>25</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>

        <dependency>
            <groupId>org.hibernate.orm</groupId>
            <artifactId>hibernate-core</artifactId>
            <version>7.1.0.Final</version>
        </dependency>

        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <version>9.5.0</version>
        </dependency>

        <dependency>
            <groupId>org.hibernate.orm</groupId>
            <artifactId>hibernate-hikaricp</artifactId>
            <version>7.1.0.Final</version>
        </dependency>

    </dependencies>

</project>```

### persistence.xml
```xml
<?xml version="1.0" encoding="UTF-8"?>

<persistence xmlns="https://jakarta.ee/xml/ns/persistence"
             version="3.2">

    <persistence-unit name="gymdb" transaction-type="RESOURCE_LOCAL">

        <provider>org.hibernate.jpa.HibernatePersistenceProvider</provider>

        <class>me.ellebelle.Instructor</class>
        <class>me.ellebelle.WorkoutClass</class>

        <properties>
            <property name="jakarta.persistence.jdbc.driver" value="com.mysql.cj.jdbc.Driver"/>
            <property name="jakarta.persistence.jdbc.url" value="jdbc:mysql://127.0.0.1:3309/gymdb"/>
            <property name="jakarta.persistence.jdbc.user" value="root"/>

            <property name="hibernate.hbm2ddl.auto" value="validate"/>
            <property name="hibernate.show_sql" value="true"/>
            <property name="hibernate.format_sql" value="true"/>

            <property name="hibernate.hikari.maximumPoolSize" value="5"/>
        </properties>

    </persistence-unit>

</persistence>
```