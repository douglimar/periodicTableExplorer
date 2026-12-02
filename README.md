# Periodic Explorer

Aplicativo Android educacional, nativo em Kotlin e Jetpack Compose, com tabela periódica interativa e quiz de elementos químicos. Funciona offline: todo o conteúdo educacional vem dentro do app.

> Estado atual: **etapa 1 de 4** (fundação e dados científicos). A tabela mostra os 118 elementos em pt-BR e inglês; quiz, detalhes, pesquisa, idiomas adicionais e anúncios chegam nas próximas etapas.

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
  i18n/<locale>.json   nomes (e, nas próximas etapas, textos educativos) por idioma
tools/
  validate_data.py     validação offline dos dados (roda no CI)
  crosscheck_pubchem.py  compara os dados com o PubChem (roda no CI)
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
- Eletronegatividade (Pauling) e estado físico: PubChem.

Para atualizar os dados, edite `elements.json`, **aumente `dataVersion`** e rode `python3 tools/validate_data.py`. Na próxima abertura, o app aplica o novo conteúdo sem apagar favoritos ou estatísticas.

## Offline-first

O conteúdo é carregado dos JSON empacotados para o Room na primeira abertura (carga idempotente, controlada por `dataVersion`). Nenhuma funcionalidade educacional usa a internet. O app não declara nenhuma permissão nesta etapa.
