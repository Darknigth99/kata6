package software.ulpgc.kata6.Application;

import io.javalin.Javalin;
import io.javalin.http.Context;
import org.jetbrains.annotations.NotNull;
import software.ulpgc.kata6.Architecture.Histogram;
import software.ulpgc.kata6.Architecture.HistogramBuilder;
import software.ulpgc.kata6.Architecture.Movie;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.stream.Stream;

public class Main {
    private final static File database = new File("movies.db");
    public static void main(String[] args) {

        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database.getAbsolutePath())) {
            connection.setAutoCommit(false);
            createDatabaseIfRequired(connection);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        Javalin app = Javalin.create();
        app.get("/movies/year", Main::moviesByYear);
        app.start(8080);
    }

    private static void moviesByYear(@NotNull Context c) {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database.getAbsolutePath())) {
            c.json(new DatabaseStore(connection).moviesByYear(getParamYear(c)).toList());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private static int getParamYear(Context c) {
        return c.queryParam("year") == null ? 2000 : toInt(c.queryParam("year"));
    }

    private static void createDatabaseIfRequired(Connection connection) {
        if (database.length() > 0) return;
        new DatabaseRecorder(connection).record(new RemoteStore(Main::fromTsv).movies());
    }

    private static Histogram histogramOf(Stream<Movie> movies) {
        return HistogramBuilder.with(movies)
                .title("Movies per year")
                .x("Year")
                .y("Amount of movies")
                .legend("Movies")
                .build(Movie::year);
    }

    private static Stream<Movie> filter(Stream<Movie> movies) {
        return movies
                .filter(m -> m.year() >= 1950)
                .filter(m -> m.year() <= 2020);
    }

    private static Stream<Movie> moviesIn(Connection connection) {
        return new DatabaseStore(connection).movies();
    }

    private static Movie fromTsv(String s) {
        return fromTsv(s.split("\t"));
    }

    private static Movie fromTsv(String[] split) {
        return new Movie(
                split[2],
                toInt(split[5]),
                toInt(split[7])
        );
    }

    private static int toInt(String s) {
        if (s.equals("\\N")) return -1;
        return Integer.parseInt(s);
    }
}
