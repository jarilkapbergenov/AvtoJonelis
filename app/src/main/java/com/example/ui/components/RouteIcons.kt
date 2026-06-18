package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object AppIcons {
    val Bus: ImageVector
        get() = ImageVector.Builder(
            name = "Bus",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).run {
            path(fill = SolidColor(Color.Black)) {
                moveTo(18.0f, 2.0f)
                horizontalLineTo(6.0f)
                curveTo(4.9f, 2.0f, 4.0f, 2.9f, 4.0f, 4.0f)
                verticalLineTo(16.0f)
                curveTo(4.0f, 17.5f, 5.0f, 18.8f, 6.5f, 19.3f)
                lineTo(5.0f, 21.0f)
                verticalLineTo(22.0f)
                horizontalLineTo(7.0f)
                lineTo(9.0f, 20.0f)
                horizontalLineTo(15.0f)
                lineTo(17.0f, 22.0f)
                horizontalLineTo(19.0f)
                verticalLineTo(21.0f)
                lineTo(17.5f, 19.3f)
                curveTo(19.0f, 18.8f, 20.0f, 17.5f, 20.0f, 16.0f)
                verticalLineTo(4.0f)
                curveTo(20.0f, 2.9f, 19.1f, 2.0f, 18.0f, 2.0f)
                close()
                moveTo(6.0f, 6.0f)
                horizontalLineTo(18.0f)
                verticalLineTo(10.0f)
                horizontalLineTo(6.0f)
                verticalLineTo(6.0f)
                close()
                moveTo(8.0f, 15.0f)
                curveTo(7.17f, 15.0f, 6.5f, 14.33f, 6.5f, 13.5f)
                curveTo(6.5f, 12.67f, 7.17f, 12.0f, 8.0f, 12.0f)
                curveTo(8.83f, 12.0f, 9.5f, 12.67f, 9.5f, 13.5f)
                curveTo(9.5f, 14.33f, 8.83f, 15.0f, 8.0f, 15.0f)
                close()
                moveTo(16.0f, 15.0f)
                curveTo(15.17f, 15.0f, 14.5f, 14.33f, 14.5f, 13.5f)
                curveTo(14.5f, 12.67f, 15.17f, 12.0f, 16.0f, 12.0f)
                curveTo(16.83f, 12.0f, 17.5f, 12.67f, 17.5f, 13.5f)
                curveTo(17.5f, 14.33f, 16.83f, 15.0f, 16.0f, 15.0f)
                close()
            }
            build()
        }

    val Chat: ImageVector
        get() = ImageVector.Builder(
            name = "Chat",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).run {
            path(fill = SolidColor(Color.Black)) {
                moveTo(20.0f, 2.0f)
                horizontalLineTo(4.0f)
                curveTo(2.9f, 2.0f, 2.0f, 2.9f, 2.0f, 4.0f)
                verticalLineTo(22.0f)
                lineTo(6.0f, 18.0f)
                horizontalLineTo(20.0f)
                curveTo(21.1f, 18.0f, 22.0f, 17.1f, 22.0f, 16.0f)
                verticalLineTo(4.0f)
                curveTo(22.0f, 2.9f, 21.1f, 2.0f, 20.0f, 2.0f)
                close()
                moveTo(17.0f, 14.0f)
                horizontalLineTo(7.0f)
                verticalLineTo(12.0f)
                horizontalLineTo(17.0f)
                verticalLineTo(14.0f)
                close()
                moveTo(17.0f, 11.0f)
                horizontalLineTo(7.0f)
                verticalLineTo(9.0f)
                horizontalLineTo(17.0f)
                verticalLineTo(11.0f)
                close()
                moveTo(17.0f, 8.0f)
                horizontalLineTo(7.0f)
                verticalLineTo(6.0f)
                horizontalLineTo(17.0f)
                verticalLineTo(8.0f)
                close()
            }
            build()
        }

    val Map: ImageVector
        get() = ImageVector.Builder(
            name = "Map",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).run {
            path(fill = SolidColor(Color.Black)) {
                moveTo(20.5f, 3.0f)
                lineTo(15.0f, 5.1f)
                lineTo(9.0f, 3.0f)
                lineTo(3.5f, 5.1f)
                curveTo(3.2f, 5.2f, 3.0f, 5.5f, 3.0f, 5.8f)
                verticalLineTo(20.5f)
                curveTo(3.0f, 21.0f, 3.5f, 21.4f, 4.0f, 21.2f)
                lineTo(9.0f, 18.9f)
                lineTo(15.0f, 21.0f)
                lineTo(20.0f, 18.9f)
                curveTo(20.4f, 18.7f, 21.0f, 18.3f, 21.0f, 17.8f)
                verticalLineTo(3.5f)
                curveTo(21.0f, 3.0f, 20.6f, 2.8f, 20.5f, 3.0f)
                close()
                moveTo(15.0f, 19.0f)
                lineTo(9.0f, 16.9f)
                verticalLineTo(5.1f)
                lineTo(15.0f, 7.2f)
                verticalLineTo(19.0f)
                close()
            }
            build()
        }

    val Admin: ImageVector
        get() = ImageVector.Builder(
            name = "Admin",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).run {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12.0f, 1.0f)
                curveTo(6.5f, 1.0f, 2.0f, 5.5f, 2.0f, 11.0f)
                curveTo(2.0f, 14.3f, 3.6f, 17.2f, 6.2f, 19.0f)
                lineTo(12.0f, 23.0f)
                lineTo(17.8f, 19.0f)
                curveTo(20.4f, 17.2f, 22.0f, 14.3f, 22.0f, 11.0f)
                curveTo(22.0f, 5.5f, 17.5f, 1.0f, 12.0f, 1.0f)
                close()
                moveTo(12.0f, 15.0f)
                curveTo(10.3f, 15.0f, 9.0f, 13.7f, 9.0f, 12.0f)
                curveTo(9.0f, 10.3f, 10.3f, 9.0f, 12.0f, 9.0f)
                curveTo(13.7f, 9.0f, 15.0f, 10.3f, 15.0f, 12.0f)
                curveTo(15.0f, 13.7f, 13.7f, 15.0f, 12.0f, 15.0f)
                close()
            }
            build()
        }

    val Visibility: ImageVector
        get() = ImageVector.Builder(
            name = "Visibility",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).run {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12.0f, 4.5f)
                curveTo(7.0f, 4.5f, 2.73f, 7.61f, 1.0f, 12.0f)
                curveTo(2.73f, 16.39f, 7.0f, 19.5f, 12.0f, 19.5f)
                curveTo(17.0f, 19.5f, 21.27f, 16.39f, 23.0f, 12.0f)
                curveTo(21.27f, 7.61f, 17.0f, 4.5f, 12.0f, 4.5f)
                close()
                moveTo(12.0f, 17.0f)
                curveTo(9.24f, 17.0f, 7.0f, 14.76f, 7.0f, 12.0f)
                curveTo(7.0f, 9.24f, 9.24f, 7.0f, 12.0f, 7.0f)
                curveTo(14.76f, 7.0f, 17.0f, 9.24f, 17.0f, 12.0f)
                curveTo(17.0f, 14.76f, 14.76f, 17.0f, 12.0f, 17.0f)
                close()
                moveTo(12.0f, 9.0f)
                curveTo(10.34f, 9.0f, 9.0f, 10.34f, 9.0f, 12.0f)
                curveTo(9.0f, 13.66f, 10.34f, 15.0f, 12.0f, 15.0f)
                curveTo(13.66f, 15.0f, 15.0f, 13.66f, 15.0f, 12.0f)
                curveTo(15.0f, 10.34f, 13.66f, 9.0f, 12.0f, 9.0f)
                close()
            }
            build()
        }

    val VisibilityOff: ImageVector
        get() = ImageVector.Builder(
            name = "VisibilityOff",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).run {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12.0f, 7.0f)
                curveTo(14.76f, 7.0f, 17.0f, 9.24f, 17.0f, 12.0f)
                curveTo(17.0f, 13.35f, 16.46f, 14.58f, 15.59f, 15.48f)
                lineTo(17.0f, 16.89f)
                curveTo(18.52f, 15.61f, 19.64f, 13.91f, 20.24f, 12.0f)
                curveTo(18.66f, 8.21f, 15.41f, 5.5f, 11.5f, 5.5f)
                curveTo(10.22f, 5.5f, 8.98f, 5.79f, 7.84f, 6.32f)
                lineTo(9.4f, 7.88f)
                curveTo(10.21f, 7.33f, 11.08f, 7.0f, 12.0f, 7.0f)
                close()
                moveTo(2.0f, 4.27f)
                lineTo(4.28f, 6.55f)
                curveTo(2.78f, 7.89f, 1.68f, 9.68f, 1.11f, 11.5f)
                curveTo(2.7f, 15.29f, 5.95f, 18.0f, 9.85f, 18.0f)
                curveTo(11.19f, 18.0f, 12.47f, 17.68f, 13.62f, 17.11f)
                lineTo(15.93f, 19.42f)
                lineTo(17.33f, 18.02f)
                lineTo(3.4f, 4.09f)
                close()
                moveTo(5.62f, 7.89f)
                lineTo(7.51f, 9.78f)
                curveTo(7.19f, 10.45f, 7.0f, 11.21f, 7.0f, 12.0f)
                curveTo(7.0f, 14.76f, 9.24f, 17.0f, 12.0f, 17.0f)
                curveTo(12.79f, 17.0f, 13.55f, 16.81f, 14.22f, 16.49f)
                lineTo(15.27f, 17.54f)
                curveTo(14.07f, 18.15f, 12.71f, 18.5f, 11.27f, 18.5f)
                curveTo(7.36f, 18.5f, 3.86f, 15.79f, 2.28f, 12.0f)
                curveTo(2.97f, 10.37f, 4.14f, 8.96f, 5.62f, 7.89f)
                close()
                moveTo(11.27f, 9.02f)
                lineTo(14.25f, 12.0f)
                curveTo(14.25f, 10.34f, 12.93f, 9.02f, 11.27f, 9.02f)
                close()
            }
            build()
        }
}
