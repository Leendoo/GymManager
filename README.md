# GymManager

## Projektbeskrivning

GymManager är ett Java-baserat system för hantering av ett gym, dess instruktörer, träningspass, medlemmar och bokningar. Projektet använder Hibernate och Jakarta Persistence för att kommunicera med en MySQL-databas.

Systemet stödjer följande funktioner:

- Skapa, läsa, uppdatera och ta bort träningspass (CRUD).
- Söka efter träningspass baserat på veckodag.
- Hantera relationer mellan instruktörer och träningspass.
- Läsa information om gymmets medlemmar.
- Boka medlemmar på träningspass.
- Visa medlemmarnas bokade träningspass.
- Förhindra dubbelbokningar vid upprepade bokningsanrop.

## Tekniker

- Java 27
- Maven
- MySQL
- Docker
- Hibernate 7
- Jakarta Persistence
- HikariCP
- Git och GitHub
- IntelliJ IDEA

## Installation och körning

1. Starta MySQL i Docker. Anslutningen använder `localhost:3306` och användaren `root`.
2. Kör hela SQL-filen `sql/create.sql`.
3. Ladda Maven-projektets dependencies i IntelliJ.
4. Konfigurera environment variable `MYSQL_PASSWORD` i Run → Edit Configurations för `gym.Main`. Låt Store as project file vara avmarkerad.
5. Kör `Main.java`.

Databasens lösenord är inte hårdkodat utan hämtas genom en environment variable.

**Observera:** `create.sql` raderar och återskapar databasen `gymdb` och all dess data. Kör filen för att återställa projektets ursprungliga testdata inför en ny demonstration. Vid upprepad körning av Main finns Eriks Yoga-bokning redan kvar, vilket gör att en ny likadan bokning nekas.

## Databas – create.sql

SQL-filen skapar databasen gymdb, dess tabeller, relationer och testdata för både G- och VG-nivå.

- `instructor` – gymmets instruktörer.
- `workout_class` – gymmets träningspass.
- `member` – gymmets medlemmar.
- `booking` – kopplingstabell mellan medlemmar och träningspass.

```sql
-- Task 1: Create database
drop database if exists gymdb;

create database gymdb;

use gymdb;

show databases;

-- Create instructor table
create table instructor (
    id int primary key auto_increment,
    name varchar(255) not null,
    phone varchar(20) not null
);
describe instructor;

-- create workout_class table
create table workout_class(
    id int primary key auto_increment,
    name varchar(255) not null,
    weekday varchar(20) not null,
    start_time time not null,
    max_spots int not null check (max_spots > 0),
    instructor_id int not null,
    foreign key (instructor_id) references instructor(id)
);

describe workout_class;
show tables;

-- Task 2: Insert instructors
Insert into instructor (name, phone)
values
    ('Alex Andersson', '070-111 11 11'),
    ('Emma Svensson', '070-222 22 22');

select * from instructor;

-- Insert workout classes
Insert into workout_class
(name, weekday, start_time, max_spots, instructor_id)
values
    ('Boxning', 'Monday', '09:00:00', 15, 1),
    ('Spinning', 'Monday', '14:00:00', 20, 1),
    ('Yoga', 'Wednesday', '10:00:00', 25, 1),
    ('CrossFit', 'Friday', '16:00:00', 10, 1);

select * from workout_class;

-- Task 3.1: Find workout classes on Monday
select *
from workout_class
where weekday = 'Monday'
order by start_time asc;

-- Task 3.2: Workout classes with instructor names
select workout_class.name, instructor.name
from workout_class
join instructor
on workout_class.instructor_id = instructor.id;

-- Task 3.3: Count workout classes per instructor
select instructor.name, COUNT(workout_class.id) AS total_classes
from instructor
        LEFT JOIN workout_class
                  ON instructor.id = workout_class.instructor_id
group by instructor.id, instructor.name;

-- Task 3.4: Find instructors without workout classes
select instructor.name
from instructor
left join workout_class
on instructor.id = workout_class.instructor_id
where workout_class.id is null;

-- Task 8: create member table
create table member (
    id int primary key auto_increment,
    name varchar(255) not null,
    email varchar(255) not null unique
);

-- create table booking
create table booking(
    member_id int not null,
    workout_class_id int not null,
    primary key (member_id, workout_class_id),
    foreign key (member_id) references member(id),
    foreign key (workout_class_id) references workout_class(id)
);
-- Insert members
Insert into member (name,email)
values
    ('Erik Johansson', 'erik@example.com'),
    ('Sara Lindberg','sara@example.com'),
    ('Julia Karlsson', 'julia@example.com');

-- Insert bookings
Insert into booking (member_id, workout_class_id)
values
    (1,1),
    (1,2),
    (2,1),
    (2,3),
    (3,2),
    (3,4);

select * from booking;

-- Task 8: Count bookings per workout class
select workout_class.name,
       count(booking.member_id) as total_bookings
from workout_class
left join booking
on workout_class.id = booking.workout_class_id
group by workout_class.id, workout_class.name;
```

