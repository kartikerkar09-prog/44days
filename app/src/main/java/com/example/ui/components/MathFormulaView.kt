package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PlusJakartaSansFontFamily

/**
 * Structured Math AST rendered natively in Jetpack Compose:
 * True stacked fractions, clean integral signs with upper/lower limits,
 * crisp square-root radical overbars, matrices with brackets, summations,
 * superscripts, and subscripts — zero raw inline slashes and 100% offline.
 */
sealed interface MathExpr {
    data class Sym(val text: String, val italic: Boolean = false, val bold: Boolean = false) : MathExpr
    data class Row(val items: List<MathExpr>) : MathExpr
    data class Frac(val num: MathExpr, val den: MathExpr) : MathExpr
    data class Pow(val base: MathExpr, val exp: MathExpr) : MathExpr
    data class Sub(val base: MathExpr, val sub: MathExpr) : MathExpr
    data class SubSup(val base: MathExpr, val sub: MathExpr, val sup: MathExpr) : MathExpr
    data class Sqrt(val inner: MathExpr) : MathExpr
    data class Integral(val lower: MathExpr? = null, val upper: MathExpr? = null) : MathExpr
    data class Sum(val lower: MathExpr? = null, val upper: MathExpr? = null) : MathExpr
    data class Lim(val target: MathExpr) : MathExpr
    data class Brackets(val inner: MathExpr, val open: String = "(", val close: String = ")") : MathExpr
    data class Matrix(val rows: List<List<MathExpr>>, val isDeterminant: Boolean = false) : MathExpr
    data class Stack(val lines: List<MathExpr>) : MathExpr
}

// Concise DSL helpers for readable formula definitions
fun mSym(text: String, italic: Boolean = false, bold: Boolean = false) = MathExpr.Sym(text, italic, bold)
fun mRow(vararg items: MathExpr) = MathExpr.Row(items.toList())
fun mFrac(num: MathExpr, den: MathExpr) = MathExpr.Frac(num, den)
fun mPow(base: MathExpr, exp: MathExpr) = MathExpr.Pow(base, exp)
fun mSub(base: MathExpr, sub: MathExpr) = MathExpr.Sub(base, sub)
fun mSubSup(base: MathExpr, sub: MathExpr, sup: MathExpr) = MathExpr.SubSup(base, sub, sup)
fun mSqrt(inner: MathExpr) = MathExpr.Sqrt(inner)
fun mInt(lower: MathExpr? = null, upper: MathExpr? = null) = MathExpr.Integral(lower, upper)
fun mSum(lower: MathExpr? = null, upper: MathExpr? = null) = MathExpr.Sum(lower, upper)
fun mLim(target: MathExpr) = MathExpr.Lim(target)
fun mParen(inner: MathExpr) = MathExpr.Brackets(inner, "(", ")")
fun mBrack(inner: MathExpr) = MathExpr.Brackets(inner, "[", "]")
fun mStack(vararg lines: MathExpr) = MathExpr.Stack(lines.toList())
fun mMatrix(rows: List<List<MathExpr>>, isDet: Boolean = false) = MathExpr.Matrix(rows, isDet)

@Composable
fun MathFormulaView(
    expr: MathExpr,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
    fontSize: TextUnit = 18.sp
) {
    RenderMath(expr = expr, color = color, fontSize = fontSize, modifier = modifier)
}

