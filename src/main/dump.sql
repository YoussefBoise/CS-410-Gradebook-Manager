-- Dumpsql
-- Sample data for gradebook
USE gradebook;

-- Class inserts
INSERT INTO classes (course_number, term, section_number, class_description) values ("CS410", "Fa26", "001", "Databases");
INSERT INTO classes (course_number, term, section_number, class_description) values ("CS334", "Fa26", "001", "Algorithms of Machine Learning");
INSERT INTO classes (course_number, term, section_number, class_description) values ("CS481", "Sp26", "002", "Senior Design Project");

-- Student inserts
INSERT INTO students (username, student_name) values ("johndoe", "John Doe");
INSERT INTO students (username, student_name) values ("johndoe2", "John Doe");
INSERT INTO students (username, student_name) values ("janedoe", "Jane Doe");
INSERT INTO students (username, student_name) values ("albert", "Al Bert");
INSERT INTO students (username, student_name) values ("doejohn", "Doe John");
INSERT INTO students (username, student_name) values ("johndoe3", "Joh Ndoe");
INSERT INTO students (username, student_name) values ("bot", "Bo T");
INSERT INTO students (username, student_name) values ("simonwalker", "Simon Walker");
INSERT INTO students (username, student_name) values ("arlowarner", "Arlo Warner");
INSERT INTO students (username, student_name) values ("zachallen", "Zach Allen");
INSERT INTO students (username, student_name) values ("zachwarner", "Zach Warner");

-- Category inserts
INSERT INTO categories (category_type, category_weight, class_id) values ("Tests", "50", 1);
INSERT INTO categories (category_type, category_weight, class_id) values ("Homework", "35", 1);
INSERT INTO categories (category_type, category_weight, class_id) values ("Final Project", "15", 1);
INSERT INTO categories (category_type, category_weight, class_id) values ("Tests", "80", 2);
INSERT INTO categories (category_type, category_weight, class_id) values ("Homework", "20", 2);
INSERT INTO categories (category_type, category_weight, class_id) values ("Extra Credit", "10", 2);
INSERT INTO categories (category_type, category_weight, class_id) values ("Assignments", "10", 3);

-- Enrollment inserts
INSERT INTO enrollment (student_id, class_id) values (1, 1);
INSERT INTO enrollment (student_id, class_id) values (1, 3);
INSERT INTO enrollment (student_id, class_id) values (2, 3);
INSERT INTO enrollment (student_id, class_id) values (3, 1);
INSERT INTO enrollment (student_id, class_id) values (3, 2);
INSERT INTO enrollment (student_id, class_id) values (4, 2);
INSERT INTO enrollment (student_id, class_id) values (4, 3);
INSERT INTO enrollment (student_id, class_id) values (5, 1);
INSERT INTO enrollment (student_id, class_id) values (6, 1);
INSERT INTO enrollment (student_id, class_id) values (6, 2);
INSERT INTO enrollment (student_id, class_id) values (6, 3);
INSERT INTO enrollment (student_id, class_id) values (8, 1);
INSERT INTO enrollment (student_id, class_id) values (8, 3);
INSERT INTO enrollment (student_id, class_id) values (9, 1);
INSERT INTO enrollment (student_id, class_id) values (9, 2);
INSERT INTO enrollment (student_id, class_id) values (10, 2);
INSERT INTO enrollment (student_id, class_id) values (10, 3);

-- Assignment inserts
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Homework 1", 20, 1, 2);
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Homework 2", 50, 1, 2);
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Homework 3", 30, 1, 2);
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Midterm", 100, 1, 1);
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Final", 150, 1, 1);
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Gradebook", 100, 1, 3);
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Homework 1", 80, 2, 2);
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Homework 2", 50, 2, 2);
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Midterm", 100, 2, 1);
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Final", 100, 2, 1);
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Homework 1", 10, 3, 1);

-- Grade inserts
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (1, 1, 100);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (1, 2, 100);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (1, 3, 100);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (1, 4, 100);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (1, 5, 100);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (1, 6, null);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (2, 11, 0);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (4, 1, 0);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (4, 2, 0);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (4, 3, 0);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (4, 4, 50);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (4, 5, null);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (6, 7, 85);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (6, 8, 91);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (8, 1, null);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (8, 2, null);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (8, 3, null);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (8, 4, null);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (8, 5, null);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (8, 6, null);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (9, 1, 88);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (9, 2, 76);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (9, 3, 81);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (9, 4, 92);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (9, 5, 87);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (9, 6, 90);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (12, 1, 88);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (12, 2, 88);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (12, 3, 88);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (12, 4, 88);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (12, 5, 88);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (12, 6, 88);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (14, 1, 21);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (14, 2, 21);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (14, 3, 22);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (14, 4, 100);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (14, 5, 100);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (14, 6, 0);