## SQL-frågor och resultat (G)

Resultaten nedan utgår från den ursprungliga testdatan direkt efter körning av `create.sql`, innan Java-programmet ändrar databasen. Resultat utan `ORDER BY` kan visas i annan ordning.

### Task 3.1 – Träningspass på måndagar

Hämtar alla träningspass på måndagar, sorterade efter starttid.

| ID | Name | Weekday | Start time | Max spots | Instructor ID |
|---|---|---|---|---|---|
| 1 | Boxning | Monday | 09:00 | 15 | 1 |
| 2 | Spinning | Monday | 14:00 | 20 | 1 |

### Task 3.2 – Träningspass med instruktörens namn

Använder JOIN för att koppla träningspass till instruktörer.

| Träningspass | Instruktör |
|---|---|
| Boxning | Alex Andersson |
| Spinning | Alex Andersson |
| Yoga | Alex Andersson |
| CrossFit | Alex Andersson |

### Task 3.3 – Antal träningspass per instruktör

Använder COUNT, LEFT JOIN och GROUP BY för att räkna antalet träningspass per instruktör, inklusive instruktörer utan pass.

| Instruktör | Antal träningspass |
|---|---|
| Alex Andersson | 4 |
| Emma Svensson | 0 |

### Task 3.4 – Instruktörer utan träningspass

Använder LEFT JOIN och IS NULL för att hitta instruktörer som inte leder något träningspass.

| Instruktör |
|---|
| Emma Svensson |

## SQL-frågor och resultat (VG)

### Task 8 – Antal bokningar per träningspass

Använder COUNT, LEFT JOIN och GROUP BY för att räkna antalet bokningar per träningspass, även om ett pass saknar bokningar.

| Träningspass | Antal bokningar |
|---|---|
| Boxning | 2 |
| Spinning | 2 |
| Yoga | 1 |
| CrossFit | 1 |

## Java-kod (G och VG)

Java-klasserna ligger i `src/main/java/gym/`.

### Instructor.java

Representerar en instruktör. `@OneToMany` beskriver relationen till instruktörens träningspass.

```java
package gym;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "instructor")
public class Instructor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 20)
    private String phone;

    @OneToMany(mappedBy = "instructor")
    private List<WorkoutClass> workoutClasses = new ArrayList<>();

    public Instructor() {}

    public Instructor(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public List<WorkoutClass> getWorkoutClasses() { return workoutClasses; }
}
```

### WorkoutClass.java

Representerar ett träningspass. `@ManyToOne` kopplar passet till en instruktör och `@ManyToMany(mappedBy = "workoutClasses")` beskriver relationen till medlemmarna.

```java
package gym;

import jakarta.persistence.*;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "workout_class")
public class WorkoutClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 20)
    private String weekday;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "max_spots", nullable = false)
    private int maxSpots;

    @ManyToOne(optional = false)
    @JoinColumn(name = "instructor_id", nullable = false)
    private Instructor instructor;
    @ManyToMany(mappedBy = "workoutClasses")
    private Set<Member> members = new HashSet<>();

    public WorkoutClass() {
    }
    public WorkoutClass(String name, String weekday, LocalTime startTime,
                        int maxSpots, Instructor instructor) {
        this.name = name;
        this.weekday = weekday;
        this.startTime = startTime;
        this.maxSpots = maxSpots;
        this.instructor = instructor;
    }
    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getWeekday() {
        return weekday;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public int getMaxSpots() {
        return maxSpots;
    }

    public Instructor getInstructor() {
        return instructor;
    }
    public void setName(String name) {
        this.name = name;
    }

    public void setWeekday(String weekday) {
        this.weekday = weekday;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public void setMaxSpots(int maxSpots) {
        this.maxSpots = maxSpots;
    }

    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }
    public Set<Member> getMembers() {
        return members;
    }
}
```

### Member.java (VG)

Representerar en medlem och äger relationen till träningspassen genom `@ManyToMany` och `@JoinTable`. Kopplingstabellen `booking` hanteras av Hibernate.

