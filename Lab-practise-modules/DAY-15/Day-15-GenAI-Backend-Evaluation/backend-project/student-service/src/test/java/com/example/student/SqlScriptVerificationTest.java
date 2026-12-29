package com.example.student;

import org.h2.tools.RunScript;
import org.junit.jupiter.api.Test;

import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;

import static org.junit.jupiter.api.Assertions.*;

class SqlScriptVerificationTest {
    private Connection connect() throws SQLException {
        return DriverManager.getConnection("jdbc:h2:mem:sqlverify-" + System.nanoTime());
    }

    private void runScript(Connection connection, Path script) throws Exception {
        try (Reader reader = Files.newBufferedReader(script)) {
            RunScript.execute(connection, reader);
        }
    }

    @Test
    void schemaSampleAndCrudScriptsExecuteInH2() throws Exception {
        Path sqlRoot = Path.of("..", "..", "sql-queries").normalize();
        try (Connection connection = connect()) {
            runScript(connection, sqlRoot.resolve("schema.sql"));
            runScript(connection, sqlRoot.resolve("sample-data.sql"));

            try (ResultSet result = connection.createStatement().executeQuery(
                    "SELECT COUNT(*) AS student_count FROM students")) {
                assertTrue(result.next());
                assertEquals(3, result.getInt("student_count"));
            }

            runScript(connection, sqlRoot.resolve("insert-queries.sql"));
            try (ResultSet result = connection.createStatement().executeQuery(
                    "SELECT COUNT(*) AS student_count FROM students")) {
                assertTrue(result.next());
                assertEquals(4, result.getInt("student_count"));
            }

            runScript(connection, sqlRoot.resolve("update-queries.sql"));
            try (ResultSet result = connection.createStatement().executeQuery(
                    "SELECT email FROM students WHERE student_id = 1")) {
                assertTrue(result.next());
                assertEquals("asha.kumar@example.com", result.getString("email"));
            }

            runScript(connection, sqlRoot.resolve("join-queries.sql"));
            runScript(connection, sqlRoot.resolve("group-by-queries.sql"));
            runScript(connection, sqlRoot.resolve("delete-queries.sql"));

            try (ResultSet result = connection.createStatement().executeQuery(
                    "SELECT COUNT(*) AS student_count FROM students")) {
                assertTrue(result.next());
                assertEquals(3, result.getInt("student_count"));
            }
        }
    }
}
