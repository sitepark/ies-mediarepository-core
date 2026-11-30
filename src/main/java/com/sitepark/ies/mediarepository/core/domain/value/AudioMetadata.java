package com.sitepark.ies.mediarepository.core.domain.value;

import org.jspecify.annotations.Nullable;

/**
 * The technical metadata of an audio file.
 *
 * @param mimeType the MIME type of the file
 * @param size the size of the file in bytes
 * @param checksum the MD5 checksum of the file as hex string
 * @param originalFilename the name of the file as it was uploaded
 */
public record AudioMetadata(
    @Nullable String mimeType,
    long size,
    @Nullable String checksum,
    @Nullable String originalFilename)
    implements Metadata {

  public AudioMetadata {
    MetadataValues.checkSize(size);
    mimeType = MetadataValues.blankToNull(mimeType);
    checksum = MetadataValues.blankToNull(checksum);
    originalFilename = MetadataValues.blankToNull(originalFilename);
  }

  @Override
  public MediaKind kind() {
    return MediaKind.AUDIO;
  }
}
