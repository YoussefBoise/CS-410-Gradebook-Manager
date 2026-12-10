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
INSERT INTO categories (category_type, category_weight, class_id) values ("Tests", "50", 101);
INSERT INTO categories (category_type, category_weight, class_id) values ("Homework", "35", 101);
INSERT INTO categories (category_type, category_weight, class_id) values ("Final Project", "15", 101);
INSERT INTO categories (category_type, category_weight, class_id) values ("Tests", "80", 102);
INSERT INTO categories (category_type, category_weight, class_id) values ("Homework", "20", 102);
INSERT INTO categories (category_type, category_weight, class_id) values ("Extra Credit", "10", 102);
INSERT INTO categories (category_type, category_weight, class_id) values ("Assignments", "10", 103);

-- Enrollment inserts
INSERT INTO enrollment (student_id, class_id) values (601, 101);
INSERT INTO enrollment (student_id, class_id) values (601, 103);
INSERT INTO enrollment (student_id, class_id) values (602, 103);
INSERT INTO enrollment (student_id, class_id) values (603, 101);
INSERT INTO enrollment (student_id, class_id) values (603, 102);
INSERT INTO enrollment (student_id, class_id) values (604, 102);
INSERT INTO enrollment (student_id, class_id) values (604, 103);
INSERT INTO enrollment (student_id, class_id) values (605, 101);
INSERT INTO enrollment (student_id, class_id) values (606, 101);
INSERT INTO enrollment (student_id, class_id) values (606, 102);
INSERT INTO enrollment (student_id, class_id) values (606, 103);
INSERT INTO enrollment (student_id, class_id) values (608, 101);
INSERT INTO enrollment (student_id, class_id) values (608, 103);
INSERT INTO enrollment (student_id, class_id) values (609, 101);
INSERT INTO enrollment (student_id, class_id) values (609, 102);
INSERT INTO enrollment (student_id, class_id) values (610, 102);
INSERT INTO enrollment (student_id, class_id) values (610, 103);

-- Assignment inserts
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Homework 1", 20, 101, 202);
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Homework 2", 50, 101, 202);
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Homework 3", 30, 101, 202);
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Midterm", 100, 101, 201);
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Final", 150, 101, 201);
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Gradebook", 100, 101, 203);
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Homework 1", 80, 102, 202);
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Homework 2", 50, 102, 202);
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Midterm", 100, 102, 201);
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Final", 100, 102, 201);
INSERT INTO assignments (assignment_name, points, class_id, category_id) values ("Homework 1", 10, 103, 201);

-- Grade inserts
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (401, 301, 100);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (401, 302, 100);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (401, 303, 100);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (401, 304, 100);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (401, 305, 100);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (401, 306, null);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (402, 311, 0);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (404, 301, 0);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (404, 302, 0);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (404, 303, 0);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (404, 304, 0);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (404, 305, null);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (406, 307, 85);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (406, 308, 91);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (408, 301, null);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (408, 302, null);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (408, 303, null);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (408, 304, null);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (408, 305, null);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (408, 306, null);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (409, 301, 88);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (409, 302, 76);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (409, 303, 81);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (409, 304, 92);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (409, 305, 87);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (409, 306, 90);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (412, 301, 88);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (412, 302, 88);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (412, 303, 88);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (412, 304, 88);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (412, 305, 88);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (412, 306, 88);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (414, 301, 21);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (414, 302, 21);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (414, 303, 22);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (414, 304, 100);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (414, 305, 100);
INSERT INTO grades (enrollment_id, assignment_id, assignment_grade) values (414, 306, 0);