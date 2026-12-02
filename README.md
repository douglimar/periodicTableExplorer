# Periodic Explorer

Aplicativo Android educacional, nativo em Kotlin e Jetpack Compose, com tabela periódica interativa e quiz de elementos químicos. Funciona offline: todo o conteúdo educacional vem dentro do app.

> Estado atual: **etapa 2 de 4**. Tabela interativa, detalhes, favoritos, quiz e estatísticas em pt-BR e inglês. Os outros 8 idiomas e os anúncios chegam nas próximas etapas.

## Funcionalidades

- **Tabela**: 118 elementos coloridos por categoria, legenda que destaca uma família, busca por nome (com ou sem acento, em português ou inglês), símbolo ou número, filtros por família e estado físico, zoom por pinça ou botões. Em tablets (840 dp ou mais) os detalhes abrem ao lado da tabela.
- **Detalhes**: dados gerais, físicos e atômicos, textos educativos (aparência, usos, ocorrência, indústria, natureza, curiosidade, dia a dia), favoritar e navegar para o anterior ou próximo.
- **Quiz**: fácil, médio e difícil, 10 perguntas por rodada geradas a partir dos dados, 4 alternativas, +10 por acerto e +5 a cada 5 acertos seguidos, cronômetro de 30, 20 ou 15 s (desligável), explicação após cada resposta.
- **Estatísticas**: recorde, acertos e maior sequência por nível, e histórico das últimas partidas.
- **Configurações**: idioma, tema e cronômetro do quiz.

## Tecnologias

Kotlin 2.1 · Jetpack Compose (Material 3) · MVVM + Clean Architecture · Navigation Compose · Hilt · Room · DataStore · Coroutines/Flow · kotlinx.serialization · JUnit + MockK.

minSdk 26 · compileSdk/targetSdk 36 · Java 17.

## Estrutura

```
app/src/main/java/com/periodicexplorer/
  data/          Room (entities, dao, database), seed (carga inicial), repository, preferences (DataStore)
  domain/        modelos puros, interfaces de repositório e casos de uso
  presentation/  telas Compose, ViewModels, navegação e tema
  localization/  regra de idioma (fallback para inglês)
  di/            módulos Hilt
app/src/main/assets/elements/
  elements.json        dados científicos dos 118 elementos + fontes + dataVersion
  i18n/<locale>.json   nomes e textos educativos por idioma
tools/
  validate_data.py     validação offline dos dados (roda no CI)
  crosscheck_pubchem.py  compara os dados com o PubChem (roda no CI)
  import_pubchem.py    importa propriedades físicas e atômicas do PubChem
```

## Como executar

1. Abra a pasta no Android Studio (versão recente com suporte a AGP 8.10).
2. Aguarde a sincronização do Gradle.
3. Rode a configuração `app` em um emulador ou celular.

Pela linha de comando:

```bash
./gradlew testDebugUnitTest      # testes unitários
./gradlew assembleDebug          # APK em app/build/outputs/apk/debug/
./gradlew connectedDebugAndroidTest  # testes instrumentados (precisa de emulador)
```

O GitHub Actions roda validação de dados, testes, lint e gera o APK debug como artefato em cada pull request.

## Dados científicos

- Massas atômicas: valores abreviados da IUPAC (CIAAW). Elementos sem isótopos estáveis mostram o número de massa entre colchetes.
- Configurações eletrônicas: NIST; elementos 104–118 são marcados como previstos (`predicted`).
- Eletronegatividade (Pauling), estado físico, densidade, fusão, ebulição, raio de van der Waals, estados de oxidação, energia de ionização, afinidade eletrônica e ano de descoberta: PubChem. Condutividade não aparece porque o PubChem não a fornece.

Para atualizar os dados, edite `elements.json`, **aumente `dataVersion`** e rode `python3 tools/validate_data.py`. Na próxima abertura, o app aplica o novo conteúdo sem apagar favoritos ou estatísticas.

## Offline-first

O conteúdo é carregado dos JSON empacotados para o Room na primeira abertura (carga idempotente, controlada por `dataVersion`). Nenhuma funcionalidade educacional usa a internet. O app não declara nenhuma permissão nesta etapa.


## Banco de dados

O esquema do Room fica em `app/schemas` e é versionado. O CI falha se o esquema mudar sem ser commitado. Dados do usuário (favoritos, partidas e estatísticas) ficam em tabelas separadas que a atualização de conteúdo nunca toca.
