package main.java;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.text.DecimalFormat;
import java.util.List;

public class GradebookCommands {

    private final Connection connection;
    private Integer activeClassId;

    // Keeps the database connection for all gradebook commands.
    public GradebookCommands(Connection connection) {
        this.connection = connection;
    }

    // Creates a new class in the database.
    public void newClass(List<String> args) throws SQLException {
        String courseName = args.get(0);
        String term = args.get(1);
        int section = Integer.parseInt(args.get(2));
        String description = args.get(3);

        if (section <= 0) {
            throw new IllegalArgumentException("Section must be greater than zero.");
        }

        // MySQL generates class_id automatically.
        try (PreparedStatement statement = connection.prepareStatement(
                """
                INSERT INTO classes (course_number, term, section_number, class_description)
                VALUES (?, ?, ?, ?);
                """
        )) {
            statement.setString(1, courseName);
            statement.setString(2, term);
            statement.setInt(3, section);
            statement.setString(4, description);
            statement.executeUpdate();
        }

        System.out.println("Class created successfully.");
    }

    // Lists classes with the number of students in each one.
    public void listClasses() throws SQLException {
        // Group the students by class, then sort the results.
        String sql = """
                SELECT C.course_number, C.term, C.section_number,
                C.class_description, COUNT(E.enrollment_id) AS num_students
                FROM classes C
                LEFT JOIN enrollment E ON C.class_id = E.class_id
                GROUP BY C.class_id
                ORDER BY C.term ASC, C.course_number ASC, C.section_number ASC;
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet output = statement.executeQuery()) {
            java.sql.ResultSetMetaData columns = output.getMetaData();
            int count = columns.getColumnCount();

            for (int i = 1; i <= count; i++) {
                System.out.printf("%-20s", columns.getColumnLabel(i));
            }
            System.out.println();
            while (output.next()) {
                printRow(new String[]{
                        output.getString("course_number"),
                        output.getString("term"),
                        output.getString("section_number"),
                        output.getString("class_description"),
                        String.valueOf(output.getInt("num_students"))
                });
            }
        }
    }

    // Finds a class by course number, with optional term and section.
    public void selectClass(List<String> args) throws SQLException {
        String courseName = args.get(0);
        String term = args.size() >= 2 ? args.get(1) : null;
        String section = args.size() >= 3 ? args.get(2) : null;

        // Optional filters are ignored if no value is supplied.
        String sql = """
                SELECT class_id, course_number, term, section_number
                FROM classes WHERE course_number = ?
                AND term = COALESCE(?, term)
                AND section_number = COALESCE(?, section_number);
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, courseName);
            statement.setString(2, term);

            if (section != null) {
                statement.setInt(3, Integer.parseInt(section));
            } else {
                statement.setNull(3, Types.INTEGER);
            }

