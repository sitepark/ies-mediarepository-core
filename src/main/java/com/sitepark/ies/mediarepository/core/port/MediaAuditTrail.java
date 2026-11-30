package com.sitepark.ies.mediarepository.core.port;

import com.sitepark.ies.mediarepository.core.domain.entity.Media;

/** Port through which the changes of media are recorded in the audit log. */
@SuppressWarnings("PMD.ImplicitFunctionalInterface")
public interface MediaAuditTrail {

  /**
   * Records a change of the description of a medium.
   *
   * @param before the medium before the change
   * @param after the medium after the change
   */
  void descriptionChanged(Media before, Media after);
}
