package io.github.yaniel375.hua4gmonnueva.ui.navigation

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Glifos exactos de la vista interactiva viva (artefacto
 * «Rediseño negro cristalino», `ts-spaces/rediseno-negro-cristalino/index.html`),
 * copiados trazo a trazo de sus SVG en línea (viewBox 24×24, trazo
 * 1,8 o 2, extremos y uniones redondeados).
 *
 * Por qué vectores propios y no Material (MD §7): el usuario ordenó
 * los iconos 100 % iguales a la vista, píxel por píxel, y el MD
 * pide replicar los paths SVG de la barra. La familia sigue siendo
 * la misma (trazo fino, Lucide/Material Outlined): solo cambian los
 * glifos que la vista dibuja distinto a Material (la casita, las
 * barras, el engranaje, la llave, el candado con punto, el icono de
 * dispositivos…). El resto de la app sigue con AppIcons (Material
 * Outlined), la misma familia.
 *
 * Los vectores se generaron con un conversor SVG→Compose (en
 * /tmp/svg2compose/conv.py, fuera del repo) a partir de los paths
 * literales del artefacto; el trazo se pinta con el tint del Icon
 * que los usa (el `Color.Black` de aquí es solo el color base que
 * el tint sustituye).
 *
 * Nota: PathBuilder no trae atajos para elipses ni rectángulos
 * redondeados, así que esos trazos se expanden aquí a `arcTo`
 * (dos medios arcos para la elipse, un cuarto de arco por
 * esquina en el rectángulo redondeado), con los mismos números
 * del SVG original.
 */
