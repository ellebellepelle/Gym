-- Uppgift 1 och 2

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

-- Uppgift 3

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