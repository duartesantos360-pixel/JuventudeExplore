package pt.ipvc.juventudeexplore.ui.screens.passaporte

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pt.ipvc.juventudeexplore.data.DadosExemplo
import pt.ipvc.juventudeexplore.ui.components.Cabecalho
import pt.ipvc.juventudeexplore.ui.theme.Azul
import pt.ipvc.juventudeexplore.ui.theme.AzulClaro
import pt.ipvc.juventudeexplore.ui.theme.Branco
import pt.ipvc.juventudeexplore.ui.theme.Cinzento
import pt.ipvc.juventudeexplore.ui.theme.JuventudeExploreTheme
import pt.ipvc.juventudeexplore.ui.theme.Laranja
import pt.ipvc.juventudeexplore.ui.theme.TextoEscuro
import pt.ipvc.juventudeexplore.ui.viewmodel.RoteiroNoPassaporte

/**
 * Extra: o passaporte dos roteiros a pé.
 * Cada ponto visitado (geofencing ou a menos de 30 m no Roteiro a pé) ganha um carimbo.
 */
@Composable
fun PassaporteScreen(
    roteiros: List<RoteiroNoPassaporte>,
    carimbos: Int,
    pontos: Int,
    onAbrirRoteiro: (Int) -> Unit,
    onVoltar: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Cabecalho("O meu passaporte", onVoltar) }

        // Resumo: quantos carimbos de quantos pontos
        item {
            Column(
                Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .background(Azul)
                    .padding(16.dp)
            ) {
                Text("$carimbos de $pontos carimbos", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "Visita os pontos dos roteiros a pé para ganhares carimbos.",
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        items(roteiros, key = { it.roteiro.id }) { item ->
            CartaoRoteiroPassaporte(item, onClick = { onAbrirRoteiro(item.roteiro.id) })
        }
    }
}

@Composable
private fun CartaoRoteiroPassaporte(item: RoteiroNoPassaporte, onClick: () -> Unit) {
    Column(
        Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .background(Branco)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(item.roteiro.nome, fontWeight = FontWeight.Bold, color = TextoEscuro)
                Text(item.roteiro.cidade, style = MaterialTheme.typography.bodySmall, color = Cinzento)
            }
            Text(
                if (item.completo) "Completo!" else "${item.total}/${item.carimbados.size}",
                color = if (item.completo) Laranja else Azul,
                fontWeight = FontWeight.Bold
            )
        }
        // Um carimbo por ponto: laranja com visto se ja foi visitado
        item.roteiro.pontos.forEachIndexed { i, ponto ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Carimbo(item.carimbados[i])
                Spacer(Modifier.width(10.dp))
                Text(
                    ponto.nome,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (item.carimbados[i]) TextoEscuro else Cinzento
                )
            }
        }
    }
}

@Composable
private fun Carimbo(ganho: Boolean) {
    Box(
        Modifier
            .size(30.dp)
            .background(if (ganho) Laranja else AzulClaro, CircleShape)
            .border(2.dp, if (ganho) Laranja else Cinzento, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (ganho) {
            Icon(Icons.Filled.Check, contentDescription = "Carimbado", tint = Color.White, modifier = Modifier.size(18.dp))
        }
    }
}

@Preview(name = "Passaporte", showSystemUi = true)
@Composable
private fun PassaportePreview() {
    val roteiros = DadosExemplo.roteiros.mapIndexed { i, r ->
        RoteiroNoPassaporte(r, r.pontos.indices.map { p -> i == 0 || (i == 1 && p == 0) })
    }
    JuventudeExploreTheme(escuro = false) {
        PassaporteScreen(
            roteiros = roteiros,
            carimbos = roteiros.sumOf { it.total },
            pontos = roteiros.sumOf { it.carimbados.size },
            onAbrirRoteiro = {},
            onVoltar = {}
        )
    }
}
