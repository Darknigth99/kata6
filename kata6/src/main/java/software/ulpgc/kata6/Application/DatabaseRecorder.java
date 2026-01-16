package software.ulpgc.kata6.Application;

import software.ulpgc.kata6.Architecture.Movie;
import software.ulpgc.kata6.Architecture.Recorder;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.stream.Stream;

public class DatabaseRecorder implements Recorder {
    private final Connection connection;
    private final PreparedStatement statement;

    public DatabaseRecorder(Connection connection) {
        try {
            this.connection = connection;
            createTableIfNotExists(connection);
            this.statement = connection.prepareStatement("INSERT INTO movies (title, year, duration) VALUES (?, ?, ?)");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void createTableIfNotExists(Connection connection) throws SQLException {
        connection.createStatement().execute("CREATE TABLE IF NOT EXISTS movies (title TEXT, year INTEGER, duration INTEGER)");
    }

    @Override
    public void record(Stream<Movie> movies) {
        movies.forEach(this::record);
    }

    private void record(Movie m) {
        try {
            write(m);
            flushBatchIfRequired();
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private int count = 0;
    private void flushBatchIfRequired() throws SQLException {
        if (++count % 1_000 != 0) return;
        flushBatch();
    }

    private void flushBatch() throws SQLException {
        statement.executeBatch();
        count = 0;
    }

    private void write(Movie m) throws SQLException {
        statement.setString(1, m.title());
        statement.setInt(2, m.year());
        statement.setInt(3, m.duration());
        statement.addBatch();
    }
}
