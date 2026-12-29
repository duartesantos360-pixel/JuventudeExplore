package pt.ipvc.juventudeexplore.ui.screens.roteiros

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.osmdroid.util.GeoPoint
import pt.ipvc.juventudeexplore.R
import pt.ipvc.juventudeexplore.data.DadosExemplo
import pt.ipvc.juventudeexplore.data.model.Pousada
import pt.ipvc.juventudeexplore.data.model.Roteiro
import pt.ipvc.juventudeexplore.ui.components.BotaoAmarelo
import pt.ipvc.juventudeexplore.ui.components.BotaoVoltar
import pt.ipvc.juventudeexplore.ui.components.Cabecalho
import pt.ipvc.juventudeexplore.ui.components.CaixaBranca
import pt.ipvc.juventudeexplore.ui.components.CirculoNumero
import pt.ipvc.juventudeexplore.ui.components.EstiloMarcador
import pt.ipvc.juventudeexplore.ui.components.EtiquetaTriangulo
import pt.ipvc.juventudeexplore.ui.components.MapaOsm
import pt.ipvc.juventudeexplore.ui.components.MarcadorMapa
import pt.ipvc.juventudeexplore.ui.components.TituloDestaque
import pt.ipvc.juventudeexplore.ui.theme.Azul
import pt.ipvc.juventudeexplore.ui.theme.AzulClaro
import pt.ipvc.juventudeexplore.ui.theme.Cinzento
import pt.ipvc.juventudeexplore.ui.theme.JuventudeExploreTheme
import pt.ipvc.juventudeexplore.ui.theme.Laranja
import pt.ipvc.juventudeexplore.ui.theme.Linha
import pt.ipvc.juventudeexplore.ui.theme.TextoEscuro
import pt.ipvc.juventudeexplore.ui.theme.Unbounded
import pt.ipvc.juventudeexplore.util.abrirRoteiroNoMapa
import pt.ipvc.juventudeexplore.util.formatarKm
import kotlin.math.roundToInt

