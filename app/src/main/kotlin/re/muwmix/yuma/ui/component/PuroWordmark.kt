/*
 * YumaPlayer (2026) | Modified work by MuwMix
 * GPL-3.0 License | Contributors: see git history
 */

package re.muwmix.yuma.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import re.muwmix.yuma.R

/**
 * Full-colour puro wordmark with a fully transparent background.
 *
 * Drawn directly on the surface behind it (no cream card, no pill, no tint) so the
 * festive red/green/white artwork stays clean in both light and dark themes.
 */
@Composable
fun PuroWordmark(
    modifier: Modifier = Modifier,
    wordmarkHeight: Dp = 28.dp,
) {
    Image(
        painter = painterResource(R.drawable.puro_wordmark),
        contentDescription = stringResource(R.string.app_name),
        contentScale = ContentScale.Fit,
        modifier = modifier.height(wordmarkHeight),
    )
}