object ViewIcons {
    /** Casita de la barra inferior (ambas variantes, trazo 2). */
    val BarHome: ImageVector by lazy {
        ImageVector.Builder(
            name = "BarHome", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 11.5f)
                lineTo(12f, 4f)
                lineTo(21f, 11.5f)
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(5.5f, 10.5f)
                verticalLineTo(20f)
                horizontalLineTo(18.5f)
                verticalLineTo(10.5f)
            }
        }.build()
    }

    /** 4 barras ascendentes de la barra inferior (trazo 2). */
    val BarSignal: ImageVector by lazy {
        ImageVector.Builder(
            name = "BarSignal", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 19f)
                verticalLineTo(16f)
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(9.5f, 19f)
                verticalLineTo(13f)
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(14f, 19f)
                verticalLineTo(8f)
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(18.5f, 19f)
                verticalLineTo(4f)
            }
        }.build()
    }

    /** Deslizadores horizontales de Bandas en la barra del grupo Inicio (trazo 2). */
    val BarTune: ImageVector by lazy {
        ImageVector.Builder(
            name = "BarTune", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 8f)
                horizontalLineTo(13f)
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(17f, 8f)
                horizontalLineTo(20f)
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(17.2f, 8f)
                arcTo(2.2f, 2.2f, 0f, false, true, 12.8f, 8f)
                arcTo(2.2f, 2.2f, 0f, false, true, 17.2f, 8f)
                close()
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 16f)
                horizontalLineTo(7f)
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(11f, 16f)
                horizontalLineTo(20f)
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(11.2f, 16f)
                arcTo(2.2f, 2.2f, 0f, false, true, 6.8f, 16f)
                arcTo(2.2f, 2.2f, 0f, false, true, 11.2f, 16f)
                close()
            }
        }.build()
    }

    /** Llave de tuercas diagonal de Red en la barra del grupo Inicio (trazo 1,8). */
    val BarWrench: ImageVector by lazy {
        ImageVector.Builder(
            name = "BarWrench", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(14.7f, 6.3f)
                arcTo(1f, 1f, 0f, false, false, 14.7f, 7.7f)
                lineTo(16.3f, 9.3f)
                arcTo(1f, 1f, 0f, false, false, 17.7f, 9.3f)
                lineTo(21.47f, 5.53f)
                arcTo(6f, 6f, 0f, false, true, 13.53f, 13.47f)
                lineTo(6.62f, 20.38f)
                arcTo(2.12f, 2.12f, 0f, false, true, 3.62f, 17.38f)
                lineTo(10.53f, 10.47f)
                arcTo(6f, 6f, 0f, false, true, 18.47f, 2.53f)
                lineTo(14.71f, 6.29f)
                close()
            }
        }.build()
    }

    /** Engranaje de Menú en la barra del grupo Inicio (trazo 1,8). */
    val BarGear: ImageVector by lazy {
        ImageVector.Builder(
            name = "BarGear", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(15.2f, 12f)
                arcTo(3.2f, 3.2f, 0f, false, true, 8.8f, 12f)
                arcTo(3.2f, 3.2f, 0f, false, true, 15.2f, 12f)
                close()
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(19f, 12f)
                arcTo(7f, 7f, 0f, false, false, 18.86f, 10.6f)
                lineTo(20.86f, 9.05f)
                lineTo(18.86f, 5.59f)
                lineTo(16.5f, 6.54f)
                arcTo(7f, 7f, 0f, false, false, 14.1f, 5.1f)
                lineTo(13.7f, 2.6f)
                horizontalLineTo(10.3f)
                lineTo(9.9f, 5.1f)
                arcTo(7f, 7f, 0f, false, false, 7.5f, 6.54f)
                lineTo(5.14f, 5.59f)
                lineTo(3.14f, 9.05f)
                lineTo(5.14f, 10.6f)
                arcTo(7f, 7f, 0f, false, false, 5.14f, 13.4f)
                lineTo(3.14f, 14.95f)
                lineTo(5.14f, 18.41f)
                lineTo(7.5f, 17.46f)
                arcTo(7f, 7f, 0f, false, false, 9.9f, 18.9f)
                lineTo(10.3f, 21.4f)
                horizontalLineTo(13.7f)
                lineTo(14.1f, 18.9f)
                arcTo(7f, 7f, 0f, false, false, 16.5f, 17.46f)
                lineTo(18.86f, 18.41f)
                lineTo(20.86f, 14.95f)
                lineTo(18.86f, 13.4f)
                curveTo(18.96f, 12.95f, 19f, 12.48f, 19f, 12f)
                close()
            }
        }.build()
    }

    /** Círculo de información de la barra principal (trazo 2). */
    val BarInfo: ImageVector by lazy {
        ImageVector.Builder(
            name = "BarInfo", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(21f, 12f)
                arcTo(9f, 9f, 0f, false, true, 3f, 12f)
                arcTo(9f, 9f, 0f, false, true, 21f, 12f)
                close()
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 11f)
                verticalLineTo(16f)
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 8f)
                horizontalLineTo(12.01f)
            }
        }.build()
    }

    /** Wi-Fi de Red en la barra principal: 3 arcos + punto (trazo 2). */
    val BarWifi: ImageVector by lazy {
        ImageVector.Builder(
            name = "BarWifi", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(2.5f, 9f)
                arcTo(15f, 15f, 0f, false, true, 21.5f, 9f)
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(5.5f, 12.5f)
                arcTo(10.5f, 10.5f, 0f, false, true, 18.5f, 12.5f)
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(8.6f, 16f)
                arcTo(6f, 6f, 0f, false, true, 15.4f, 16f)
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 19.4f)
                horizontalLineTo(12.01f)
            }
        }.build()
    }

    /** Hamburguesa de Menú en la barra principal (trazo 2). */
    val BarMenu: ImageVector by lazy {
        ImageVector.Builder(
            name = "BarMenu", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 7f)
                horizontalLineTo(20f)
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 12f)
                horizontalLineTo(20f)
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 17f)
                horizontalLineTo(20f)
            }
        }.build()
    }

    /** 4 barras ascendentes de las baldosas y del botón Bandas del hero (trazo 1,8; base en 20). */
    val BarsTile: ImageVector by lazy {
        ImageVector.Builder(
            name = "BarsTile", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 20f)
                verticalLineTo(16f)
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(9.7f, 20f)
                verticalLineTo(12f)
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(14.3f, 20f)
                verticalLineTo(7f)
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(19f, 20f)
                verticalLineTo(4f)
            }
        }.build()
    }

    /** Pin de ubicación del botón Celda del hero (trazo 1,8). */
    val Pin: ImageVector by lazy {
        ImageVector.Builder(
            name = "Pin", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 21f)
                curveTo(12f, 21f, 5.5f, 15.8f, 5.5f, 10.5f)
                arcTo(6.5f, 6.5f, 0f, false, true, 18.5f, 10.5f)
                curveTo(18.5f, 15.8f, 12f, 21f, 12f, 21f)
                close()
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(14.4f, 10.3f)
                arcTo(2.4f, 2.4f, 0f, false, true, 9.6f, 10.3f)
                arcTo(2.4f, 2.4f, 0f, false, true, 14.4f, 10.3f)
                close()
            }
        }.build()
    }

    /** Candado con punto de la baldosa del hero y del campo de contraseña (trazo 1,8). */
    val Lock: ImageVector by lazy {
        ImageVector.Builder(
            name = "Lock", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(7.5f, 11f)
                lineTo(16.5f, 11f)
                arcTo(2.5f, 2.5f, 0f, false, true, 19f, 13.5f)
                lineTo(19f, 17.5f)
                arcTo(2.5f, 2.5f, 0f, false, true, 16.5f, 20f)
                lineTo(7.5f, 20f)
                arcTo(2.5f, 2.5f, 0f, false, true, 5f, 17.5f)
                lineTo(5f, 13.5f)
                arcTo(2.5f, 2.5f, 0f, false, true, 7.5f, 11f)
                close()
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(8f, 11f)
                verticalLineTo(7f)
                arcTo(4f, 4f, 0f, false, true, 16f, 7f)
                verticalLineTo(11f)
            }
            path(fill = SolidColor(Color.Black)) {
                moveTo(13.3f, 15.5f)
                arcTo(1.3f, 1.3f, 0f, false, true, 10.7f, 15.5f)
                arcTo(1.3f, 1.3f, 0f, false, true, 13.3f, 15.5f)
                close()
            }
        }.build()
    }

    /** Llave de la fila «Contraseña del router» del Menú (trazo 1,8). */
    val Key: ImageVector by lazy {
        ImageVector.Builder(
            name = "Key", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(11.5f, 16.5f)
                arcTo(4f, 4f, 0f, false, true, 3.5f, 16.5f)
                arcTo(4f, 4f, 0f, false, true, 11.5f, 16.5f)
                close()
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(10.4f, 13.6f)
                lineTo(20f, 4f)
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(15.5f, 8.5f)
                lineTo(19f, 12f)
            }
        }.build()
    }

    /** Círculo tachado del botón Bloquear de dispositivos (trazo 1,8). */
    val Ban: ImageVector by lazy {
        ImageVector.Builder(
            name = "Ban", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(21f, 12f)
                arcTo(9f, 9f, 0f, false, true, 3f, 12f)
                arcTo(9f, 9f, 0f, false, true, 21f, 12f)
                close()
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(5.5f, 5.5f)
                lineTo(18.5f, 18.5f)
            }
        }.build()
    }

    /** Candado abierto del botón Desbloquear de dispositivos (trazo 1,8). */
    val LockOpen: ImageVector by lazy {
        ImageVector.Builder(
            name = "LockOpen", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(7.5f, 11f)
                lineTo(16.5f, 11f)
                arcTo(2.5f, 2.5f, 0f, false, true, 19f, 13.5f)
                lineTo(19f, 17.5f)
                arcTo(2.5f, 2.5f, 0f, false, true, 16.5f, 20f)
                lineTo(7.5f, 20f)
                arcTo(2.5f, 2.5f, 0f, false, true, 5f, 17.5f)
                lineTo(5f, 13.5f)
                arcTo(2.5f, 2.5f, 0f, false, true, 7.5f, 11f)
                close()
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(8f, 11f)
                verticalLineTo(7f)
                arcTo(4f, 4f, 0f, false, true, 15.5f, 5f)
            }
        }.build()
    }

    /** Burbuja de mensaje del icono de SMS de la cabecera de Inicio (trazo 1,8). */
    val MessageCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "MessageCircle", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(21f, 11.5f)
                arcTo(8.38f, 8.38f, 0f, false, true, 20.1f, 15.3f)
                arcTo(8.5f, 8.5f, 0f, false, true, 12.5f, 20f)
                arcTo(8.38f, 8.38f, 0f, false, true, 8.7f, 19.1f)
                lineTo(3f, 21f)
                lineTo(4.9f, 15.3f)
                arcTo(8.38f, 8.38f, 0f, false, true, 4f, 11.5f)
                arcTo(8.5f, 8.5f, 0f, false, true, 8.7f, 3.9f)
                arcTo(8.38f, 8.38f, 0f, false, true, 12.5f, 3f)
                horizontalLineTo(13f)
                arcTo(8.48f, 8.48f, 0f, false, true, 21f, 11f)
                verticalLineTo(11.5f)
                close()
            }
        }.build()
    }

    /** Gráfico circular de la tarjeta Consumo de datos (trazo 1,8). */
    val PieChart: ImageVector by lazy {
        ImageVector.Builder(
            name = "PieChart", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(21f, 12f)
                arcTo(9f, 9f, 0f, true, true, 12f, 3f)
                verticalLineTo(12f)
                close()
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(14.5f, 2.6f)
                arcTo(9f, 9f, 0f, false, true, 21.4f, 9.5f)
                horizontalLineTo(14.5f)
                close()
            }
        }.build()
    }

    /** Monitor + teléfono de la tarjeta Dispositivos conectados (trazo 1,8). */
    val MonitorSmartphone: ImageVector by lazy {
        ImageVector.Builder(
            name = "MonitorSmartphone", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 5.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 4.5f, 4f)
                horizontalLineTo(15.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 17f, 5.5f)
                verticalLineTo(12.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 15.5f, 14f)
                horizontalLineTo(4.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 3f, 12.5f)
                close()
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(7f, 18f)
                horizontalLineTo(13f)
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(10f, 14f)
                verticalLineTo(18f)
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(17f, 10f)
                lineTo(20f, 10f)
                arcTo(1.5f, 1.5f, 0f, false, true, 21.5f, 11.5f)
                lineTo(21.5f, 18.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 20f, 20f)
                lineTo(17f, 20f)
                arcTo(1.5f, 1.5f, 0f, false, true, 15.5f, 18.5f)
                lineTo(15.5f, 11.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 17f, 10f)
                close()
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(18.5f, 17.5f)
                horizontalLineTo(18.51f)
            }
        }.build()
    }

    /** Teléfono de la fila de dispositivo (trazo 1,8). */
    val Phone: ImageVector by lazy {
        ImageVector.Builder(
            name = "Phone", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(9.5f, 2.5f)
                lineTo(14.5f, 2.5f)
                arcTo(2.5f, 2.5f, 0f, false, true, 17f, 5f)
                lineTo(17f, 19f)
                arcTo(2.5f, 2.5f, 0f, false, true, 14.5f, 21.5f)
                lineTo(9.5f, 21.5f)
                arcTo(2.5f, 2.5f, 0f, false, true, 7f, 19f)
                lineTo(7f, 5f)
                arcTo(2.5f, 2.5f, 0f, false, true, 9.5f, 2.5f)
                close()
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(11f, 18.5f)
                horizontalLineTo(13f)
            }
        }.build()
    }

    /** Portátil de la fila de dispositivo (trazo 1,8). */
    val Laptop: ImageVector by lazy {
        ImageVector.Builder(
            name = "Laptop", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(5.5f, 4.5f)
                lineTo(18.5f, 4.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 20f, 6f)
                lineTo(20f, 14f)
                arcTo(1.5f, 1.5f, 0f, false, true, 18.5f, 15.5f)
                lineTo(5.5f, 15.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 4f, 14f)
                lineTo(4f, 6f)
                arcTo(1.5f, 1.5f, 0f, false, true, 5.5f, 4.5f)
                close()
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(2.5f, 19.5f)
                horizontalLineTo(21.5f)
            }
        }.build()
    }

    /** Televisor de la fila de dispositivo (trazo 1,8). */
    val Tv: ImageVector by lazy {
        ImageVector.Builder(
            name = "Tv", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 6f)
                lineTo(19f, 6f)
                arcTo(2f, 2f, 0f, false, true, 21f, 8f)
                lineTo(21f, 16f)
                arcTo(2f, 2f, 0f, false, true, 19f, 18f)
                lineTo(5f, 18f)
                arcTo(2f, 2f, 0f, false, true, 3f, 16f)
                lineTo(3f, 8f)
                arcTo(2f, 2f, 0f, false, true, 5f, 6f)
                close()
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(8f, 2.5f)
                lineTo(12f, 6f)
                lineTo(16f, 2.5f)
            }
        }.build()
    }

    /** Tableta de la fila de dispositivo (trazo 1,8). */
    val Tablet: ImageVector by lazy {
        ImageVector.Builder(
            name = "Tablet", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(7.5f, 2.5f)
                lineTo(16.5f, 2.5f)
                arcTo(2.5f, 2.5f, 0f, false, true, 19f, 5f)
                lineTo(19f, 19f)
                arcTo(2.5f, 2.5f, 0f, false, true, 16.5f, 21.5f)
                lineTo(7.5f, 21.5f)
                arcTo(2.5f, 2.5f, 0f, false, true, 5f, 19f)
                lineTo(5f, 5f)
                arcTo(2.5f, 2.5f, 0f, false, true, 7.5f, 2.5f)
                close()
            }
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(11f, 18.5f)
                horizontalLineTo(13f)
            }
        }.build()
    }

    /** Lista de selección de la bandeja SMS (botón «Seleccionar mensajes», trazo 2). */
    val Checklist: ImageVector by lazy {
        ImageVector.Builder(
            name = "Checklist", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 7f)
                lineTo(5f, 9f)
                lineTo(9f, 5f)
                moveTo(3f, 17f)
                lineTo(5f, 19f)
                lineTo(9f, 15f)
                moveTo(13f, 6f)
                horizontalLineTo(21f)
                moveTo(13f, 12f)
                horizontalLineTo(21f)
                moveTo(13f, 18f)
                horizontalLineTo(21f)
            }
        }.build()
    }

    /** Flecha de respuesta de la hoja del mensaje SMS (trazo 1,8). */
    val Reply: ImageVector by lazy {
        ImageVector.Builder(
            name = "Reply", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(9f, 17f)
                lineTo(4f, 12f)
                lineTo(9f, 7f)
                moveTo(4f, 12f)
                horizontalLineTo(13.5f)
                arcTo(6.5f, 6.5f, 0f, false, true, 20f, 18.5f)
                verticalLineTo(20f)
            }
        }.build()
    }

    /** Flecha de descarga de Velocidades (trazo 2, SVG exacto de la vista). */
    val Download: ImageVector by lazy {
        ImageVector.Builder(
            name = "Download", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3f)
                verticalLineTo(15f)
                moveTo(6.5f, 9.5f)
                lineTo(12f, 15f)
                lineTo(17.5f, 9.5f)
                moveTo(4f, 20.5f)
                horizontalLineTo(20f)
            }
        }.build()
    }

    /** Flecha de subida de Velocidades (trazo 2, SVG exacto de la vista). */
    val Upload: ImageVector by lazy {
        ImageVector.Builder(
            name = "Upload", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 15f)
                verticalLineTo(3f)
                moveTo(6.5f, 8.5f)
                lineTo(12f, 3f)
                lineTo(17.5f, 8.5f)
                moveTo(4f, 20.5f)
                horizontalLineTo(20f)
            }
        }.build()
    }

    /** Radar del escáner (trazo 2, SVG exacto de la vista: 3 arcos + punto). */
    val ScanRadar: ImageVector by lazy {
        ImageVector.Builder(
            name = "ScanRadar", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(2.5f, 9f)
                arcTo(15f, 15f, 0f, false, true, 21.5f, 9f)
                moveTo(5.5f, 12.5f)
                arcTo(10.5f, 10.5f, 0f, false, true, 18.5f, 12.5f)
                moveTo(8.6f, 16f)
                arcTo(6f, 6f, 0f, false, true, 15.4f, 16f)
                moveTo(12f, 19.4f)
                horizontalLineTo(12.01f)
            }
        }.build()
    }

    /** Baldosa de cabecera de Conexión: arcos Wi-Fi + caja de router con puntos (trazo 1,8; HTML :1613-1615). */
    val ConnectionTile: ImageVector by lazy {
        ImageVector.Builder(
            name = "ConnectionTile", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(5.8f, 6.6f)
                arcTo(9.5f, 9.5f, 0f, false, true, 18.2f, 6.6f)
                moveTo(8.6f, 9.7f)
                arcTo(5.4f, 5.4f, 0f, false, true, 15.4f, 9.7f)
                moveTo(12f, 13.2f)
                horizontalLineTo(12.01f)
                moveTo(4f, 17.5f)
                arcTo(2f, 2f, 0f, false, true, 6f, 15.5f)
                lineTo(18f, 15.5f)
                arcTo(2f, 2f, 0f, false, true, 20f, 17.5f)
                lineTo(20f, 19f)
                arcTo(2f, 2f, 0f, false, true, 18f, 21f)
                lineTo(6f, 21f)
                arcTo(2f, 2f, 0f, false, true, 4f, 19f)
                lineTo(4f, 17.5f)
                close()
                moveTo(7.5f, 18.3f)
                horizontalLineTo(7.51f)
                moveTo(11f, 18.3f)
                horizontalLineTo(11.01f)
            }
        }.build()
    }

    /** Lupa de la fila Escáner del Menú (trazo 2; HTML :1571). */
    val Search: ImageVector by lazy {
        ImageVector.Builder(
            name = "Search", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(18f, 11f)
                arcTo(7f, 7f, 0f, false, true, 4f, 11f)
                arcTo(7f, 7f, 0f, false, true, 18f, 11f)
                close()
                moveTo(21f, 21f)
                lineTo(16.7f, 16.7f)
            }
        }.build()
    }

    /** Semicírculo de contraste de la fila Tema del Menú (trazo 2; HTML :1576). */
    val ThemeContrast: ImageVector by lazy {
        ImageVector.Builder(
            name = "ThemeContrast", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(21f, 12f)
                arcTo(9f, 9f, 0f, false, true, 3f, 12f)
                arcTo(9f, 9f, 0f, false, true, 21f, 12f)
                close()
                moveTo(12f, 3f)
                arcTo(4.5f, 4.5f, 0f, false, false, 12f, 12f)
                arcTo(4.5f, 4.5f, 0f, false, true, 12f, 21f)
            }
        }.build()
    }

    /** Pulso/actividad en rectángulo redondeado de la fila Modo demo del Menú (trazo 2; HTML :1581). */
    val ActivityPulse: ImageVector by lazy {
        ImageVector.Builder(
            name = "ActivityPulse", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 9f)
                arcTo(4f, 4f, 0f, false, true, 7f, 5f)
                lineTo(17f, 5f)
                arcTo(4f, 4f, 0f, false, true, 21f, 9f)
                lineTo(21f, 15f)
                arcTo(4f, 4f, 0f, false, true, 17f, 19f)
                lineTo(7f, 19f)
                arcTo(4f, 4f, 0f, false, true, 3f, 15f)
                lineTo(3f, 9f)
                close()
                moveTo(7f, 12f)
                lineTo(11f, 12f)
                lineTo(12.5f, 9f)
                lineTo(14.5f, 14f)
                lineTo(16f, 12f)
                lineTo(17f, 12f)
            }
        }.build()
    }

    /** Feather refresh-cw del botón Actualizar de Inicio (trazo 2; HTML :1180). */
    val RefreshCw: ImageVector by lazy {
        ImageVector.Builder(
            name = "RefreshCw", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(21f, 12f)
                arcTo(9f, 9f, 0f, true, true, 18.36f, 5.64f)
                moveTo(21f, 3f)
                lineTo(21f, 9f)
                lineTo(15f, 9f)
            }
        }.build()
    }

    /** Antena Interna: flecha abajo hacia una bandeja (trazo 1,8; HTML :1527, data-ant="int"). */
    val AntennaInternal: ImageVector by lazy {
        ImageVector.Builder(
            name = "AntennaInternal", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3f)
                verticalLineTo(13f)
                moveTo(8f, 9.5f)
                lineTo(12f, 13.5f)
                lineTo(16f, 9.5f)
                moveTo(4f, 17f)
                verticalLineTo(18.5f)
                arcTo(2.5f, 2.5f, 0f, false, false, 6.5f, 21f)
                lineTo(17.5f, 21f)
                arcTo(2.5f, 2.5f, 0f, false, false, 20f, 18.5f)
                verticalLineTo(17f)
            }
        }.build()
    }

    /** Antena Externa: flecha arriba desde una bandeja (trazo 1,8; HTML :1528, data-ant="ext"). */
    val AntennaExternal: ImageVector by lazy {
        ImageVector.Builder(
            name = "AntennaExternal", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 14f)
                verticalLineTo(3f)
                moveTo(7.5f, 7.5f)
                lineTo(12f, 3f)
                lineTo(16.5f, 7.5f)
                moveTo(4f, 17f)
                verticalLineTo(18.5f)
                arcTo(2.5f, 2.5f, 0f, false, false, 6.5f, 21f)
                lineTo(17.5f, 21f)
                arcTo(2.5f, 2.5f, 0f, false, false, 20f, 18.5f)
                verticalLineTo(17f)
            }
        }.build()
    }

    /** Antena Mixta: flechas verticales de intercambio (trazo 1,8; HTML :1529, data-ant="mix"). */
    val AntennaMixed: ImageVector by lazy {
        ImageVector.Builder(
            name = "AntennaMixed", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(21f, 16f)
                lineTo(17f, 20f)
                lineTo(13f, 16f)
                moveTo(17f, 20f)
                verticalLineTo(4f)
                moveTo(3f, 8f)
                lineTo(7f, 4f)
                lineTo(11f, 8f)
                moveTo(7f, 4f)
                verticalLineTo(20f)
            }
        }.build()
    }

    /**
     * Ojo + pupila del botón Mostrar/Ocultar del campo de contraseña
     * (trazo 1,8; HTML :1647). Las curvas `S` del SVG se expanden a
     * `curveTo` con el punto de control reflejado (el primer `S` tras
     * `M` usa como control el propio punto inicial).
     */
    val Eye: ImageVector by lazy {
        ImageVector.Builder(
            name = "Eye", defaultWidth = 24.dp, defaultHeight = 24.dp,
            viewportWidth = 24f, viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Transparent), stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round) {
                moveTo(2.5f, 12f)
                curveTo(2.5f, 12f, 6f, 5.5f, 12f, 5.5f)
                curveTo(18f, 5.5f, 21.5f, 12f, 21.5f, 12f)
                curveTo(21.5f, 12f, 18f, 18.5f, 12f, 18.5f)
                curveTo(6f, 18.5f, 2.5f, 12f, 2.5f, 12f)
                close()
                moveTo(15f, 12f)
                arcTo(3f, 3f, 0f, false, true, 9f, 12f)
                arcTo(3f, 3f, 0f, false, true, 15f, 12f)
                close()
            }
        }.build()
    }
}
