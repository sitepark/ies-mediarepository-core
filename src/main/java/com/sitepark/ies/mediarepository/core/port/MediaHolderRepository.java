package com.sitepark.ies.mediarepository.core.port;

import java.util.List;

/** Port via which the elements holding a medium are found, e.g. the media articles linking it. */
@SuppressWarnings("PMD.ImplicitFunctionalInterface")
public interface MediaHolderRepository {

  /**
   * The elements holding a medium.
   *
   * @param mediaId the id of the medium
   * @return the ids of the holding elements, empty if nothing holds the medium
   */
  List<String> getHolders(String mediaId);
}
