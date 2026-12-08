package pt.ipvc.juventudeexplore.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import pt.ipvc.juventudeexplore.ui.theme.Azul
import pt.ipvc.juventudeexplore.ui.theme.Cinzento
import pt.ipvc.juventudeexplore.ui.theme.TextoEscuro

// CP3: o que se mostra enquanto os dados vem da API.
@Composable
fun ACarregar(texto: String, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CircularProgressIndicator(color = Azul)
        Text(texto, color = Cinzento, style = MaterialTheme.typography.bodyMedium)
    }
}

// CP3: o que se mostra quando o pedido a API falha, com um botao para repetir.
@Composable
fun ErroCarregamento(mensagem: String, onTentarDeNovo: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = Cinzento, modifier = Modifier.size(40.dp))
        Text(
            mensagem,
            color = TextoEscuro,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )
        BotaoAzul("Tentar outra vez", onClick = onTentarDeNovo)
    }
}
