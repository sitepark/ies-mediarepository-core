package com.sitepark.ies.mediarepository.core.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.sitepark.ies.mediarepository.core.domain.entity.Media;
import com.sitepark.ies.mediarepository.core.port.AccessControl;
import com.sitepark.ies.mediarepository.core.port.MediaRepository;
import java.util.List;
import org.junit.jupiter.api.Test;

class GetMediaListTest {

  @Test
  void theReadableMediaAreReturnedInTheOrderOfTheIds() {
    MediaRepository repository = mock();
    AccessControl accessControl = mock();
    when(accessControl.isMediaReadable(any())).thenAnswer(call -> !"2".equals(call.getArgument(0)));
    when(repository.getAll(List.of("3", "1", "4")))
        .thenReturn(List.of(Media.builder().id("1").build(), Media.builder().id("3").build()));

    List<Media> media =
        new GetMediaList(repository, accessControl).getMediaList(List.of("3", "2", "1", "4"));

    assertThat(media)
        .as("without the unreadable 2 and the missing 4, in the order asked for")
        .extracting(m -> m.getId().orElseThrow())
        .containsExactly("3", "1");
  }
}
