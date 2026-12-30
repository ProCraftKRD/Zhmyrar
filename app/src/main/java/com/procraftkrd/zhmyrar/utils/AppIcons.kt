package com.procraftkrd.zhmyrar.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object AppIcons {

    /**
     * Brand paper-plane vector mark for Telegram integration.
     */
    val Telegram: ImageVector by lazy {
        ImageVector.Builder(
            name = "Telegram",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.NonZero
            ) {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                close()
                moveTo(16.64f, 8.8f)
                lineTo(15.08f, 16.14f)
                curveTo(14.96f, 16.66f, 14.65f, 16.79f, 14.21f, 16.54f)
                lineTo(11.83f, 14.79f)
                lineTo(10.68f, 15.89f)
                curveTo(10.55f, 16.02f, 10.45f, 16.13f, 10.2f, 16.13f)
                lineTo(10.37f, 13.68f)
                lineTo(14.83f, 9.65f)
                curveTo(15.02f, 9.48f, 14.79f, 9.38f, 14.53f, 9.55f)
                lineTo(9.02f, 13.02f)
                lineTo(6.65f, 12.28f)
                curveTo(6.13f, 12.12f, 6.12f, 11.76f, 6.76f, 11.51f)
                lineTo(16.02f, 7.94f)
                curveTo(16.45f, 7.78f, 16.83f, 8.04f, 16.64f, 8.8f)
                close()
            }
        }.build()
    }
}
