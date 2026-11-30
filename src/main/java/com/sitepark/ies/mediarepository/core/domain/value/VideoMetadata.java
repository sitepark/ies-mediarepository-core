package com.sitepark.ies.mediarepository.core.domain.value;

import org.jspecify.annotations.Nullable;

/**
 * The technical metadata of a video.
 *
 * @param mimeType the MIME type of the file
 * @param size the size of the file in bytes
 * @param checksum the MD5 checksum of the file as hex string
 * @param originalFilename the name of the file as it was uploaded
 * @param width the width in pixels
 * @param height the height in pixels
 */
public record VideoMetadata(
    @Nullable String mimeType,
    long size,
    @Nullable String checksum,
    @Nullable String originalFilename,
    int width,
    int height)
    implements Metadata {

  public VideoMetadata {
    MetadataValues.checkSize(size);
    MetadataValues.checkDimensions(width, height);
    mimeType = MetadataValues.blankToNull(mimeType);
    checksum = MetadataValues.blankToNull(checksum);
    originalFilename = MetadataValues.blankToNull(originalFilename);
  }

  @Override
  public MediaKind kind() {
    return MediaKind.VIDEO;
  }
}