```java
package gym;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "member")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @ManyToMany
    @JoinTable(
            name = "booking",
            joinColumns = @JoinColumn(name = "member_id"),
            inverseJoinColumns = @JoinColumn(name = "workout_class_id")
    )
    private Set<WorkoutClass> workoutClasses = new HashSet<>();

    public Member() {
    }

    public Member(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Set<WorkoutClass> getWorkoutClasses() {
        return workoutClasses;
    }
}
```

### JpaUtil.java

Konfigurerar Hibernate och HikariCP, registrerar projektets Entities och stänger EntityManagerFactory samt Connection Pool när programmet avslutas. Hibernate använder `validate` för att kontrollera databasschemat utan att ändra det.

```java
package gym;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.cfg.Configuration;

public class JpaUtil {

    private static HikariDataSource dataSource;
    private static EntityManagerFactory factory;

    public static EntityManagerFactory getFactory() {

        if (factory == null) {

            HikariConfig hikariConfig = new HikariConfig();

            hikariConfig.setJdbcUrl("jdbc:mysql://localhost:3306/gymdb");
            hikariConfig.setUsername("root");
            hikariConfig.setPassword(System.getenv("MYSQL_PASSWORD"));
            hikariConfig.setMaximumPoolSize(5);

            dataSource = new HikariDataSource(hikariConfig);

            Configuration config = new Configuration();

            config.addAnnotatedClass(Instructor.class);
            config.addAnnotatedClass(WorkoutClass.class);
            config.addAnnotatedClass(Member.class);

            config.getProperties().put(
                    "hibernate.connection.datasource", dataSource
            );

            config.setProperty("hibernate.show_sql", "true");
            config.setProperty("hibernate.hbm2ddl.auto", "validate");

            factory = config.buildSessionFactory();
        }

        return factory;
    }

    public static void close() {

        try {
            if (factory != null) {
                factory.close();
            }
        } finally {
            if (dataSource != null) {
                dataSource.close();
            }
        }
    }
}
```

### WorkoutClassRepository.java

Hanterar CRUD-operationer och sökning efter veckodag. Skrivande operationer använder Transactions med Commit och Rollback vid fel. Try-with-resources stänger EntityManager automatiskt. Sökningen efter veckodag använder en Named Parameter i JPQL.

```java
package gym;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class WorkoutClassRepository {

    // Create a new workout class
    public void create(WorkoutClass workoutClass) {

        try (EntityManager em = JpaUtil.getFactory().createEntityManager()) {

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
    // Find a workout class by ID
    public WorkoutClass findById(Integer id) {

        try (EntityManager em = JpaUtil.getFactory().createEntityManager()) {
            return em.find(WorkoutClass.class, id);
        }
    }
    // Find all workout classes
    public List<WorkoutClass> findAll() {

        try (EntityManager em = JpaUtil.getFactory().createEntityManager()) {
            return em.createQuery("SELECT w FROM WorkoutClass w",
                    WorkoutClass.class).getResultList();
        }
    }
    // Update a workout class
    public void update(WorkoutClass workoutClass) {

        try (EntityManager em = JpaUtil.getFactory().createEntityManager()) {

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
    // Delete a workout class by ID
    public void delete(Integer id) {

        try (EntityManager em = JpaUtil.getFactory().createEntityManager()) {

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
    // Find workout classes by weekday
    public List<WorkoutClass> findByWeekday(String weekday) {

        try (EntityManager em = JpaUtil.getFactory().createEntityManager()) {

            return em.createQuery(
                    "SELECT w FROM WorkoutClass w WHERE w.weekday = :weekday",
                    WorkoutClass.class)
                    .setParameter("weekday", weekday)
                    .getResultList();
        }
    }
}
```

### MemberRepository.java (VG)

Hämtar medlemmar, skapar bokningar och hämtar en medlems bokade träningspass. Bokningsmetoden uppdaterar båda sidorna av relationen inom en Transaction. Kopplingstabellens Composite Primary Key förhindrar dubbla rader för samma medlem och träningspass.

```java
package gym;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class MemberRepository {

    // Find all members
    public List<Member> findAll() {

        try (EntityManager em = JpaUtil.getFactory().createEntityManager()) {

            return em.createQuery("SELECT m FROM Member m",
                    Member.class).getResultList();
        }
    }
    // Book a member on a workout class
    public boolean bookWorkout(Integer memberId, Integer workoutClassId) {

        try (EntityManager em = JpaUtil.getFactory().createEntityManager()) {

            EntityTransaction transaction = em.getTransaction();

            try {
                transaction.begin();

                Member member = em.find(Member.class, memberId);
                WorkoutClass workoutClass = em.find(
                        WorkoutClass.class, workoutClassId);

                if (member == null || workoutClass == null) {
                    transaction.rollback();
                    return false;
                }

                boolean booked = member.getWorkoutClasses().add(workoutClass);

                if (booked) {
                    workoutClass.getMembers().add(member);
                }

                transaction.commit();

                return booked;

            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }
    // Find all booked workout classes for a member
    public List<WorkoutClass> findBookedWorkouts(Integer memberId) {

        try (EntityManager em = JpaUtil.getFactory().createEntityManager()) {

            return em.createQuery(
                            "SELECT w FROM Member m JOIN m.workoutClasses w WHERE m.id = :memberId",
                            WorkoutClass.class)
                    .setParameter("memberId", memberId)
                    .getResultList();
        }
    }
}
```

