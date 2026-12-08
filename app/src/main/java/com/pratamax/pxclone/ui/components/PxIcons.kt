package com.pratamax.pxclone.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight inline Material icons replacing material-icons-extended (~7 MB APK savings).
 */
object PxIcons {

    val Apps: ImageVector by lazy {
        icon("PxApps") {
            path(fill = SolidColor(Color.White)) {
                // 3x3 rounded squares
                val coords = listOf(4f, 10f, 16f)
                for (y in coords) {
                    for (x in coords) {
                        moveTo(x, y)
                        lineTo(x + 4f, y)
                        lineTo(x + 4f, y + 4f)
                        lineTo(x, y + 4f)
                        close()
                    }
                }
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        icon("PxChevronRight") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9.5f, 6.5f)
                lineTo(15f, 12f)
                lineTo(9.5f, 17.5f)
            }
        }
    }

    val Remove: ImageVector by lazy {
        icon("PxRemove") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.4f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(6f, 12f)
                lineTo(18f, 12f)
            }
        }
    }

    val CloudUpload: ImageVector by lazy {
        icon("PxCloudUpload") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 16f)
                lineTo(12f, 8f)
                moveTo(8.5f, 11.5f)
                lineTo(12f, 8f)
                lineTo(15.5f, 11.5f)
                moveTo(5f, 17f)
                lineTo(5f, 19f)
                lineTo(19f, 19f)
                lineTo(19f, 17f)
            }
        }
    }

    val CreateNewFolder: ImageVector by lazy {
        icon("PxCreateNewFolder") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 7f)
                lineTo(3f, 18f)
                lineTo(21f, 18f)
                lineTo(21f, 8f)
                lineTo(12f, 8f)
                lineTo(10f, 6f)
                lineTo(4f, 6f)
                close()
                moveTo(12f, 11f)
                lineTo(12f, 15.5f)
                moveTo(9.75f, 13.25f)
                lineTo(14.25f, 13.25f)
            }
        }
    }

    val GridView: ImageVector by lazy {
        icon("PxGridView") {
            path(fill = SolidColor(Color.White)) {
                val boxes = listOf(4f to 4f, 13f to 4f, 4f to 13f, 13f to 13f)
                for ((x, y) in boxes) {
                    moveTo(x, y)
                    lineTo(x + 7f, y)
                    lineTo(x + 7f, y + 7f)
                    lineTo(x, y + 7f)
                    close()
                }
            }
        }
    }

    val ViewAgenda: ImageVector by lazy {
        icon("PxViewAgenda") {
            path(fill = SolidColor(Color.White)) {
                moveTo(4f, 5f); lineTo(20f, 5f); lineTo(20f, 10.5f); lineTo(4f, 10.5f); close()
                moveTo(4f, 13.5f); lineTo(20f, 13.5f); lineTo(20f, 19f); lineTo(4f, 19f); close()
            }
        }
    }

    val StopCircle: ImageVector by lazy {
        icon("PxStopCircle") {
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.EvenOdd
            ) {
                // Outer circle approximated cleanly + inner square cutout
                moveTo(12f, 2f)
                curveTo(17.52f, 2f, 22f, 6.48f, 22f, 12f)
                curveTo(22f, 17.52f, 17.52f, 22f, 12f, 22f)
                curveTo(6.48f, 22f, 2f, 17.52f, 2f, 12f)
                curveTo(2f, 6.48f, 6.48f, 2f, 12f, 2f)
                close()
                moveTo(9f, 9f)
                lineTo(15f, 9f)
                lineTo(15f, 15f)
                lineTo(9f, 15f)
                close()
            }
        }
    }

    val SwapVert: ImageVector by lazy {
        icon("PxSwapVert") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Up arrow on left
                moveTo(8f, 17f)
                lineTo(8f, 7f)
                moveTo(4.75f, 10.25f)
                lineTo(8f, 7f)
                lineTo(11.25f, 10.25f)
                // Down arrow on right
                moveTo(16f, 7f)
                lineTo(16f, 17f)
                moveTo(12.75f, 13.75f)
                lineTo(16f, 17f)
                lineTo(19.25f, 13.75f)
            }
        }
    }

    private inline fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()
}
