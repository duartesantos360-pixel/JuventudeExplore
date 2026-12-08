package pt.ipvc.juventudeexplore.data.repository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import pt.ipvc.juventudeexplore.data.DadosExemplo
import pt.ipvc.juventudeexplore.data.model.Pousada
import pt.ipvc.juventudeexplore.data.model.Roteiro
import pt.ipvc.juventudeexplore.data.remote.PousadasRemoto

// Unica porta de entrada para os dados da app.
// CP3: as pousadas passam a vir do Cloud Firestore (API); os roteiros continuam locais.
class JuventudeRepositorio(
    private val remoto: PousadasRemoto = PousadasRemoto()
) {
    // Ultima lista recebida do Firestore. Ate ao primeiro carregamento usa os
    // dados de exemplo, para a app nunca ficar vazia.
    private val _listaPousadas = MutableStateFlow(DadosExemplo.pousadas)

    // Os ViewModels observam esta lista: quando chegam dados novos, sao avisados
    val listaPousadas: StateFlow<List<Pousada>> = _listaPousadas.asStateFlow()

    // true depois de as pousadas terem vindo do Firestore pelo menos uma vez
    private var carregadas = false

    // Vai buscar as pousadas ao Firestore. "suspend": espera pela rede sem
    // bloquear o ecra. Se ja foram carregadas, nao repete o pedido (a nao ser
    // que se peca forcar = true).
    // O pedido a API e os erros ficam todos aqui: devolve null se correu bem,
    // ou a mensagem de erro para o ecra mostrar. O ViewModel nao fala com a API.
    suspend fun carregarPousadas(forcar: Boolean = false): String? {
        if (carregadas && !forcar) return null
        return try {
            _listaPousadas.value = remoto.lerPousadas()
            carregadas = true
            null
        } catch (e: Exception) {
            "Nao foi possivel carregar as pousadas. Verifica a ligacao a internet."
        }
    }

    // Todas as pousadas (a lista atual)
    fun pousadas(): List<Pousada> = _listaPousadas.value

    // Uma pousada pelo numero (id), ou null se nao existir
    fun pousada(id: Int): Pousada? = _listaPousadas.value.find { it.id == id }

    // Todos os roteiros a pe
    fun roteiros(): List<Roteiro> = DadosExemplo.roteiros

    // Um roteiro pelo numero (id), ou null se nao existir
    fun roteiro(id: Int): Roteiro? = DadosExemplo.roteiro(id)

    // O roteiro que comeca numa pousada
    fun roteiroDaPousada(pousadaId: Int): Roteiro? = DadosExemplo.roteiroDaPousada(pousadaId)

    companion object {
        // Uma so instancia para a app toda: todos os ViewModels usam os mesmos
        // dados e as pousadas so sao pedidas ao Firestore uma vez.
        val instancia: JuventudeRepositorio by lazy { JuventudeRepositorio() }
    }
}
