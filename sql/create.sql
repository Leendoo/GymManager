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

-- Task 3.4: Find instructors wothout workout classes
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