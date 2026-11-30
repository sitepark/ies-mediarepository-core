package com.sitepark.ies.mediarepository.core.domain.value;

import org.jspecify.annotations.Nullable;

/**
 * The technical metadata of a medium of another kind.
 *
 * @param mimeType the MIME type of the file
 * @param size the size of the file in bytes
 * @param checksum the MD5 checksum of the file as hex string
 * @param originalFilename the name of the file as it was uploaded
 */
public record OtherMetadata(
    @Nullable String mimeType,
    long size,
    @Nullable String checksum,
    @Nullable String originalFilename)
    implements Metadata {

  /** The metadata of a medium without file yet. */
  public static final OtherMetadata EMPTY = new OtherMetadata(null, 0, null, null);

  public OtherMetadata {
    MetadataValues.checkSize(size);
    mimeType = MetadataValues.blankToNull(mimeType);
    checksum = MetadataValues.blankToNull(checksum);
    originalFilename = MetadataValues.blankToNull(originalFilename);
  }

  @Override
  public MediaKind kind() {
    return MediaKind.OTHER;
  }
}
