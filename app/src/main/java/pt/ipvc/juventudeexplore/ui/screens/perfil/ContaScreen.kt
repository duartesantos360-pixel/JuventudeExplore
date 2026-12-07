package pt.ipvc.juventudeexplore.ui.screens.perfil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import pt.ipvc.juventudeexplore.R
import pt.ipvc.juventudeexplore.ui.components.BotaoAzul
import pt.ipvc.juventudeexplore.ui.components.BotaoContorno
import pt.ipvc.juventudeexplore.ui.components.Cabecalho
import pt.ipvc.juventudeexplore.ui.components.ChipFiltro
import pt.ipvc.juventudeexplore.ui.theme.Azul
import pt.ipvc.juventudeexplore.ui.theme.Branco
import pt.ipvc.juventudeexplore.ui.theme.Cinzento
import pt.ipvc.juventudeexplore.ui.theme.JuventudeExploreTheme
import pt.ipvc.juventudeexplore.ui.theme.TextoEscuro
import pt.ipvc.juventudeexplore.ui.viewmodel.ContaUiState
import pt.ipvc.juventudeexplore.ui.viewmodel.ContaViewModel

// CP3: Entrar / criar conta com o Firebase Authentication.
// Esta funcao so liga o ecra ao ContaViewModel; o desenho esta em ContaConteudo.
@Composable
fun ContaScreen(
    onVoltar: () -> Unit,
    vm: ContaViewModel = viewModel()
) {
    val estado by vm.uiState.collectAsState()
    ContaConteudo(
        estado = estado,
        onEntrar = { email, palavraPasse -> vm.entrar(email, palavraPasse) },
        onCriarConta = { nome, email, palavraPasse -> vm.criarConta(nome, email, palavraPasse) },
        onSair = { vm.sair() },
        onVoltar = onVoltar
    )
}

// O desenho do ecra: recebe o estado e avisa quando se carrega nos botoes
@Composable
private fun ContaConteudo(
    estado: ContaUiState,
    onEntrar: (String, String) -> Unit,
    onCriarConta: (String, String, String) -> Unit,
    onSair: () -> Unit,
    onVoltar: () -> Unit
) {
    // O que se esta a escrever nos campos fica no proprio ecra
    var criar by rememberSaveable { mutableStateOf(false) }
    var nome by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var palavraPasse by rememberSaveable { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Cabecalho(
            stringResource(if (criar) R.string.conta_criar else R.string.conta_entrar),
            onVoltar,
            subtitulo = stringResource(R.string.conta_subtitulo)
        )
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (estado.emailSessao != null) {
                // Ja ha sessao iniciada
                Text("Sessao iniciada", style = MaterialTheme.typography.labelLarge, color = Cinzento)
                Text(
                    estado.nomeSessao ?: estado.emailSessao,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextoEscuro
                )
                Text(estado.emailSessao, style = MaterialTheme.typography.bodyMedium, color = Cinzento)
                BotaoAzul("Voltar ao perfil", onClick = onVoltar, modifier = Modifier.fillMaxWidth())
                BotaoContorno("Terminar sessao", onClick = onSair, modifier = Modifier.fillMaxWidth())
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipFiltro(stringResource(R.string.conta_ja_tenho), selecionado = !criar, onClick = { criar = false })
                    ChipFiltro(stringResource(R.string.conta_criar), selecionado = criar, onClick = { criar = true })
                }

                if (criar) CampoConta(nome, { nome = it }, stringResource(R.string.conta_nome))
                CampoConta(email, { email = it }, stringResource(R.string.res_email), KeyboardType.Email)
                CampoConta(
                    palavraPasse,
                    { palavraPasse = it },
                    stringResource(R.string.conta_palavra_passe),
                    KeyboardType.Password,
                    esconder = true
                )

                // Mensagem de erro do Firebase (email errado, sem internet...)
                if (estado.erro != null) {
                    Text(estado.erro, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }

                BotaoAzul(
                    when {
                        estado.aCarregar -> "A aguardar..."
                        criar -> stringResource(R.string.conta_criar)
                        else -> stringResource(R.string.conta_entrar)
                    },
                    onClick = {
                        if (criar) onCriarConta(nome, email, palavraPasse)
                        else onEntrar(email, palavraPasse)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(stringResource(R.string.conta_explica), style = MaterialTheme.typography.bodySmall, color = Cinzento)
            }
        }
    }
}

@Composable
private fun CampoConta(
    valor: String,
    onValor: (String) -> Unit,
    rotulo: String,
    teclado: KeyboardType = KeyboardType.Text,
    esconder: Boolean = false
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValor,
        label = { Text(rotulo) },
        singleLine = true,
        visualTransformation = if (esconder) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        shape = RectangleShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Branco,
            unfocusedContainerColor = Branco,
            focusedBorderColor = Azul
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

// O preview usa o ContaConteudo (sem ViewModel), porque o Firebase nao funciona no preview
@Preview(name = "Entrar / criar conta", showSystemUi = true)
@Composable
private fun EntrarCriarContaPreview() {
    JuventudeExploreTheme(escuro = false) {
        ContaConteudo(
            estado = ContaUiState(),
            onEntrar = { _, _ -> },
            onCriarConta = { _, _, _ -> },
            onSair = {},
            onVoltar = {}
        )
    }
}

@Preview(name = "Conta com sessao iniciada", showSystemUi = true)
@Composable
private fun ContaComSessaoPreview() {
    JuventudeExploreTheme(escuro = false) {
        ContaConteudo(
            estado = ContaUiState(emailSessao = "duarte@exemplo.pt", nomeSessao = "Duarte"),
            onEntrar = { _, _ -> },
            onCriarConta = { _, _, _ -> },
            onSair = {},
            onVoltar = {}
        )
    }
}
