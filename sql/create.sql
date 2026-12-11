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

-- task2: Insert instructor
insert into workout_class
(name, weekday, start_time, max_spots, instructor_id)
    values
        ('Boxning', 'Monday', '09:00:00', 15, 1),
        ('Spinning', 'Monday', '14:00:00', 20, 1),
        ('Yoga', 'Wednesday', '10:00:00', 25, 1),
        ('CrossFit', 'Friday', '16:00:00', 10, 1);
select * from workout_class;


select * from instructor;
INSERT INTO instructor (name, phone)
VALUES
    ('Alex Andersson', '070-111 11 11'),
    ('Emma Svensson', '070-222 22 22');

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

-- Task 3.4: Find instructors wothout workout classes
select instructor.name
from instructor
left join workout_class
on instructor.id = workout_class.instructor_id
where workout_class.id is null;