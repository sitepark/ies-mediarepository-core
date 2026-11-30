package com.sitepark.ies.mediarepository.core.domain.value;

/**
 * The place of the file of a medium in the binary store. The store distributes the files over three
 * directory levels; a file is kept as {@code <version>.bin} below its slot.
 *
 * @param level1 the first directory level
 * @param level2 the second directory level
 * @param level3 the third directory level
 * @param file the number of the file within the third level
 * @param version the version the file was stored with
 */
public record StoredFile(int level1, int level2, int level3, int file, long version) {

  public StoredFile {
    if (level1 < 0 || level2 < 0 || level3 < 0 || file < 0) {
      throw new IllegalArgumentException(
          "negative slot " + level1 + "/" + level2 + "/" + level3 + "/" + file);
    }
  }
}