            try (ResultSet output = statement.executeQuery()) {
                if (!output.next()) {
                    throw new IllegalArgumentException("Class not found.");
                }

                int selectedId = output.getInt("class_id");
                if (output.next()) {
                    throw new IllegalArgumentException(
                            "Multiple classes found. Specify term and section.");
                }

                activeClassId = selectedId;
            }
        }

        System.out.println("Class selected successfully.");
    }

    // Shows the selected class and its enrollment count.
    public void showClass() throws SQLException {
        int selectedClass = requireActiveClass();

        // The question mark is filled with the selected class ID.
        String sql = """
                SELECT C.course_number, C.term, C.section_number,
                COUNT(E.enrollment_id) AS num_students
                FROM classes C
                LEFT JOIN enrollment E ON C.class_id = E.class_id
                WHERE C.class_id = ? GROUP BY C.class_id;
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, selectedClass);
            try (ResultSet output = statement.executeQuery()) {
                // Move to the first row before reading the result.
                if (!output.next()) {
                    throw new SQLException("Selected class not found.");
                }
                java.sql.ResultSetMetaData columns = output.getMetaData();
                int count = columns.getColumnCount();

                for (int i = 1; i <= count; i++) {
                    System.out.printf("%-20s", columns.getColumnLabel(i));
                }
                System.out.println();
                printRow(new String[]{
                        output.getString("course_number"),
                        output.getString("term"),
                        output.getString("section_number"),
                        String.valueOf(output.getInt("num_students"))
                });
            }
        }
    }

    // Adds a category to the selected class.
    public void addCategory(List<String> args) throws SQLException {
        int selectedClass = requireActiveClass();
        String type = args.get(0);
        int weight = Integer.parseInt(args.get(1));

        if (weight <= 0) {
            throw new IllegalArgumentException(
                    "Category weight must be greater than zero.");
        }

        try (PreparedStatement statement = connection.prepareStatement(
                """
                    INSERT INTO categories (category_type, category_weight, class_id)
                    VALUES (?, ?, ?);
                    """
        )) {
            statement.setString(1, type);
            statement.setInt(2, weight);
            statement.setInt(3, selectedClass);
            statement.executeUpdate();
        }

        System.out.println("Category added successfully.");
    }

    // Shows each category's weight and percentage of the total.
    public void showCategories() throws SQLException {
        int selectedClass = requireActiveClass();

        // The window sum keeps each category on its own row.
        String sql = """
                SELECT category_type, category_weight,
                SUM(category_weight) OVER () AS summed_weight
                FROM categories WHERE class_id = ?
                ORDER BY category_type;
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, selectedClass);
            try (ResultSet output = statement.executeQuery()) {
                java.sql.ResultSetMetaData columns = output.getMetaData();
                int count = columns.getColumnCount();

                for (int i = 1; i <= count; i++) {
                    System.out.printf("%-20s", columns.getColumnLabel(i));
                }
                System.out.println();
                DecimalFormat df = new DecimalFormat("0.##");
                while (output.next()) {
                    int weight = output.getInt("category_weight");
                    int summedWeight = output.getInt("summed_weight");

                    // Use decimal division so the percentage is accurate.
                    double percentage = summedWeight == 0
                            ? 0 : (double) weight / summedWeight * 100;

                    printRow(new String[]{
                            output.getString("category_type"),
                            String.valueOf(weight),
                            df.format(percentage) + "%"
                    });
                }
            }
        }
    }

    // Adds an assignment under a named category in the selected class.
    public void addAssignment(List<String> args) throws SQLException {
        int selectedClass = requireActiveClass();
        String name = args.get(0);
        String categoryName = args.get(1);
        int points = Integer.parseInt(args.get(2));
        String description = args.get(3);

        if (points <= 0) {
            throw new IllegalArgumentException(
                    "Assignment points must be greater than zero.");
        }

        // Convert the category name to the ID stored in the database.
        int categoryId;
        try (PreparedStatement statement = connection.prepareStatement(
                """
                    SELECT category_id FROM categories
                    WHERE category_type = ? AND class_id = ?;
                    """
        )) {
            statement.setString(1, categoryName);
            statement.setInt(2, selectedClass);
            try (ResultSet output = statement.executeQuery()) {
                if (!output.next()) {
                    throw new IllegalArgumentException("Category not found.");
                }
                categoryId = output.getInt("category_id");
            }
        }

        try (PreparedStatement statement = connection.prepareStatement(
                """
                    INSERT INTO assignments
                    (assignment_name, assignment_description, points, class_id, category_id)
                    VALUES (?, ?, ?, ?, ?)
                    """
        )) {
            statement.setString(1, name);
            statement.setString(2, description);
            statement.setInt(3, points);
            statement.setInt(4, selectedClass);
            statement.setInt(5, categoryId);
            statement.executeUpdate();
        }

        System.out.println("Assignment added successfully.");
    }

    // Lists every assignment and the total points in its category.
    public void showAssignments() throws SQLException {
        int selectedClass = requireActiveClass();

        // The window sum calculates category totals without hiding assignments.
        String sql = """
                SELECT A.assignment_name, A.assignment_description,
                A.points, C.category_type,
                SUM(A.points) OVER (PARTITION BY A.category_id) AS summed_points
                FROM assignments A
                JOIN categories C ON A.category_id = C.category_id
                WHERE A.class_id = ?
                ORDER BY C.category_type, A.assignment_name;
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, selectedClass);
            try (ResultSet output = statement.executeQuery()) {
                java.sql.ResultSetMetaData columns = output.getMetaData();
                int count = columns.getColumnCount();

                for (int i = 1; i <= count; i++) {
                    System.out.printf("%-20s", columns.getColumnLabel(i));
                }
                System.out.println();
                while (output.next()) {
                    printRow(new String[]{
                            output.getString("assignment_name"),
                            output.getString("assignment_description"),
                            output.getString("points"),
                            output.getString("category_type"),
                            output.getString("summed_points")
                    });
                }
            }
        }
    }

    // Creates a student or enrolls an existing student in the selected class.
    public void addStudent(List<String> args) throws SQLException {
        int selectedClass = requireActiveClass();
        String username = args.get(0);
        int studentId;
        boolean oldAutoCommit = connection.getAutoCommit();

        try {
            // Creating and enrolling a student must succeed together.
            connection.setAutoCommit(false);

            if (args.size() == 4) {
                studentId = Integer.parseInt(args.get(1));
                String last = args.get(2);
                String first = args.get(3);

                try (PreparedStatement statement = connection.prepareStatement(
                        """
                            INSERT INTO students (student_id, username, student_name)
                            VALUES (?, ?, ?)
                            """
                )) {
                    statement.setInt(1, studentId);
                    statement.setString(2, username);
                    statement.setString(3, first + " " + last);
                    statement.executeUpdate();
                }
            } else {
                // Find an existing student by username.
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT student_id FROM students WHERE username = ?"
                )) {
                    statement.setString(1, username);
                    try (ResultSet output = statement.executeQuery()) {
                        if (!output.next()) {
                            throw new IllegalArgumentException("Student not found.");
                        }
                        studentId = output.getInt("student_id");
                    }
                }
            }

            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO enrollment (student_id, class_id) VALUES (?, ?)"
            )) {
                statement.setInt(1, studentId);
                statement.setInt(2, selectedClass);
                statement.executeUpdate();
            }

            connection.commit();
            System.out.println("Student enrolled successfully.");
        } catch (SQLException | RuntimeException e) {
            // Don't leave a student half-created if enrollment fails.
            try {
                connection.rollback();
            } catch (SQLException rollbackError) {
                e.addSuppressed(rollbackError);
            }
            throw e;
        } finally {
            connection.setAutoCommit(oldAutoCommit);
        }
    }

    // Shows students in the selected class, with an optional search.
    public void showStudents(List<String> args) throws SQLException {
        int selectedClass = requireActiveClass();
        String search = args.isEmpty() ? "" : args.get(0).toLowerCase();

        String sql = """
                SELECT S.username, S.student_id, S.student_name
                FROM students S
                JOIN enrollment E ON S.student_id = E.student_id
                WHERE E.class_id = ?
                  AND (? = ''
                       OR LOWER(S.username) LIKE ?
                       OR LOWER(S.student_name) LIKE ?)
                ORDER BY S.student_name, S.username
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {
            statement.setInt(1, selectedClass);
            statement.setString(2, search);
            statement.setString(3, "%" + search + "%");
            statement.setString(4, "%" + search + "%");

            try (ResultSet output = statement.executeQuery()) {
                java.sql.ResultSetMetaData columns = output.getMetaData();
                int count = columns.getColumnCount();

                for (int i = 1; i <= count; i++) {
                    System.out.printf("%-20s", columns.getColumnLabel(i));
                }
                System.out.println();
                boolean found = false;

                while (output.next()) {
                    found = true;
                    printRow(new String[]{
                            output.getString("username"),
                            output.getString("student_id"),
                            output.getString("student_name")
                    });
                }

                if (!found) {
                    System.out.println("No students found.");
                }
            }
        }
    }

    // Records a grade or updates an existing grade.
    public void grade(List<String> args) throws SQLException {
        int selectedClass = requireActiveClass();

        String assignment = args.get(0);
        String username = args.get(1);

        java.math.BigDecimal points;

        // Make sure the entered grade is a valid number.
        try {
            points = new java.math.BigDecimal(args.get(2));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Grade must be a number.");
        }

        if (points.signum() < 0) {
            throw new IllegalArgumentException(
                    "Grade cannot be negative.");
        }

        // Find the assignment and the student's enrollment.
        String lookupSql = """
                SELECT A.assignment_id, A.points, E.enrollment_id
                FROM assignments A
                JOIN enrollment E ON E.class_id = A.class_id
                JOIN students S ON S.student_id = E.student_id
                WHERE A.class_id = ?
                  AND A.assignment_name = ?
                  AND S.username = ?
                """;

        int assignmentId;
        int enrollmentId;
        java.math.BigDecimal maximum;

        try (PreparedStatement statement =
                     connection.prepareStatement(lookupSql)) {
            statement.setInt(1, selectedClass);
            statement.setString(2, assignment);
            statement.setString(3, username);

            try (ResultSet output = statement.executeQuery()) {
                if (!output.next()) {
                    throw new IllegalArgumentException(
                            "Assignment not found or student not enrolled.");
                }

                assignmentId = output.getInt("assignment_id");
                enrollmentId = output.getInt("enrollment_id");
                maximum = output.getBigDecimal("points");
            }
        }

        // Insert a grade or replace the previous one.
        String gradeSql = """
                INSERT INTO grades
                    (enrollment_id, assignment_id, assignment_grade)
                VALUES (?, ?, ?)
                ON DUPLICATE KEY UPDATE assignment_grade = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(gradeSql)) {
            statement.setInt(1, enrollmentId);
            statement.setInt(2, assignmentId);
            statement.setBigDecimal(3, points);
            statement.setBigDecimal(4, points);
            statement.executeUpdate();
        }

        System.out.println("Grade saved successfully.");

        // Scores above the assignment maximum are allowed, but warned about.
        if (points.compareTo(maximum) > 0) {
            System.out.println("warning: Grade exceeds maximum of "
                    + maximum.toPlainString() + " points.");
        }
    }

    // Displays every assignment and grade for one student.
    public void studentGrades(List<String> args) throws SQLException {
        int selectedClass = requireActiveClass();
        String username = args.get(0);

        // Add your team's single student-grades reporting query here.
        // Parameter 1: class ID
        // Parameter 2: username
        // Query 1: All the selected student's assignments and their corresponding category and grade
        // Query 2: The category grade subtotals of the selected student
        // Query 3: The student with their current attempted grade and overall grade
        String[] sql = {"""
                SELECT S.student_name, A.assignment_name, C.category_type, G.assignment_grade
                    FROM students S
                        JOIN enrollment E ON S.student_id = E.student_id
                        JOIN grades G ON E.enrollment_id = G.enrollment_id
                        JOIN assignments A ON G.assignment_id = A.assignment_id
                        JOIN categories C ON A.category_id = C.category_id
                WHERE E.class_id = ?
                    AND S.username = ?
                ORDER BY C.category_type;
                """,
                """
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
                """,
                """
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
                """};

        // Output table labels for separation (They aren't necessary)
        String[] tableTitles = {"Individual Assignments", "Category Subtotals", "Attempted & Total Grades"};
        int titleIndex = 0;

        for(String query: sql) {
            try (PreparedStatement statement =
                         connection.prepareStatement(query)) {
                statement.setInt(1, selectedClass);
                statement.setString(2, username);

                try (ResultSet output = statement.executeQuery()) {
                    System.out.println(tableTitles[titleIndex++]);
                    printReport(output);
                }
            }
        }
    }

    // Shows total and attempted grades for all students in the class.
    public void gradebook() throws SQLException {
        int selectedClass = requireActiveClass();

        // Add your team's single gradebook reporting query here.
        // Parameter 1: class ID
        String sql = """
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
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {
            statement.setInt(1, selectedClass);

            try (ResultSet output = statement.executeQuery()) {
                printReport(output);
            }
        }
    }

    // Prints column headings and results from a reporting query.
    private void printReport(ResultSet output) throws SQLException {
        java.sql.ResultSetMetaData columns = output.getMetaData();
        int count = columns.getColumnCount();

        for (int i = 1; i <= count; i++) {
            System.out.printf("%-20s", columns.getColumnLabel(i));
        }
        System.out.println();

        boolean found = false;

        while (output.next()) {
            found = true;

            for (int i = 1; i <= count; i++) {
                String value = output.getString(i);
                System.out.printf("%-20s",
                        value == null ? "—" : value);
            }
            System.out.println();
        }

        if (!found) {
            System.out.println("No report data found.");
        }
    }

    // Ensures a class was selected before a class-specific command.
    private int requireActiveClass() {
        if (activeClassId == null) {
            throw new IllegalStateException("No class selected.");
        }
        return activeClassId;
    }

    // Prints a row with each column separated by a vertical bar.
    private void printRow(String[] values) {
        for (int i = 0; i < values.length; i++) {
            String temp = values[i];
            if(temp == null)
                temp = "";
            if(temp.length() > 20){
                temp = temp.substring(0, 17) + "...";
            }
            System.out.printf("%-20s", temp);
        }
        System.out.println();
    }
}
