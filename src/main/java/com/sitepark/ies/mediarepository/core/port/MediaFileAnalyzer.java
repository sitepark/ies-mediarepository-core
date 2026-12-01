package com.sitepark.ies.mediarepository.core.port;

import com.sitepark.ies.mediarepository.core.domain.value.PreparedFile;
import java.nio.file.Path;

/** Port that analyses a new file and prepares it for the binary store. */
@FunctionalInterface
public interface MediaFileAnalyzer {

  /**
   * Analyses a file and prepares it, e.g. scales an image. The prepared data stay next to the file
   * until {@link MediaFileStore#put} takes them over.
   *
   * @param file the file to analyse
   * @param originalFilename the name of the file as it was uploaded
   * @return the name under which the file is published, its technical metadata and the
   *     description read from the file
   */
  PreparedFile prepare(Path file, String originalFilename);
}
