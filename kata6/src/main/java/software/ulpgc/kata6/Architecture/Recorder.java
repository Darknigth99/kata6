package software.ulpgc.kata6.Architecture;

import java.util.stream.Stream;

public interface Recorder {

    void record(Stream<Movie> movies);
}
