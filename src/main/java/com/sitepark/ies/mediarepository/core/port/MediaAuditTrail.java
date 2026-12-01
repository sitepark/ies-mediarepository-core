package com.sitepark.ies.mediarepository.core.port;

import com.sitepark.ies.mediarepository.core.domain.entity.Media;
import org.jspecify.annotations.Nullable;

/** Port through which the changes of media are recorded in the audit log. */
public interface MediaAuditTrail {

  /**
   * Records a change of the description of a medium.
   *
   * @param before the medium before the change
   * @param after the medium after the change
   */
  void descriptionChanged(Media before, Media after);

  /**
   * Records the creation of a medium.
   *
   * @param media the new medium
   * @param holderId the element the medium was created for, if known
   */
  void created(Media media, @Nullable String holderId);
}
