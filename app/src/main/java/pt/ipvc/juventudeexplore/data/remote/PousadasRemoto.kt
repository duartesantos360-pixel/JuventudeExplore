package pt.ipvc.juventudeexplore.data.remote

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import pt.ipvc.juventudeexplore.data.DadosExemplo
import pt.ipvc.juventudeexplore.data.model.Acessibilidade
import pt.ipvc.juventudeexplore.data.model.Paragem
import pt.ipvc.juventudeexplore.data.model.Pousada
import pt.ipvc.juventudeexplore.data.model.Precos
import pt.ipvc.juventudeexplore.data.model.Regiao
import pt.ipvc.juventudeexplore.data.model.TipoTransporte

// Fala com a colecao "pousadas" do Cloud Firestore (a nossa API de dados).
// Cada pousada e um documento; o id do documento e o id da pousada ("38", "30", ...).
class PousadasRemoto(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val colecao = db.collection("pousadas")

    // Le todas as pousadas, pela ordem do campo "ordem".
    // Se a colecao estiver vazia (primeira vez), envia os dados de exemplo para o Firestore.
    suspend fun lerPousadas(): List<Pousada> {
        val resultado = colecao.orderBy("ordem").get().await()
        if (resultado.isEmpty) {
            enviarDadosExemplo()
            return DadosExemplo.pousadas
        }
        return resultado.documents.mapNotNull { paraPousada(it) }
    }

    // Grava as 6 pousadas de exemplo de uma so vez (batch = tudo ou nada)
    private suspend fun enviarDadosExemplo() {
        val lote = db.batch()
        DadosExemplo.pousadas.forEachIndexed { ordem, pousada ->
            lote.set(colecao.document(pousada.id.toString()), paraMapa(pousada, ordem))
        }
        lote.commit().await()
    }

    // Pousada (Kotlin) -> mapa de campos (JSON do Firestore)
    private fun paraMapa(p: Pousada, ordem: Int): Map<String, Any?> = mapOf(
        "ordem" to ordem,
        "id" to p.id,
        "nome" to p.nome,
        "cidade" to p.cidade,
        "regiao" to p.regiao.name,
        "bairro" to p.bairro,
        "morada" to p.morada,
        "descricao" to p.descricao,
        "precos" to mapOf(
            "dormitorio" to p.precos.dormitorio,
            "duplo" to p.precos.duplo,
            "privado" to p.precos.privado
        ),
        "acessibilidade" to p.acessibilidade?.let {
            mapOf(
                "entradaSemDegraus" to it.entradaSemDegraus,
                "elevador" to it.elevador,
                "quartoAdaptado" to it.quartoAdaptado,
                "wcAdaptado" to it.wcAdaptado
            )
        },
        "latitude" to p.latitude,
        "longitude" to p.longitude,
        "paragens" to p.paragens.map {
            mapOf(
                "nome" to it.nome,
                "tipo" to it.tipo.name,
                "latitude" to it.latitude,
                "longitude" to it.longitude
            )
        },
        "corFoto" to p.corFoto,
        "fotoUrl" to p.fotoUrl
    )

    // Documento do Firestore -> Pousada (Kotlin). Devolve null se faltar algum campo obrigatorio.
    private fun paraPousada(doc: DocumentSnapshot): Pousada? {
        return try {
            val precos = doc.get("precos") as Map<*, *>
            val acess = doc.get("acessibilidade") as? Map<*, *>
            val paragens = doc.get("paragens") as? List<*> ?: emptyList<Any>()
            Pousada(
                id = doc.getLong("id")!!.toInt(),
                nome = doc.getString("nome")!!,
                cidade = doc.getString("cidade")!!,
                regiao = Regiao.valueOf(doc.getString("regiao")!!),
                bairro = doc.getString("bairro") ?: "",
                morada = doc.getString("morada") ?: "",
                descricao = doc.getString("descricao") ?: "",
                precos = Precos(
                    dormitorio = numero(precos["dormitorio"])!!,
                    duplo = numero(precos["duplo"]),
                    privado = numero(precos["privado"])
                ),
                acessibilidade = acess?.let {
                    Acessibilidade(
                        entradaSemDegraus = it["entradaSemDegraus"] == true,
                        elevador = it["elevador"] == true,
                        quartoAdaptado = it["quartoAdaptado"] == true,
                        wcAdaptado = it["wcAdaptado"] == true
                    )
                },
                latitude = doc.getDouble("latitude")!!,
                longitude = doc.getDouble("longitude")!!,
                paragens = paragens.mapNotNull { item ->
                    val m = item as? Map<*, *> ?: return@mapNotNull null
                    Paragem(
                        nome = m["nome"] as String,
                        tipo = TipoTransporte.valueOf(m["tipo"] as String),
                        latitude = numero(m["latitude"])!!,
                        longitude = numero(m["longitude"])!!
                    )
                },
                corFoto = doc.getLong("corFoto") ?: 0xFF429DDC,
                fotoUrl = doc.getString("fotoUrl")
            )
        } catch (e: Exception) {
            null   // documento mal formado: ignora-se em vez de rebentar a app
        }
    }

    // O Firestore pode devolver numeros como Long ou Double: converte sempre para Double
    private fun numero(valor: Any?): Double? = (valor as? Number)?.toDouble()
}
