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

