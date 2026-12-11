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