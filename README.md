# Controle de Gastos

App Android pra controlar os gastos do mês. Dá pra ver quanto já foi gasto,
separar por categoria, cadastrar gasto novo (à vista ou parcelado), excluir e
ver um resumo de onde o dinheiro foi parar.

Esta é a **versão final** do trabalho, feita toda em **Jetpack Compose**.
A versão da etapa Parcial (Views/XML + Intent) continua no histórico do
repositório, na branch [`etapa-parcial`](../../tree/etapa-parcial).

## Objetivo do app

Ajudar a pessoa a responder rápido "quanto eu já gastei esse mês, e com o quê?".
Todas as funções giram em torno disso:

- listar os gastos do mês com o total somado;
- trocar de mês e filtrar por categoria;
- cadastrar um gasto, inclusive compra parcelada (cada parcela cai num mês);
- ver o detalhe de um gasto e excluir (com opção de desfazer);
- ver o resumo do mês por categoria, com a porcentagem de cada uma.

Os gastos ficam salvos no próprio celular, num arquivo JSON. Na primeira vez
que o app abre ele já vem com alguns gastos de exemplo no mês atual.

## Pré-requisitos

| O quê | Versão |
|---|---|
| Android Studio | Narwhal 3 Feature Drop (2025.1.3) ou mais novo. |
| JDK | 17, 21 ou 25 (o que já vem junto com o Android Studio serve) |
| Android SDK | Platform **API 36** instalada (o Android Studio oferece instalar sozinho) |
| Celular ou emulador | Android **8.0 (API 26)** ou mais novo |
| Internet | Só na primeira vez, pro Gradle baixar as dependências |

Versões que o projeto usa (já estão nos arquivos, não precisa instalar nada à parte):

| Ferramenta / biblioteca | Versão |
|---|---|
| Gradle (wrapper) | 9.1.0 |
| Android Gradle Plugin | 8.13.2 |
| Kotlin | 2.2.21 |
| Compose BOM | 2025.10.01 |
| Navigation 3 | 1.0.0 |
| Lifecycle (ViewModel) | 2.9.4 |
| kotlinx.serialization | 1.9.0 |

**Não precisa de chave de API, senha nem arquivo `secrets.properties`.** O app
não usa internet e não tem nenhum dado sensível.

## Testado em

- Emulador **Pixel 10 Pro, Android API 37** (Android Studio > Device Manager)
- O build também roda automaticamente no GitHub Actions a cada push
  (aba *Actions* do repositório) com Java 17, 21 e 25, então dá pra conferir que o projeto compila.

## Como compilar e rodar

1. Clone o repositório:
   ```bash
   git clone https://github.com/McLRs/ControleDeGastos.git
   ```
2. No Android Studio, vá em **File > Open** e escolha a pasta
   `ControleDeGastos` (a que tem o `settings.gradle.kts`).
3. Espere o **Gradle Sync** terminar (barra de baixo). Se aparecer aviso pra
   instalar o SDK 36, clique pra instalar.
4. Escolha um emulador ou celular na barra de cima. Se não tiver emulador:
   **Device Manager > + > Create Virtual Device**, escolha um Pixel e uma
   imagem com API 26 ou mais.
5. Clique em **Run ▶** (ou `Shift+F10`).

Pelo terminal também funciona, na raiz do projeto:

```bash
./gradlew assembleDebug      # macOS / Linux
gradlew.bat assembleDebug    # Windows
```

O APK fica em `app/build/outputs/apk/debug/app-debug.apk`.

## Roteiro rápido pra testar

1. O app abre na **lista** e mostra "Carregando seus gastos..." por um instante.
2. Use as **setas** do cabeçalho pra trocar de mês. Num mês sem gasto aparece a
   mensagem de lista vazia.
3. Toque nos **chips** (Alimentação, Lazer...) pra filtrar. O total muda junto.
4. Toque num gasto pra abrir o **detalhe**. O "Notebook" é uma compra parcelada
   (Parcela 2 de 3).
5. No detalhe, **Excluir gasto** pede confirmação. Depois, na lista, aparece
   "Gasto excluído" com o botão **Desfazer**.
6. **Novo gasto** abre o formulário. Dá pra testar a validação salvando com
   campo vazio. Marque "Compra parcelada?" e as parcelas aparecem nos meses
   seguintes.
7. O ícone de lista no cabeçalho abre o **resumo** do mês por categoria.
8. Feche e abra o app de novo: os gastos continuam lá (estão salvos no JSON).

O menu ⋮ tem "Restaurar dados de exemplo", que apaga tudo e volta pros gastos
iniciais.

## Como cada item da avaliação foi feito