@Composable
private fun RenderMath(
    expr: MathExpr,
    color: Color,
    fontSize: TextUnit,
    modifier: Modifier = Modifier
) {
    val subSize = (fontSize.value * 0.72f).coerceAtLeast(10f).sp
    val smallFracSize = (fontSize.value * 0.86f).coerceAtLeast(12f).sp

    when (expr) {
        is MathExpr.Sym -> {
            Text(
                text = expr.text,
                color = color,
                fontSize = fontSize,
                fontFamily = PlusJakartaSansFontFamily,
                fontStyle = if (expr.italic) FontStyle.Italic else FontStyle.Normal,
                fontWeight = if (expr.bold) FontWeight.Bold else FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = modifier
            )
        }

        is MathExpr.Row -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = modifier
            ) {
                expr.items.forEach { child ->
                    RenderMath(child, color = color, fontSize = fontSize)
                }
            }
        }

        is MathExpr.Stack -> {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = modifier
            ) {
                expr.lines.forEach { line ->
                    RenderMath(line, color = color, fontSize = fontSize)
                }
            }
        }

        is MathExpr.Frac -> {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = modifier.width(IntrinsicSize.Max)
            ) {
                Box(modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp), contentAlignment = Alignment.Center) {
                    RenderMath(expr.num, color = color, fontSize = smallFracSize)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(min = 24.dp)
                        .height(1.5.dp)
                        .background(color.copy(alpha = 0.9f))
                )
                Box(modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp), contentAlignment = Alignment.Center) {
                    RenderMath(expr.den, color = color, fontSize = smallFracSize)
                }
            }
        }

        is MathExpr.Pow -> {
            Row(verticalAlignment = Alignment.Top, modifier = modifier) {
                Box(modifier = Modifier.padding(top = 3.dp)) {
                    RenderMath(expr.base, color = color, fontSize = fontSize)
                }
                Box(modifier = Modifier.padding(start = 1.dp)) {
                    RenderMath(expr.exp, color = color, fontSize = subSize)
                }
            }
        }

        is MathExpr.Sub -> {
            Row(verticalAlignment = Alignment.Bottom, modifier = modifier) {
                Box(modifier = Modifier.padding(bottom = 2.dp)) {
                    RenderMath(expr.base, color = color, fontSize = fontSize)
                }
                Box(modifier = Modifier.padding(start = 1.dp)) {
                    RenderMath(expr.sub, color = color, fontSize = subSize)
                }
            }
        }

        is MathExpr.SubSup -> {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
                RenderMath(expr.base, color = color, fontSize = fontSize)
                Column(
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                    modifier = Modifier.padding(start = 1.dp)
                ) {
                    RenderMath(expr.sup, color = color, fontSize = subSize)
                    RenderMath(expr.sub, color = color, fontSize = subSize)
                }
            }
        }

        is MathExpr.Sqrt -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = modifier.height(IntrinsicSize.Min)
            ) {
                Canvas(
                    modifier = Modifier
                        .width(12.dp)
                        .fillMaxHeight()
                        .padding(top = 2.dp, bottom = 2.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val path = Path().apply {
                        moveTo(0f, h * 0.58f)
                        lineTo(w * 0.28f, h * 0.50f)
                        lineTo(w * 0.55f, h * 0.94f)
                        lineTo(w, 0f)
                    }
                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
                Column(modifier = Modifier.width(IntrinsicSize.Max)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp)
                            .height(1.6.dp)
                            .background(color)
                    )
                    Box(modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)) {
                        RenderMath(expr.inner, color = color, fontSize = fontSize)
                    }
                }
            }
        }

        is MathExpr.Integral -> {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
                Text(
                    text = "∫",
                    color = color,
                    fontSize = (fontSize.value * 1.75f).sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.padding(end = 1.dp)
                )
                if (expr.upper != null || expr.lower != null) {
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(end = 3.dp)
                    ) {
                        if (expr.upper != null) {
                            RenderMath(expr.upper, color = color, fontSize = (fontSize.value * 0.62f).coerceAtLeast(9f).sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        if (expr.lower != null) {
                            RenderMath(expr.lower, color = color, fontSize = (fontSize.value * 0.62f).coerceAtLeast(9f).sp)
                        }
                    }
                }
            }
        }

        is MathExpr.Sum -> {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = modifier.padding(horizontal = 2.dp)
            ) {
                if (expr.upper != null) {
                    RenderMath(expr.upper, color = color, fontSize = (fontSize.value * 0.62f).coerceAtLeast(9f).sp)
                }
                Text(
                    text = "∑",
                    color = color,
                    fontSize = (fontSize.value * 1.35f).sp,
                    fontWeight = FontWeight.Medium
                )
                if (expr.lower != null) {
                    RenderMath(expr.lower, color = color, fontSize = (fontSize.value * 0.62f).coerceAtLeast(9f).sp)
                }
            }
        }

        is MathExpr.Lim -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier.padding(horizontal = 2.dp)) {
                Text(
                    text = "lim",
                    color = color,
                    fontSize = smallFracSize,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = PlusJakartaSansFontFamily
                )
                RenderMath(expr.target, color = color, fontSize = (fontSize.value * 0.62f).coerceAtLeast(9f).sp)
            }
        }

        is MathExpr.Brackets -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = modifier.height(IntrinsicSize.Min)
            ) {
                BracketEdge(open = expr.open, color = color)
                Box(modifier = Modifier.padding(horizontal = 2.dp)) {
                    RenderMath(expr.inner, color = color, fontSize = fontSize)
                }
                BracketEdge(open = expr.close, color = color)
            }
        }

        is MathExpr.Matrix -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = modifier.height(IntrinsicSize.Min)
            ) {
                BracketEdge(open = if (expr.isDeterminant) "|" else "[", color = color)
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    expr.rows.forEach { rowCells ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            rowCells.forEach { cell ->
                                RenderMath(cell, color = color, fontSize = smallFracSize)
                            }
                        }
                    }
                }
                BracketEdge(open = if (expr.isDeterminant) "|" else "]", color = color)
            }
        }
    }
}

@Composable
private fun BracketEdge(open: String, color: Color) {
    Canvas(
        modifier = Modifier
            .width(7.dp)
            .fillMaxHeight()
            .padding(vertical = 2.dp)
    ) {
        val w = size.width
        val h = size.height
        val stroke = 1.6.dp.toPx()
        when (open) {
            "|" -> drawLine(color, Offset(w / 2f, 0f), Offset(w / 2f, h), strokeWidth = stroke)
            "[" -> {
                val p = Path().apply {
                    moveTo(w, 0f); lineTo(1.5f, 0f); lineTo(1.5f, h); lineTo(w, h)
                }
                drawPath(p, color, style = Stroke(width = stroke))
            }
            "]" -> {
                val p = Path().apply {
                    moveTo(0f, 0f); lineTo(w - 1.5f, 0f); lineTo(w - 1.5f, h); lineTo(0f, h)
                }
                drawPath(p, color, style = Stroke(width = stroke))
            }
            "(" -> {
                val p = Path().apply {
                    moveTo(w, 0f)
                    quadraticTo(0f, h / 2f, w, h)
                }
                drawPath(p, color, style = Stroke(width = stroke, cap = StrokeCap.Round))
            }
            ")" -> {
                val p = Path().apply {
                    moveTo(0f, 0f)
                    quadraticTo(w, h / 2f, 0f, h)
                }
                drawPath(p, color, style = Stroke(width = stroke, cap = StrokeCap.Round))
            }
        }
    }
}
