# Juventude Explore

App Android (Kotlin + Jetpack Compose) de turismo jovem sustentável com as Pousadas de Juventude.
Trabalho prático de Programação Móvel (IPVC/ESTG), enquadrado no **ODS 11 – Cidades e Comunidades Sustentáveis**.

**Grupo:** Gonçalo Tinoco · Duarte de Albuquerque Santos · Miguel Mota

## Checkpoints
| Checkpoint | O que foi feito | Tag |
|---|---|---|
| **CP1** | Mockups e os 10 ecrãs com dados de exemplo e `@Preview` | — |
| **CP2** | Estrutura MVVM (repositório, ViewModel, `StateFlow`) e navegação entre ecrãs (`NavHost`) | `cp2` |
| **CP3** | Consumo de dados de uma API: **Firebase** (pousadas no Cloud Firestore, login com Firebase Authentication); um ViewModel por ecrã; estados "a carregar" e erro | `cp3` |
| **CP4** | Armazenamento local persistente (**Room**: favoritos e reservas), localização (**GPS**) e sensores (**bússola**) | `cp4` |

## Abrir o projeto
1. Android Studio → **File → Open** → escolher a pasta `JuventudeExplore`.
2. Esperar pelo **Gradle sync** (na primeira vez descarrega as bibliotecas). Gradle JDK: `jbr-21`.
3. O ficheiro `app/google-services.json` liga a app ao projeto Firebase (já está no repositório).
4. Escolher um emulador (ou o telemóvel) e carregar em ▶ **Run**.

## Arquitetura (MVVM)
```
Ecrã (Compose) ──eventos──▶ ViewModel do ecrã ──▶ Repositório ──▶ Fonte de dados
               ◀──estado───  (StateFlow)

ExplorarViewModel, MapaViewModel,      ──▶ JuventudeRepositorio ──▶ PousadasRemoto ──▶ Cloud Firestore
RoteirosViewModel, PousadaViewModel          (uma só instância)

ContaViewModel                          ──▶ ContaRepositorio     ──▶ Firebase Authentication

PousadaViewModel, PerfilViewModel       ──▶ FavoritosRepositorio ──▶ FavoritoDao ──▶ Room (SQLite no telemóvel)
ReservaViewModel, ReservasViewModel     ──▶ ReservasRepositorio  ──▶ ReservaDao  ──▶ Room

MapaViewModel, ExplorarViewModel,       ──▶ LocalizacaoRepositorio ──▶ Fused Location Provider (GPS)
RoteiroViewModel                        ──▶ BussolaRepositorio     ──▶ SensorManager (acelerómetro + magnetómetro)
```
- **Ecrãs** (`ui/screens`): só desenham o estado que recebem e avisam o ViewModel quando o utilizador faz alguma coisa.
- **ViewModels** (`ui/viewmodel`): um por ecrã. Guardam o estado num `StateFlow` e chamam o repositório dentro de `viewModelScope`. **Não fazem pedidos à API.**
- **Repositórios** (`data/repository`): única porta de entrada para os dados. Fazem os pedidos e tratam os erros; devolvem `null` se correu bem ou a mensagem de erro.
- **Remoto** (`data/remote`): o único código que fala com o Firestore.
- **Local** (`data/local`): a base de dados Room no telemóvel (tabelas, DAOs e `BaseDados`).
- **Dispositivo** (`data/dispositivo`): GPS e sensores do telemóvel, transformados em `Flow` com `callbackFlow`.

## Firebase (CP3)
- **Cloud Firestore:** coleção `pousadas` (um documento por pousada). Se estiver vazia, a app envia as 6 pousadas de exemplo na primeira abertura.
- **Authentication:** email e palavra-passe (Perfil → Entrar / criar conta). A sessão fica guardada pelo Firebase.
- Sem internet: aparece "Não foi possível carregar as pousadas" e o botão **Tentar outra vez**.

## Armazenamento local (CP4)
- **Room** (SQLite no telemóvel), base de dados `juventude_explore.db` em `data/local/BaseDados.kt`.
- Tabela **`favoritos`**: o coração da Ficha da pousada grava o número da pousada; o Perfil mostra as favoritas. Ficam guardadas depois de fechar a app e sem internet.
- Tabela **`reservas`** (versão 2 da base de dados): o ecrã Reservar valida o nome e o email e grava a reserva (código `JE-0001`, `JE-0002`...); o ecrã Reservas mostra as reservas guardadas e deixa cancelar.
- Os DAOs devolvem `Flow`, por isso os ecrãs atualizam-se sozinhos quando a tabela muda.
- Os ViewModels que precisam da base de dados são `AndroidViewModel` (recebem a `Application` para a abrir) e falam só com o repositório.

