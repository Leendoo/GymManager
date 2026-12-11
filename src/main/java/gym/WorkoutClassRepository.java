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