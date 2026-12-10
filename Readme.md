# CS 410 — Gradebook Manager

## Team Members
Youssef Ebed  
Braedon Kennedy

## Project Overview
Java command-line gradebook application using MySQL and JDBC.

## Contributions
### Braedon Kennedy
- Initial Schema
- Initial Implementation of 9 of the sql commands
- Creating sql for the 2 reporting sql commands
- Created dump.sql
- README.md rough draft prior to final submission

### Youssef Ebed
- MySQL database connection
- Interactive command-line interface
- Command parser
- Implementation of 3 of the sql commands
- Implementation of the java for the 2 reporting sql commands
- Debugging/Updating non-reporting sql commands
- ...

### For more specific information you can check the GitHub

## Check before turning in
TODO:
### Current Blockers
- D7 trigger errors (should be fixed)

## Setup Instructions
TODO: (To be completed)

## Reporting Queries
### student-grades <username>
#### Statement 1: every assignment, grouped by category, showing the grade or a clear ungraded marker
```mysql
SELECT S.student_name, A.assignment_name, C.category_type, G.assignment_grade
    FROM students S
        JOIN enrollment E ON S.student_id = E.student_id
        JOIN grades G ON E.enrollment_id = G.enrollment_id
        JOIN assignments A ON G.assignment_id = A.assignment_id
        JOIN categories C ON A.category_id = C.category_id
WHERE E.class_id = ?
    AND S.username = ?
ORDER BY C.category_type;
```
This first statement will print every assignment, along with its category and grade, a student with 
the specified username in the active class has. An ungraded assignment leaves its grade as null, it 
is meant for the application to convert it to ungraded.
#### Statement 2: a subtotal per category with its weight
```mysql
SELECT S.student_name, C.category_type, C.category_weight, SUM(G.assignment_grade * A.points) / SUM(A.points) AS category_total
    FROM students S
        JOIN enrollment E ON S.student_id = E.student_id
        JOIN grades G ON E.enrollment_id = G.enrollment_id
        JOIN assignments A ON G.assignment_id = A.assignment_id
        JOIN categories C ON A.category_id = C.category_id
WHERE E.class_id = ?
    AND S.username = ?
    AND G.assignment_grade IS NOT NULL
GROUP BY C.category_type, C.category_weight;
```
After the first table with all the assignments the program prints another table for each category, 
its weight, and its current subtotal.
#### Statement 3: the total and attempted grades
```mysql
SELECT
    S.student_name,
    SUM(G.assignment_grade * A.points) / SUM(CASE WHEN G.assignment_grade IS NOT NULL THEN A.points ELSE 0 END) AS attempted_grade,
    SUM(G.assignment_grade * A.points) / SUM(A.points) AS total_grade
    FROM students S
        JOIN enrollment E ON S.student_id = E.student_id
        JOIN grades G ON E.enrollment_id = G.enrollment_id
        JOIN assignments A ON G.assignment_id = A.assignment_id
        JOIN categories C ON A.category_id = C.category_id
WHERE E.class_id = ?
    AND S.username = ?;
```
Lastly the command will print the last table will the total and attempted grades the student. 
If an assignment is ungraded it will be null; so it won't contribute to the denominator in 
attempted_grade but will still apply to total_grade. If nothing is attempted then total_grade 
and attempt_grade are still accurate. The only issue arises when all assignments are ungraded.
### gradebook
Every student in the active class — username, student ID, name — 
with their total and attempted grades. Order by last name.
```mysql
SELECT
    S.student_id,
    S.username,
    S.student_name,
    SUM(G.assignment_grade * A.points) / SUM(CASE WHEN G.assignment_grade IS NOT NULL THEN A.points ELSE 0 END) AS attempted_grade,
    SUM(G.assignment_grade * A.points) / SUM(A.points) AS total_grade
    FROM students S
            JOIN enrollment E ON S.student_id = E.student_id
            JOIN grades G ON E.enrollment_id = G.enrollment_id
            JOIN assignments A ON G.assignment_id = A.assignment_id
            JOIN categories C ON A.category_id = C.category_id
WHERE E.class_id = ?
GROUP BY S.student_id, S.username, S.student_name
ORDER BY SUBSTRING_INDEX(TRIM(S.student_name), ' ', -1);
```
This query works the same way as the last one in student-grades but with multiple students. 
It removes the condition where the student matches the username and instead uses GROUP BY.
It then orders the output according to the last name present in the student_name.

## Indices
### grades(assignment_grade)
Allows queries for grades to be faster. Useful for grade analysis.
assignment_grade is used in some of the commands.
### classes(course_number)
Allows queries to use course numbers instead of ids without slowing significantly.
Can search class by course_number in application.
### students(username)
Allows queries based on usernames to be faster. Useful if student id is lost.
Many commands use username as a search parameter.
### categories(category_type)
Allows queries based on category types to be faster. Useful if classes want to compare category weights.
Can search by category_type in application.

## Enforcement of D7
We used a Trigger before inserts on grades that checks if the 
assignment matches a class_id in the enrollment table.

## Known Limitations or Not Implemented
- student-grades <username> is not currently 1 sql query but instead 3

## AI Use
### Braedon Kennedy
I used Gemini for some debugging for the sql grade reports. 
I lack the original prompt. The prompt is an estimate.
"Why is this not filtering properly?"
```mysql
SELECT
    S.student_name,
    SUM(A.assignment_grade * A.points) / SUM(A.assignment_grade) AS attempted_grade
    FROM students S
        JOIN enrollment E ON S.student_id = E.student_id
        JOIN grades G ON E.enrollment_id = G.enrollment_id
        JOIN assignments A ON G.assignment_id = A.assignment_id
        JOIN categories C ON A.category_id = C.category_id
WHERE E.class_id = ?
    AND S.username = ?;
    AND G.assignment_grade <> null
```
prompt. Gemini, 4 Hydrogen. 8 Dec. 2026.

With it, I changed the following errors in the statements:
- 'A.assignment_grade' -> 'G.assignment_grade'
- '<> null' -> 'IS NOT NULL'

