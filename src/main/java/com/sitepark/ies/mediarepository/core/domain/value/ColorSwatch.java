package com.sitepark.ies.mediarepository.core.domain.value;

import org.jspecify.annotations.Nullable;

/**
 * The characteristic colors of an image, each as a CSS color value such as {@code #a1b2c3}.
 *
 * @param average the average color
 * @param vibrant the vibrant color
 * @param muted the muted color
 * @param darkVibrant the dark vibrant color
 * @param darkMuted the dark muted color
 * @param lightVibrant the light vibrant color
 * @param lightMuted the light muted color
 */
public record ColorSwatch(
    @Nullable String average,
    @Nullable String vibrant,
    @Nullable String muted,
    @Nullable String darkVibrant,
    @Nullable String darkMuted,
    @Nullable String lightVibrant,
    @Nullable String lightMuted) {}