// CP4: o roteiro, a pousada e a bussola vem do RoteiroViewModel
@Composable
fun RoteiroDetalheScreen(
    roteiro: Roteiro?,
    pousada: Pousada?,
    paragem: Int,
    anguloSeta: Float?,
    distanciaKm: Double?,
    temBussola: Boolean,
    temPosicao: Boolean,
    onEscolherParagem: (Int) -> Unit,
    onUsarLocalizacao: () -> Unit,
    onVoltar: () -> Unit,
    // Extra (passaporte): "Ganhaste o carimbo: ..." (null = nada)
    carimboGanho: String? = null
) {
    val context = LocalContext.current

    if (roteiro == null || pousada == null) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Cabecalho(stringResource(R.string.rotd_roteiro), onVoltar)
            Text(stringResource(R.string.rotd_nao_encontrado), modifier = Modifier.padding(20.dp))
        }
        return
    }

    val percurso = listOf(GeoPoint(pousada.latitude, pousada.longitude)) +
        roteiro.pontos.map { GeoPoint(it.latitude, it.longitude) }
    val marcadores = buildList {
        add(MarcadorMapa("0", pousada.latitude, pousada.longitude, EstiloMarcador.INICIO, "P", Azul))
        roteiro.pontos.forEachIndexed { i, p ->
            add(MarcadorMapa("${i + 1}", p.latitude, p.longitude, EstiloMarcador.NUMERO, "${i + 1}", Laranja))
        }
    }

    Column(Modifier.fillMaxSize()) {
        // Mapa do percurso
        // clipToBounds: o mapa não desenha por cima do texto de baixo
        Box(Modifier.fillMaxWidth().height(260.dp).clipToBounds()) {
            MapaOsm(
                marcadores = marcadores,
                enquadrar = percurso,
                chaveEnquadramento = roteiro.id,
                linha = percurso,
                modifier = Modifier.fillMaxSize()
            )
            Box(Modifier.statusBarsPadding().padding(16.dp)) { BotaoVoltar(onVoltar) }
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                EtiquetaTriangulo(stringResource(R.string.rotd_etiqueta), cor = Laranja)
                Spacer(Modifier.height(8.dp))
                TituloDestaque(roteiro.nome, tamanho = 19)
            }

            // Extra (passaporte): aviso quando se ganha um carimbo
            if (carimboGanho != null) {
                Text(
                    "🏅 $carimboGanho",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Laranja)
                        .padding(12.dp)
                )
            }

            // CP4: seta que aponta para a paragem escolhida
            CaixaBussola(
                nomeParagem = roteiro.pontos.getOrNull(paragem)?.nome ?: "",
                numeroParagem = paragem + 1,
                anguloSeta = anguloSeta,
                distanciaKm = distanciaKm,
                temBussola = temBussola,
                temPosicao = temPosicao,
                onUsarLocalizacao = onUsarLocalizacao
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Estatistica(formatarKm(roteiro.distanciaKm), stringResource(R.string.rotd_distancia), Modifier.weight(1f))
                Estatistica("${roteiro.duracaoMinutos} min", stringResource(R.string.rotd_duracao), Modifier.weight(1f))
                Estatistica("${roteiro.pontos.size}", stringResource(R.string.rotd_paragens), Modifier.weight(1f))
            }

            Column {
                LinhaParagem(0, pousada.nome, stringResource(R.string.rotd_partida), ultima = false)
                roteiro.pontos.forEachIndexed { i, p ->
                    // CP4: tocar numa paragem faz a bussola apontar para ela
                    LinhaParagem(
                        i + 1, p.nome, "${p.descricao} · ${p.minutos} min",
                        ultima = i == roteiro.pontos.lastIndex,
                        escolhida = i == paragem,
                        onClick = { onEscolherParagem(i) }
                    )
                }
            }
        }

        BotaoAmarelo(
            stringResource(R.string.rotd_abrir_maps),
            onClick = {
                abrirRoteiroNoMapa(
                    context,
                    pousada.latitude to pousada.longitude,
                    roteiro.pontos.map { it.latitude to it.longitude }
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun Estatistica(valor: String, legenda: String, modifier: Modifier) {
    CaixaBranca(modifier) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            Text(valor, fontFamily = Unbounded, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Azul)
            Text(legenda.uppercase(), style = MaterialTheme.typography.labelSmall, color = Cinzento)
        }
    }
}

/** Uma paragem da linha do tempo: círculo numerado, linha vertical e texto. */
@Composable
private fun LinhaParagem(
    numero: Int,
    nome: String,
    descricao: String,
    ultima: Boolean,
    escolhida: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    Row(
        Modifier
            .height(IntrinsicSize.Min)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Column(
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxHeight()
        ) {
            CirculoNumero(numero, if (numero == 0) Azul else Laranja)
            if (!ultima) {
                Box(
                    Modifier
                        .width(2.dp)
                        .weight(1f)
                        .background(Linha)
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(
            Modifier
                .weight(1f)
                .padding(bottom = 18.dp)
        ) {
            Text(nome, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = if (escolhida) Laranja else TextoEscuro)
            Text(descricao, style = MaterialTheme.typography.bodySmall, color = Cinzento)
        }
    }
}

/** CP4: caixa da bússola: seta a apontar para a paragem e a distância até lá. */
@Composable
private fun CaixaBussola(
    nomeParagem: String,
    numeroParagem: Int,
    anguloSeta: Float?,
    distanciaKm: Double?,
    temBussola: Boolean,
    temPosicao: Boolean,
    onUsarLocalizacao: () -> Unit
) {
    CaixaBranca(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(56.dp)
                    .background(AzulClaro, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (temBussola && anguloSeta != null) {
                    // A seta aponta para cima; roda-se pelo angulo calculado no ViewModel
                    Icon(
                        Icons.Filled.Navigation,
                        contentDescription = "Direção da paragem",
                        tint = Laranja,
                        modifier = Modifier
                            .size(36.dp)
                            .rotate(anguloSeta)
                    )
                } else {
                    Icon(Icons.Filled.Explore, contentDescription = null, tint = Cinzento, modifier = Modifier.size(32.dp))
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("BÚSSOLA", style = MaterialTheme.typography.labelSmall, color = Azul)
                Text("$numeroParagem. $nomeParagem", fontWeight = FontWeight.Bold, color = TextoEscuro)
                val texto = when {
                    !temBussola -> "Este telemóvel não tem bússola."
                    distanciaKm == null -> "A ler os sensores..."
                    distanciaKm < 1 -> "a ${(distanciaKm * 1000).roundToInt()} m" + if (temPosicao) " de ti" else " da pousada"
                    else -> "a ${formatarKm(distanciaKm)}" + if (temPosicao) " de ti" else " da pousada"
                }
                Text(texto, style = MaterialTheme.typography.bodySmall, color = Cinzento)
                if (!temPosicao) {
                    Text(
                        "Usar a minha localização",
                        style = MaterialTheme.typography.labelLarge,
                        color = Azul,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .clickable(onClick = onUsarLocalizacao)
                    )
                }
            }
        }
    }
}

@Preview(name = "Roteiro a pé", showSystemUi = true)
@Composable
private fun RoteiroAPePreview() {
    val roteiro = DadosExemplo.roteiro(5)
    JuventudeExploreTheme(escuro = false) {
        RoteiroDetalheScreen(
            roteiro = roteiro,
            pousada = roteiro?.let { DadosExemplo.pousada(it.pousadaId) },
            paragem = 0,
            anguloSeta = 45f,
            distanciaKm = 0.35,
            temBussola = true,
            temPosicao = false,
            onEscolherParagem = {}, onUsarLocalizacao = {}, onVoltar = {}
        )
    }
}
