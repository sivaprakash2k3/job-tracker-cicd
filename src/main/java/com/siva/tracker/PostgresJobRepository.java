package com.siva.tracker;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.sql.DataSource;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("postgres")
public class PostgresJobRepository implements JobRepository {
    private final DataSource dataSource;
    private volatile boolean schemaReady;

    public PostgresJobRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public JobApplication save(JobApplication job) {
        String id = UUID.randomUUID().toString();
        String sql = "INSERT INTO job_applications (id, company, role, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection()) {
            ensureSchema(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, id);
                ps.setString(2, nz(job.company()));
                ps.setString(3, nz(job.role()));
                ps.setString(4, nz(job.status()));
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save the application", e);
        }
        return new JobApplication(id, job.company(), job.role(), job.status());
    }

    @Override
    public List<JobApplication> findAll() {
        String sql = "SELECT id, company, role, status FROM job_applications ORDER BY created_at";
        List<JobApplication> result = new ArrayList<>();
        try (Connection conn = dataSource.getConnection()) {
            ensureSchema(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new JobApplication(
                            rs.getString("id"),
                            rs.getString("company"),
                            rs.getString("role"),
                            rs.getString("status")));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not read the applications", e);
        }
        return result;
    }

    // Creates the table on first use. Real projects use a migration tool (Flyway or
    // Liquibase) for this; it is kept simple here.
    private void ensureSchema(Connection conn) throws SQLException {
        if (schemaReady) {
            return;
        }
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS job_applications ("
                    + "id varchar(36) PRIMARY KEY, "
                    + "company varchar(200), "
                    + "role varchar(200), "
                    + "status varchar(50), "
                    + "created_at timestamp NOT NULL DEFAULT now())");
        }
        schemaReady = true;
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}