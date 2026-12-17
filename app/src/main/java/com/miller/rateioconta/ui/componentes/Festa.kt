package com.miller.rateioconta.ui.componentes

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.miller.rateioconta.ui.theme.Chope
import com.miller.rateioconta.ui.theme.NeonRosa
import com.miller.rateioconta.ui.theme.NeonVerde
import com.miller.rateioconta.ui.theme.Noite
import com.miller.rateioconta.ui.theme.TextoEscuro
import kotlin.math.abs

/** Luz desfocada do fundo: posição e raio relativos ao tamanho da tela. */
private data class Luz(val x: Float, val y: Float, val raio: Float, val cor: Color, val alfa: Float)

private val luzesDoBar = listOf(
    Luz(0.95f, 0.05f, 0.55f, Chope, 0.22f),
    Luz(0.0f, 0.45f, 0.6f, NeonRosa, 0.16f),
    Luz(1.0f, 0.9f, 0.6f, NeonVerde, 0.12f),
    Luz(0.2f, 0.12f, 0.05f, Chope, 0.25f),
    Luz(0.75f, 0.35f, 0.03f, NeonRosa, 0.3f),
    Luz(0.12f, 0.78f, 0.04f, NeonVerde, 0.22f),
    Luz(0.62f, 0.62f, 0.025f, Chope, 0.25f),
    Luz(0.88f, 0.55f, 0.04f, Chope, 0.15f)
)

/** Fundo estático (sem animação) de bar à noite: degradê roxo com luzes desfocadas. */
@Composable
fun FundoFesta(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF1C0F33), Noite, Color(0xFF0B0614))))
                luzesDoBar.forEach { luz ->
                    val centro = Offset(size.width * luz.x, size.height * luz.y)
                    val raio = size.width * luz.raio
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(luz.cor.copy(alpha = luz.alfa), Color.Transparent),
                            center = centro,
                            radius = raio
                        ),
                        radius = raio,
                        center = centro
                    )
                }
            },
        content = content
    )
}

/** Cartão translúcido com borda luminosa na cor de destaque. */
@Composable
fun CartaoFesta(
    modifier: Modifier = Modifier,
    destaque: Color = MaterialTheme.colorScheme.primary,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(listOf(destaque.copy(alpha = 0.8f), destaque.copy(alpha = 0.1f)))
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
    }
}

/** Texto com brilho de letreiro neon. */
@Composable
fun TextoNeon(
    texto: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    cor: Color = MaterialTheme.colorScheme.primary,
    textAlign: TextAlign? = null
) {
    Text(
        text = texto,
        color = cor,
        textAlign = textAlign,
        style = style.copy(shadow = Shadow(color = cor.copy(alpha = 0.75f), blurRadius = 28f)),
        modifier = modifier
    )
}

/** Botão principal com degradê âmbar → rosa. */
@Composable
fun BotaoFesta(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = TextoEscuro),
        contentPadding = PaddingValues(),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(listOf(Chope, NeonRosa)))
        ) {
            Text(texto, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** Ícone dentro de um círculo translúcido na cor de destaque. */
@Composable
fun IconeRedondo(@DrawableRes icone: Int, cor: Color, modifier: Modifier = Modifier, tamanho: Int = 48) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(tamanho.dp)
            .background(cor.copy(alpha = 0.16f), CircleShape)
    ) {
        Icon(
            painter = painterResource(icone),
            contentDescription = null,
            tint = cor,
            modifier = Modifier.size((tamanho / 2).dp)
        )
    }
}

private val coresAvatar = listOf(Chope, NeonRosa, NeonVerde, Color(0xFFB388FF), Color(0xFF7CC4FF))

/** Avatar circular com as iniciais e uma cor estável para cada nome. */
@Composable
fun Avatar(nome: String, modifier: Modifier = Modifier) {
    val cor = coresAvatar[abs(nome.hashCode()) % coresAvatar.size]
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(44.dp)
            .background(Brush.linearGradient(listOf(cor, cor.copy(alpha = 0.55f))), CircleShape)
    ) {
        Text(iniciais(nome), color = TextoEscuro, style = MaterialTheme.typography.titleMedium)
    }
}

internal fun iniciais(nome: String): String {
    val partes = nome.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        partes.isEmpty() -> "?"
        partes.size == 1 -> partes[0].take(1).uppercase()
        else -> (partes.first().take(1) + partes.last().take(1)).uppercase()
    }
}

/** Título de seção com um selo opcional à direita (contagem ou total). */
@Composable
fun TituloSecao(titulo: String, modifier: Modifier = Modifier, selo: String? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f)
        )
        if (selo != null) {
            Text(
                text = selo,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

/** Linha de lista translúcida, usada para pessoas, despesas e valores. */
@Composable
fun LinhaFesta(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        content = content
    )
}

/** Estado vazio ilustrado. */
@Composable
fun EstadoVazio(@DrawableRes icone: Int, texto: String, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp)
    ) {
        IconeRedondo(icone, MaterialTheme.colorScheme.onSurfaceVariant, tamanho = 64)
        Text(
            text = texto,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
