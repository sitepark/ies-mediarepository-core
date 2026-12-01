package com.sitepark.ies.mediarepository.core.usecase;

import com.sitepark.ies.mediarepository.core.domain.entity.Media;
import com.sitepark.ies.mediarepository.core.domain.exception.UploadNotFoundException;
import com.sitepark.ies.mediarepository.core.domain.value.Description;
import com.sitepark.ies.mediarepository.core.domain.value.NewMedia;
import com.sitepark.ies.mediarepository.core.domain.value.PreparedFile;
import com.sitepark.ies.mediarepository.core.domain.value.StoredFile;
import com.sitepark.ies.mediarepository.core.domain.value.Upload;
import com.sitepark.ies.mediarepository.core.port.MediaAuditTrail;
import com.sitepark.ies.mediarepository.core.port.MediaFileAnalyzer;
import com.sitepark.ies.mediarepository.core.port.MediaFileStore;
import com.sitepark.ies.mediarepository.core.port.MediaRepository;
import com.sitepark.ies.mediarepository.core.port.UploadedFiles;
import com.sitepark.ies.sharedkernel.security.AccessDeniedException;
import com.sitepark.ies.sharedkernel.security.Authentication;
import com.sitepark.ies.sharedkernel.security.UserAuthentication;
import jakarta.inject.Inject;
import jakarta.inject.Provider;
import java.time.Clock;
import java.time.Instant;
import org.jspecify.annotations.Nullable;

/**
 * Creates a medium from a new file. The medium is created when the file is linked with an element
 * (the holder), e.g. when an article that refers to an upload is saved; uploading alone creates no
 * medium.
 *
 * <p>Any authenticated user may create a medium. The rights on the holder are checked by the
 * caller that links the medium with it.
 */
public final class CreateMedia {

  private final MediaRepository repository;
  private final MediaFileStore fileStore;
  private final MediaFileAnalyzer analyzer;
  private final UploadedFiles uploads;
  private final MediaAuditTrail auditTrail;
  private final Provider<Authentication> authentication;
  private final Clock clock;

  @Inject
  CreateMedia(
      MediaRepository repository,
      MediaFileStore fileStore,
      MediaFileAnalyzer analyzer,
      UploadedFiles uploads,
      MediaAuditTrail auditTrail,
      Provider<Authentication> authentication) {
    this(repository, fileStore, analyzer, uploads, auditTrail, authentication, Clock.systemUTC());
  }

  CreateMedia(
      MediaRepository repository,
      MediaFileStore fileStore,
      MediaFileAnalyzer analyzer,
      UploadedFiles uploads,
      MediaAuditTrail auditTrail,
      Provider<Authentication> authentication,
      Clock clock) {
    this.repository = repository;
    this.fileStore = fileStore;
    this.analyzer = analyzer;
    this.uploads = uploads;
    this.auditTrail = auditTrail;
    this.authentication = authentication;
    this.clock = clock;
  }

  /**
   * Creates a medium from a file that is already analysed and prepared for the binary store.
   *
   * @param newMedia the medium, its prepared file and its holder
   * @return the created medium with its id and the place of its file
   * @throws AccessDeniedException if there is no authenticated user
   */
  public Media create(NewMedia newMedia) {
    Authentication auth = this.authenticated();
    Instant now = Instant.now(this.clock);
    String userId = auth instanceof UserAuthentication user ? user.user().id() : null;
    Media media =
        newMedia.media().toBuilder()
            .created(now)
            .createdBy(userId)
            .changed(now)
            .changedBy(userId)
            .build();
    Media created = this.repository.create(media, newMedia.fileVersion());
    String id = created.getId().orElseThrow(() -> new IllegalStateException("medium without id"));
    StoredFile place =
        created
            .getFile()
            .orElseThrow(() -> new IllegalStateException("medium " + id + " without file"));
    boolean put = false;
    try {
      this.fileStore.put(place, newMedia.file());
      put = true;
    } finally {
      if (!put) {
        this.repository.remove(id);
      }
    }
    this.auditTrail.created(created, newMedia.holderId());
    return created;
  }

  /**
   * Creates a medium from an upload of the current user. The upload is analysed and prepared,
   * becomes a medium and is used up. The description of the medium is the one given with the
   * upload, completed by the one read from the file (IPTC, EXIF, XMP, tags): a given value wins.
   *
   * @param uploadId the id of the upload
   * @param holderId the element the medium is created for, if known
   * @return the created medium with its id and the place of its file
   * @throws AccessDeniedException if there is no authenticated user
   * @throws UploadNotFoundException if the current user has no upload with that id
   * @throws IllegalArgumentException if the description of the upload does not fit the kind of
   *     the file
   */
  public Media createFromUpload(String uploadId, @Nullable String holderId) {
    this.authenticated();
    Upload upload =
        this.uploads.get(uploadId).orElseThrow(() -> new UploadNotFoundException(uploadId));
    PreparedFile prepared = this.analyzer.prepare(upload.file(), upload.originalFilename());
    Description description = upload.description();
    if (description != null && !description.fits(prepared.metadata().kind())) {
      throw new IllegalArgumentException(
          description.getClass().getSimpleName()
              + " for upload "
              + uploadId
              + " of kind "
              + prepared.metadata().kind());
    }
    Media media =
        Media.builder()
            .filename(prepared.filename())
            .metadata(prepared.metadata())
            .description(
                description == null
                    ? prepared.description()
                    : description.withDefaults(prepared.description()))
            .build();
    Media created = this.create(new NewMedia(media, upload.file(), this.clock.millis(), holderId));
    this.uploads.consume(uploadId);
    return created;
  }

  private Authentication authenticated() {
    @Nullable Authentication auth = this.authentication.get();
    if (auth == null) {
      throw new AccessDeniedException("Not allowed to create media without authentication");
    }
    return auth;
  }
}
