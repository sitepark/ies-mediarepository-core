package com.sitepark.ies.mediarepository.core.port;

import com.sitepark.ies.mediarepository.core.domain.value.StoredFile;
import java.nio.file.Path;

/** Port that keeps the files of the media in the binary store. */
@FunctionalInterface
public interface MediaFileStore {

  /**
   * Takes a prepared file over to its place in the binary store, with the data prepared next to
   * it (e.g. scaled images, extracted content).
   *
   * @param place the place of the file, given by {@link MediaRepository#create}
   * @param file the prepared file
   * @throws java.io.UncheckedIOException if the file could not be taken over
   */
  void put(StoredFile place, Path file);
}
