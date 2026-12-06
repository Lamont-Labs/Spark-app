package com.lamontlabs.spark.design

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.lamontlabs.spark.R

private val landscapePrints = intArrayOf(
    R.drawable.afterglow_mesa,
    R.drawable.afterglow_moon,
    R.drawable.afterglow_tide
)

/** Bundled decorative prints scale to the card without interrupting TalkBack's reading order. */
@Composable
fun SparkLandscape(modifier: Modifier = Modifier, phase: Int = 0) {
    val print = landscapePrints[Math.floorMod(phase, landscapePrints.size)]
    Image(
        painter = painterResource(print),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}
