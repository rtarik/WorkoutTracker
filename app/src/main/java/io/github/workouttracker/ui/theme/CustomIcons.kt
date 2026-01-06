package io.github.workouttracker.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object CustomIcons {
    val Pushups: ImageVector
        get() = ImageVector.Builder(
            name = "Pushups",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.NonZero
            ) {
                // Ground
                moveTo(2f, 21f)
                lineTo(22f, 21f)
                lineTo(22f, 23f)
                lineTo(2f, 23f)
                close()
                // Head (Lowered)
                moveTo(20.5f, 10.5f)
                arcTo(2.5f, 2.5f, 0f, true, true, 15.5f, 10.5f)
                arcTo(2.5f, 2.5f, 0f, true, true, 20.5f, 10.5f)
                close()
                // Body (Lower plank / bent arms)
                moveTo(4f, 20f) // Feet
                lineTo(16f, 14f) // Shoulder (Lower)
                lineTo(14.5f, 12.5f)
                lineTo(2.5f, 18.5f)
                close()
                // Arms (Shorter / Bent)
                moveTo(16f, 14f)
                lineTo(16f, 21f) 
                lineTo(18f, 21f)
                lineTo(18f, 14f)
                close()
            }
        }.build()

    val Pullups: ImageVector
        get() = ImageVector.Builder(
            name = "Pullups",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.NonZero
            ) {
                // Bar
                moveTo(2f, 2f)
                lineTo(22f, 2f)
                lineTo(22f, 4f)
                lineTo(2f, 4f)
                close()
                
                // Head
                moveTo(12f, 7f)
                arcTo(2.5f, 2.5f, 0f, true, true, 12f, 12f)
                arcTo(2.5f, 2.5f, 0f, true, true, 12f, 7f)
                close()
                
                // Arms
                moveTo(7f, 2f)
                lineTo(9f, 2f)
                lineTo(10f, 8f) 
                lineTo(14f, 8f) 
                lineTo(15f, 2f)
                lineTo(17f, 2f)
                lineTo(16f, 10f)
                lineTo(8f, 10f)
                close()
                
                // Torso
                moveTo(10f, 10f)
                lineTo(14f, 10f)
                lineTo(13f, 16f)
                lineTo(11f, 16f)
                close()
                
                // Legs (Short and distinct)
                moveTo(11f, 16f)
                lineTo(12f, 16f)
                lineTo(12f, 19f) // Short leg 1
                lineTo(11f, 19f)
                close()
                
                moveTo(12f, 16f)
                lineTo(13f, 16f)
                lineTo(13f, 19f) // Short leg 2
                lineTo(12f, 19f)
                close()
            }
        }.build()

    val Squats: ImageVector
        get() = ImageVector.Builder(
            name = "Squats",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
             path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.NonZero
            ) {
                // Head
                moveTo(14.5f, 5f)
                arcTo(2.5f, 2.5f, 0f, true, true, 9.5f, 5f)
                arcTo(2.5f, 2.5f, 0f, true, true, 14.5f, 5f)
                close()
                
                // Torso
                moveTo(10f, 8f)
                lineTo(14f, 8f)
                lineTo(14f, 14f)
                lineTo(10f, 14f)
                close()
                
                // Arms (Added) - Outwards
                moveTo(14f, 9f) 
                lineTo(18f, 7f) // Right arm up/out
                lineTo(18f, 9f)
                lineTo(14f, 11f)
                close()

                moveTo(10f, 9f)
                lineTo(6f, 7f) // Left arm up/out
                lineTo(6f, 9f)
                lineTo(10f, 11f)
                close()
                
                // Thighs
                moveTo(14f, 14f)
                lineTo(17f, 13f) 
                lineTo(17f, 15f)
                lineTo(14f, 16f) 
                close()
                
                moveTo(10f, 14f)
                lineTo(7f, 13f)
                lineTo(7f, 15f)
                lineTo(10f, 16f)
                close()
                
                // Lower legs (Shorter)
                 moveTo(17f, 13f)
                 lineTo(17f, 19f) // Shorter
                 lineTo(15f, 19f)
                 lineTo(15f, 14f)
                 close()

                 moveTo(7f, 13f)
                 lineTo(7f, 19f) // Shorter
                 lineTo(9f, 19f)
                 lineTo(9f, 14f)
                 close()
                close()
            }
        }.build()

    val Barbell: ImageVector
        get() = ImageVector.Builder(
            name = "Barbell",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.NonZero
            ) {
                 // Horizontal Barbell Path (Merged Contour)
                 // Start Top-Left Outer
                 moveTo(2f, 8f)
                 horizontalLineToRelative(3f)
                 verticalLineTo(7f) // Up to top of inner
                 horizontalLineToRelative(2f)
                 verticalLineToRelative(4f) // Down to top of bar (y=11)
                 horizontalLineToRelative(10f)
                 verticalLineTo(7f) // Up to top of right inner
                 horizontalLineToRelative(2f)
                 verticalLineToRelative(1f) // Down to top of right outer
                 horizontalLineToRelative(3f)
                 verticalLineToRelative(8f) 
                 horizontalLineToRelative(-3f)
                 verticalLineToRelative(1f) // Down to bottom of right inner
                 horizontalLineToRelative(-2f)
                 verticalLineToRelative(-4f) // Up to bottom of bar (y=13)
                 horizontalLineTo(7f)
                 verticalLineToRelative(4f) // Down to bottom of left inner
                 horizontalLineTo(5f)
                 verticalLineToRelative(-1f) // Up to bottom of left outer
                 horizontalLineTo(2f)
                 verticalLineTo(8f)
                 close()
            }
        }.build()
}
