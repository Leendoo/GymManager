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