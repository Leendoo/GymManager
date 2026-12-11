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

    public Instructor() {
    }
    public Instructor(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public List<WorkoutClass> getWorkoutClasses() {
        return workoutClasses;
    }
}