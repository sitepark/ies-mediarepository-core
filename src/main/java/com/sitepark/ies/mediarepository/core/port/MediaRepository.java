package com.sitepark.ies.mediarepository.core.port;

import com.sitepark.ies.mediarepository.core.domain.entity.Media;
import com.sitepark.ies.mediarepository.core.domain.entity.MediaReference;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Interface of the media repository that defines all the methods required for the use cases.
 */
public interface MediaRepository {

  Optional<Media> get(String mediaId);

  /** The media with the given ids that exist, in no particular order. */
  List<Media> getAll(Collection<String> mediaIds);

  /**
   * Creates a new medium and gives its file a place in the binary store. A medium without an id
   * gets a new one.
   *
   * @param media the new medium, without a file
   * @param fileVersion the version the file is stored with
   * @return the medium with its id and the place of its file
   * @throws IllegalStateException if a medium with the id of the given one already exists
   */
  Media create(Media media, long fileVersion);

  /** Stores a medium that has an id, as a new one or replacing the stored one. */
  void store(Media media);

  void addReference(MediaReference reference);

  void remove(String mediaId);

  void removeReferencesUsedBy(String usedBy);

  List<MediaReference> getReferencesUsedBy(String usedBy);

  List<MediaReference> getReferencesByMedia(String mediaId);
}
