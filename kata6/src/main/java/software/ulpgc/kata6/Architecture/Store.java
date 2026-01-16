package software.ulpgc.kata6.Architecture;

import java.util.stream.Stream;

public interface Store {

    Stream<Movie> movies();
}