### Main.java

Demonstrerar samtliga CRUD-operationer, sökning efter veckodag, läsning av medlemmar och bokningar samt skapande av en ny bokning. Det tillfälliga träningspasset Pilates skapas, uppdateras och tas bort. Ett andra bokningsanrop kontrollerar att en dubbelbokning inte läggs till.

```java
package gym;

import java.time.LocalTime;

public class Main {

    public static void main(String[] args) {

        try {
            WorkoutClassRepository repository =
                    new WorkoutClassRepository();

            // Read all workout classes
            System.out.println("All workout classes:");

            for (WorkoutClass workout : repository.findAll()) {
                System.out.println(
                        workout.getId() + " | " +
                                workout.getName() + " | " +
                                workout.getWeekday() + " | " +
                                workout.getStartTime()
                );
            }
            // Find a workout class by ID
            System.out.println("\nFind workout class by ID:");

            WorkoutClass foundWorkout = repository.findById(1);

            if (foundWorkout != null) {
                System.out.println(foundWorkout.getName());
            }
            // Find workout classes by weekday
            System.out.println("\nWorkout classes on Monday:");

            for (WorkoutClass workout : repository.findByWeekday("Monday")) {
                System.out.println(
                        workout.getName() + " | " +
                                workout.getStartTime()
                );
            }

            // Create a new workout class
            System.out.println("\nCreate workout class:");

            Instructor instructor = foundWorkout.getInstructor();

            WorkoutClass newWorkout = new WorkoutClass(
                    "Pilates",
                    "Tuesday",
                    LocalTime.of(12, 0),
                    15,
                    instructor
            );

            repository.create(newWorkout);

            System.out.println("Created: " + newWorkout.getName());
            System.out.println("ID: " + newWorkout.getId());

            // Update the workout class
            System.out.println("\nUpdate workout class:");

            newWorkout.setName("Advanced Pilates");
            newWorkout.setMaxSpots(20);

            repository.update(newWorkout);

            WorkoutClass updatedWorkout =
                    repository.findById(newWorkout.getId());

            System.out.println("Updated: " + updatedWorkout.getName());
            System.out.println("Max spots: " + updatedWorkout.getMaxSpots());

            // Delete the workout class
            System.out.println("\nDelete workout class:");

            repository.delete(newWorkout.getId());

            WorkoutClass deletedWorkout = repository.findById(newWorkout.getId());

            if (deletedWorkout == null) {
                System.out.println("Workout class successfully deleted.");
            }

            // VG: Read all members
            MemberRepository memberRepository = new MemberRepository();

            System.out.println("\nAll gym members:");

            for (Member member : memberRepository.findAll()) {
                System.out.println(
                        member.getId() + " | " +
                                member.getName() + " | " +
                                member.getEmail()
                );
            }

            // VG: Show booked workout classes for a member
            System.out.println("\nErik Johansson's booked workout classes:");

            for (WorkoutClass workout : memberRepository.findBookedWorkouts(1)) {
                System.out.println(
                        workout.getName() + " | " +
                                workout.getWeekday() + " | " +
                                workout.getStartTime()
                );
            }

            // VG: Book a workout class
            System.out.println("\nBook a workout class:");

            boolean booked = memberRepository.bookWorkout(1, 3);

            if (booked) {
                System.out.println("Workout successfully booked.");
            } else {
                System.out.println("Booking could not be completed.");
            }

            // VG: Show updated bookings
            System.out.println("\nErik Johansson's updated bookings:");

            for (WorkoutClass workout : memberRepository.findBookedWorkouts(1)) {
                System.out.println(workout.getName());
            }

            // Check duplicate booking
            System.out.println("\nTest duplicate booking:");

            boolean duplicateBooking = memberRepository.bookWorkout(1, 3);

            if (!duplicateBooking) {
                System.out.println("Duplicate booking prevented.");
            }

        } finally {
            JpaUtil.close();
        }
    }
}
```