## Localização e sensores (CP4)
- **GPS** (`play-services-location`): permissões `ACCESS_FINE_LOCATION` e `ACCESS_COARSE_LOCATION`, pedidas quando o utilizador carrega em "A minha posição" (Mapa) ou "Usar a minha localização" (Explorar e Roteiro a pé).
- **Mapa:** ponto azul na posição do telemóvel. **Explorar:** "a X km de ti" em cada pousada e "Todas" ordenadas da mais perto para a mais longe.
- **Bússola** (acelerómetro + magnetómetro): no Roteiro a pé, uma seta aponta para a paragem escolhida e mostra a distância.
- O GPS e os sensores só estão ligados enquanto o ecrã está aberto (`DisposableEffect`), para poupar bateria.
- No emulador: **Extended controls → Location** para mudar a posição e **Virtual sensors → Device Pose** para rodar o telemóvel.

## Ecrãs
Barra de baixo com 5 separadores: **Explorar** (pesquisa, filtros e lista), **Mapa** (OpenStreetMap com os preços e o património), **Roteiros** (roteiros a pé por região), **Reservas** e **Perfil**.

A partir destes: **Ficha da pousada**, **Reservar** (+ confirmação), **Como chegar**, **Roteiro a pé** e **Entrar / criar conta**.

```
Abertura → Explorar ─┬─ Ficha da pousada ─┬─ Como chegar → Google Maps
                     │                    ├─ Roteiro a pé → Google Maps
                     │                    └─ Reservar → Reserva confirmada → Reservas
                     ├─ Reservar
                     └─ Ver no mapa → Mapa → Ficha da pousada / Reservar
Roteiros → Roteiro a pé
Reservas → Ficha da pousada / Explorar
Perfil → Entrar ou criar conta, Ficha da pousada, Reservar
```

## Estrutura
```
app/src/main/java/pt/ipvc/juventudeexplore/
├── MainActivity.kt                    abre a app (ecrã de abertura + navegação)
├── data/
│   ├── model/                         Pousada, Roteiro, Transporte, Posicao (classes de dados)
│   ├── DadosExemplo.kt                6 pousadas e 6 roteiros de exemplo
│   ├── remote/
│   │   └── PousadasRemoto.kt          lê e grava a coleção "pousadas" no Firestore
│   ├── local/                         base de dados Room (CP4)
│   │   ├── BaseDados.kt               a base de dados (uma só instância)
│   │   ├── FavoritoEntidade.kt        tabela "favoritos"
│   │   ├── FavoritoDao.kt             consultas à tabela dos favoritos
│   │   ├── ReservaEntidade.kt         tabela "reservas"
│   │   └── ReservaDao.kt              consultas à tabela das reservas
│   ├── dispositivo/                   GPS e sensores (CP4)
│   │   ├── LocalizacaoRepositorio.kt  posições do telemóvel (Flow)
│   │   └── BussolaRepositorio.kt      direção do telemóvel (Flow)
│   └── repository/
│       ├── JuventudeRepositorio.kt    pousadas (Firestore) e roteiros; uma só instância
│       ├── ContaRepositorio.kt        login e criar conta (Firebase Authentication)
│       ├── FavoritosRepositorio.kt    favoritos guardados no Room
│       └── ReservasRepositorio.kt     reservas guardadas no Room
├── ui/
│   ├── navigation/
│   │   ├── Rotas.kt                   o endereço de cada ecrã
│   │   └── JuventudeExploreApp.kt     NavHost; cada ecrã cria o seu ViewModel
│   ├── viewmodel/                     um ViewModel por ecrã
│   │   ├── ExplorarViewModel.kt       pesquisa, filtros (enum Filtro), lista e distâncias
│   │   ├── MapaViewModel.kt           pesquisa do mapa e posição
│   │   ├── RoteirosViewModel.kt       região escolhida
│   │   ├── RoteiroViewModel.kt        Roteiro a pé: bússola e localização
│   │   ├── ReservaViewModel.kt        Reservar: valida e grava
│   │   ├── ReservasViewModel.kt       As minhas reservas: lista e cancela
│   │   ├── PousadaViewModel.kt        Ficha e Como chegar (id pelo SavedStateHandle) + favorito
│   │   ├── PerfilViewModel.kt         favoritas guardadas e nome de quem tem sessão
│   │   └── ContaViewModel.kt          entrar, criar conta e sair
│   ├── screens/                       um ficheiro por ecrã, agrupados por funcionalidade
│   ├── components/                    peças usadas em vários ecrãs
│   │   ├── Estados.kt                 "A carregar..." e erro com "Tentar outra vez"
│   │   └── ...                        botões, textos, cartões, imagens, mapa (osmdroid)
│   └── theme/                         cores, letra e tema (claro e escuro)
└── util/                              preços, distâncias e Google Maps
```

## Pré-visualização dos ecrãs
Cada ecrã tem um `@Preview` no fim do ficheiro. Abrir o ficheiro e carregar em **Split** ou **Design** para o ver sem correr a app. Os ecrãs que usam o Firebase têm uma parte só de desenho (ex.: `ContaConteudo`) para o preview funcionar.

## Trabalho em grupo (Git)
- Cada tarefa num **branch** próprio (`git checkout -b nome-da-tarefa`), com commits pequenos.
- Juntar ao `main` por **pull request** no GitHub ("Create a merge commit").
- No fim de cada checkpoint marca-se a versão com uma tag (`cp1`, `cp2`, `cp3`, ...).