| Item | Onde está |
|---|---|
| 3+ telas em Compose, sem XML | 4 telas em `ui/telas/`: `ListaScreen`, `DetalheScreen`, `NovoGastoScreen` e `ResumoScreen`. Não existe nenhum layout XML no projeto. |
| `LazyColumn` / `LazyRow` | `LazyColumn` na lista de gastos e no resumo; `LazyRow` nos chips de categoria e de forma de pagamento. |
| `ViewModel` | `ui/GastosViewModel.kt`. Guarda o estado em `StateFlow` e recebe as ações (trocar mês, filtrar, adicionar, excluir, desfazer). As telas só leem o estado com `collectAsStateWithLifecycle()`. |
| Coroutines | `data/GastoRepository.kt`: ler e gravar o arquivo são funções `suspend` que rodam em `Dispatchers.IO`. O ViewModel chama elas com `viewModelScope.launch`. |
| Estados da operação assíncrona | **Carregando** (indicador + texto), **Erro** (mensagem + "Tentar de novo" + "Restaurar dados de exemplo"), **Lista vazia** (mês ou filtro sem gasto) e **Sucesso** (a lista). Ao salvar: botão vira "Salvando..." e, se der erro, a mensagem aparece no formulário. Ver as classes `ConteudoLista`, `ResumoUiState` e `EstadoSalvamento`. |
| Navigation 3 em uma Activity | `ui/navegacao/`. Só existe a `MainActivity`. As telas são `NavKey` (`Rotas.kt`), a pilha é criada com `rememberNavBackStack` e mostrada com `NavDisplay` (`Navegacao.kt`). O detalhe recebe o id do gasto pela própria chave `TelaDetalhe(gastoId)`. |
| Valores opcionais (`String?`, `Int?`) | `Gasto.observacao: String?`, `parcelaAtual: Int?` e `totalParcelas: Int?` (null = à vista). Tratados com `?.`, `?:` e `let`, por exemplo em `textoParcela` e na tela de detalhe ("Sem observação"). `toIntOrNull()` e `textoParaCentavos()` devolvem null quando o texto digitado não é válido. |
| `kotlinx.serialization` | `Gasto` é `@Serializable` e a lista é salva/lida como JSON em `GastoRepository` (`encodeToString` / `decodeFromString`). Tem um serializador próprio pra `LocalDate` (`LocalDateSerializer`). As rotas da navegação também são `@Serializable`. |
| Dados sensíveis fora do repositório | O app não usa nenhuma chave nem senha. `local.properties` está no `.gitignore`. |
| Dados sensíveis fora do Logcat | O app não escreve nada no Log. As mensagens de erro são genéricas e não mostram o conteúdo do arquivo. |

## Organização do código

```
app/src/main/java/com/mcl/controledegastos/
├── MainActivity.kt          única Activity, só chama o tema e a navegação
├── model/Gasto.kt           data class Gasto, enums e o serializador de LocalDate
├── data/
│   ├── GastoRepository.kt   lê/grava gastos.json (coroutines + kotlinx.serialization)
│   └── GastosDeExemplo.kt   gastos mock da primeira abertura
├── ui/
│   ├── GastosViewModel.kt   estado das telas e as ações do usuário
│   ├── navegacao/           rotas (NavKey) e o NavDisplay
│   ├── telas/               as 4 telas
│   ├── componentes/         peças reaproveitadas (item da lista, estados)
│   └── tema/                cores do app
└── util/Formatadores.kt     dinheiro, datas e conversão do valor digitado
```

## Decisões técnicas

- **Um ViewModel só pras 4 telas.** Todas mostram a mesma lista de gastos, então
  faz sentido ter uma fonte só. Ele é criado na `Navegacao` e fica preso à
  `MainActivity`, por isso não perde nada quando a tela gira.
- **Dinheiro em centavos (`Long`).** `Double` tem erro de arredondamento. Com
  centavos as contas são exatas. Na compra parcelada o resto da divisão vai pras
  primeiras parcelas: R$ 100,00 em 3x vira 33,34 + 33,33 + 33,33.
- **Arquivo JSON em vez de banco de dados.** Pra uma lista simples de gastos um
  arquivo resolve, e assim dá pra usar o `kotlinx.serialization` de verdade. A
  gravação é feita num arquivo temporário e depois renomeada, pra não corromper
  o arquivo se o app fechar no meio.
- **Excluir é otimista.** O gasto some da tela na hora e o arquivo é salvo em
  segundo plano. Se der erro, ele volta pra lista e aparece um aviso.
- **Datas dos exemplos calculadas a partir de hoje**, pra sempre ter gasto no mês
  atual, seja qual for o dia em que o app for testado.
- **`delay(700)` no carregamento** é proposital: ler um arquivo pequeno é
  instantâneo e o estado de carregamento nem apareceria.

## Bibliotecas usadas

| Biblioteca | Pra quê |
|---|---|
| Jetpack Compose (ui, material3, material-icons-core) | Toda a interface |
| `activity-compose` | `setContent { }` na `MainActivity` |
| `lifecycle-viewmodel-compose` / `lifecycle-runtime-compose` | `ViewModel` e `collectAsStateWithLifecycle()` |
| `navigation3-runtime` / `navigation3-ui` | Navegação entre as telas |
| `kotlinx-serialization-json` | Salvar e ler os gastos em JSON |
