package pt.ipvc.juventudeexplore.ui.screens.reservas

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pt.ipvc.juventudeexplore.R
import pt.ipvc.juventudeexplore.data.DadosExemplo
import pt.ipvc.juventudeexplore.data.local.ReservaEntidade
import pt.ipvc.juventudeexplore.data.local.codigo
import pt.ipvc.juventudeexplore.data.model.TipoQuarto
import pt.ipvc.juventudeexplore.ui.components.BotaoAmarelo
import pt.ipvc.juventudeexplore.ui.components.Cabecalho
import pt.ipvc.juventudeexplore.ui.components.Etiqueta
import pt.ipvc.juventudeexplore.ui.components.EtiquetaTriangulo
import pt.ipvc.juventudeexplore.ui.components.TituloSecao
import pt.ipvc.juventudeexplore.ui.theme.Azul
import pt.ipvc.juventudeexplore.ui.theme.Branco
import pt.ipvc.juventudeexplore.ui.theme.Cinzento
import pt.ipvc.juventudeexplore.ui.theme.JuventudeExploreTheme
import pt.ipvc.juventudeexplore.ui.theme.TextoEscuro
import pt.ipvc.juventudeexplore.ui.viewmodel.ReservaComPousada
import pt.ipvc.juventudeexplore.util.formatarPreco

/**
 * As minhas reservas.
 * CP4: mostra as reservas guardadas no Room (vem do ReservasViewModel) e deixa cancelar.
 */
@Composable
fun ReservasScreen(
    reservas: List<ReservaComPousada>,
    onAbrirPousada: (Int) -> Unit,
    onCancelar: (Long) -> Unit,
    onExplorar: () -> Unit
) {
    // Reserva que se esta a cancelar (para a pergunta "Tens a certeza?")
    var aCancelar by rememberSaveable { mutableStateOf<Long?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Cabecalho(stringResource(R.string.ress_titulo))
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TituloSecao(stringResource(R.string.ress_proximas))
            if (reservas.isEmpty()) {
                Text(
                    "Ainda não tens reservas. Ficam guardadas neste telemóvel, mesmo sem internet.",
                    color = Cinzento,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            reservas.forEach { item ->
                CartaoReserva(
                    item = item,
                    onAbrir = { onAbrirPousada(item.reserva.pousadaId) },
                    onCancelar = { aCancelar = item.reserva.id }
                )
            }
            Text(
                stringResource(R.string.ress_mais),
                color = Cinzento,
                style = MaterialTheme.typography.bodyMedium
            )
            BotaoAmarelo(stringResource(R.string.ress_explorar), onClick = onExplorar, modifier = Modifier.fillMaxWidth())
        }
    }

    // Pergunta antes de apagar a reserva do Room
    val id = aCancelar
    if (id != null) {
        AlertDialog(
            onDismissRequest = { aCancelar = null },
            title = { Text("Cancelar reserva?") },
            text = { Text("A reserva é apagada deste telemóvel.") },
            confirmButton = {
                TextButton(onClick = {
                    onCancelar(id)
                    aCancelar = null
                }) { Text("Cancelar reserva") }
            },
            dismissButton = {
                TextButton(onClick = { aCancelar = null }) { Text("Manter") }
            }
        )
    }
}

@Composable
private fun CartaoReserva(item: ReservaComPousada, onAbrir: () -> Unit, onCancelar: () -> Unit) {
    val reserva = item.reserva
    val tipo = TipoQuarto.valueOf(reserva.tipoQuarto)
    Column(
        Modifier
            .fillMaxWidth()
            .background(Branco)
            .clickable(onClick = onAbrir)
    ) {
        Column(Modifier.padding(16.dp)) {
            EtiquetaTriangulo(stringResource(R.string.ress_reserva_codigo, reserva.codigo))
            Text(
                item.pousada?.nome ?: "Pousada ${reserva.pousadaId}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextoEscuro
            )
            Text("${reserva.entrada} → ${reserva.saida}", color = TextoEscuro)
            Text(
                stringResource(R.string.res_detalhe, stringResource(tipo.titulo)),
                style = MaterialTheme.typography.bodySmall,
                color = Cinzento
            )
            Text(stringResource(R.string.ress_em_nome, reserva.nome), style = MaterialTheme.typography.bodySmall, color = Cinzento)
            Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Etiqueta(stringResource(R.string.res_pagar_pousada))
            }
        }
        Row(Modifier.background(Azul), verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.res_total, formatarPreco(reserva.total)),
                color = Color.White,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
            TextButton(onClick = onCancelar) {
                Text("Cancelar", color = Color.White)
            }
        }
    }
}

@Preview(name = "Reservas", showSystemUi = true)
@Composable
private fun ReservasPreview() {
    JuventudeExploreTheme(escuro = false) {
        ReservasScreen(
            reservas = listOf(
                ReservaComPousada(
                    ReservaEntidade(
                        id = 1, pousadaId = 30, tipoQuarto = "DORMITORIO", nome = "Miguel",
                        email = "miguel@exemplo.pt", entrada = "18/12/2026", saida = "20/12/2026",
                        noites = 2, total = 36.0
                    ),
                    DadosExemplo.pousada(30)
                )
            ),
            onAbrirPousada = {}, onCancelar = {}, onExplorar = {}
        )
    }
}

@Preview(name = "Reservas (vazio)", showSystemUi = true)
@Composable
private fun ReservasVazioPreview() {
    JuventudeExploreTheme(escuro = false) {
        ReservasScreen(reservas = emptyList(), onAbrirPousada = {}, onCancelar = {}, onExplorar = {})
    }
}
