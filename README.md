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