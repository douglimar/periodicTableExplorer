# Periodic Table Explorer

Aplicativo Android educacional, nativo em Kotlin e Jetpack Compose, com tabela periódica interativa e quiz de elementos químicos. Funciona offline: todo o conteúdo educacional vem dentro do app.

> Estado atual: **versão 1.0.0, etapas 1 a 4 concluídas**. Tabela interativa, detalhes, favoritos, quiz e estatísticas em 10 idiomas, anúncios com regras para crianças, consentimento, exclusão de dados e build de release. Antes de publicar, siga [docs/publicacao.md](docs/publicacao.md).

**Objetivo educacional:** ajudar estudantes, professores e curiosos de todas as idades a explorar os 118 elementos (onde aparecem, para que servem, como se organizam na tabela) e fixar o conteúdo jogando.

## Funcionalidades

- **Tabela**: 118 elementos coloridos por categoria, legenda que destaca uma família, busca por nome (com ou sem acento, no idioma do app ou em inglês), símbolo ou número, filtros por família e estado físico, zoom por pinça ou botões. Em tablets (840 dp ou mais) os detalhes abrem ao lado da tabela.
- **Detalhes**: dados gerais, físicos e atômicos, textos educativos (aparência, usos, ocorrência, indústria, natureza, curiosidade, dia a dia), favoritar e navegar para o anterior ou próximo.
- **Quiz**: fácil, médio e difícil, 10 perguntas por rodada geradas a partir dos dados, 4 alternativas, +10 por acerto e +5 a cada 5 acertos seguidos, cronômetro de 30, 20 ou 15 s (desligável), explicação após cada resposta.
- **Estatísticas**: recorde, acertos e maior sequência por nível, e histórico das últimas partidas.
- **Configurações**: idioma (seguir o aparelho ou escolher um dos 10), tema e cronômetro do quiz.

## Idiomas

Português (Brasil), inglês, espanhol, chinês simplificado, hindi, japonês, alemão, francês, italiano e coreano. A interface e os textos dos 118 elementos estão traduzidos em todos. Se o aparelho estiver em um idioma não suportado, o app usa inglês. A troca de idioma usa o idioma por app do Android (`AppCompatDelegate.setApplicationLocales`), que no Android 13+ também aparece nas configurações do sistema.

Para adicionar um idioma:

1. Crie `app/src/main/res/values-<qualificador>/strings.xml` com todas as chaves de `values/strings.xml`.
2. Crie `app/src/main/assets/elements/i18n/<tag>.json` com os 118 elementos (mesmo formato dos outros).
3. Inclua a tag em `AppLocales.LANGUAGES` e em `REQUIRED_LOCALES` de `tools/validate_data.py`.
4. **Aumente `dataVersion`** em `elements.json` para o app carregar os novos textos.

`tools/validate_data.py` confere que todos os idiomas têm as mesmas strings, com os mesmos marcadores (`%1$s`, `%d`), e todos os textos dos elementos preenchidos.

## Tecnologias

Kotlin 2.1 · Jetpack Compose (Material 3) · MVVM + Clean Architecture · Navigation Compose · Hilt · Room · DataStore · Coroutines/Flow · kotlinx.serialization · JUnit + MockK.

minSdk 26 · compileSdk/targetSdk 36 · Java 17.

## Estrutura

```
app/src/main/java/br/com/ddmsoftware/periodictableexplorer/
  data/          Room (entities, dao, database), seed (carga inicial), repository, preferences (DataStore)
  domain/        modelos puros, interfaces de repositório e casos de uso
  presentation/  telas Compose, ViewModels, navegação e tema
  localization/  regra de idioma (fallback para inglês)
  ads/           config (IDs e regras), child_safety (tratamento infantil), consent (UMP), manager (SDK, banner, intersticial)
  di/            módulos Hilt
app/src/main/assets/elements/
  elements.json        dados científicos dos 118 elementos + fontes + dataVersion
  i18n/<locale>.json   nomes e textos educativos por idioma
tools/
  validate_data.py     validação offline dos dados (roda no CI)
  crosscheck_pubchem.py  compara os dados com o PubChem (roda no CI)
  import_pubchem.py    importa propriedades físicas e atômicas do PubChem
  check_manifest.py    confere as permissões do manifesto final do release (roda no CI)
docs/
  privacidade.md       política de privacidade para publicar (URL exigida pelo Play Console)
  publicacao.md        checklist de publicação e respostas do Play Console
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

O conteúdo é carregado dos JSON empacotados para o Room na primeira abertura (carga idempotente, controlada por `dataVersion`). Nenhuma funcionalidade educacional usa a internet. A internet só é usada para anúncios e para o formulário de consentimento do Google; sem conexão o espaço do anúncio some e nada mais muda.


## Banco de dados

O esquema do Room fica em `app/schemas` e é versionado. O CI falha se o esquema mudar sem ser commitado. Dados do usuário (favoritos, partidas e estatísticas) ficam em tabelas separadas que a atualização de conteúdo nunca toca.

## Release: APK e AAB

```bash
./gradlew assembleRelease   # APK em app/build/outputs/apk/release/
./gradlew bundleRelease     # AAB em app/build/outputs/bundle/release/ (o formato que o Play aceita)
```

O release usa R8 (código e recursos reduzidos). Sem chave configurada, o build sai **sem assinatura**, o que basta para o CI conferir que compila. Para assinar, crie uma chave (uma vez só, e guarde-a com backup):

```bash
keytool -genkeypair -v -keystore periodic-explorer.jks -alias periodic-explorer -keyalg RSA -keysize 4096 -validity 10000
```

e informe em `~/.gradle/gradle.properties` (ou `local.properties`, ou variáveis de ambiente `RELEASE_STOREFILE`, `RELEASE_STOREPASSWORD`, `RELEASE_KEYALIAS`, `RELEASE_KEYPASSWORD`):

```properties
release.storeFile=/caminho/periodic-explorer.jks
release.storePassword=...
release.keyAlias=periodic-explorer
release.keyPassword=...
```

Recomendado: ativar a Assinatura de apps do Google Play e usar essa chave só como chave de upload. Nunca commite a chave nem as senhas (`*.jks`, `*.keystore` e `local.properties` estão no `.gitignore`).

## Anúncios (AdMob)

Toda a lógica fica em `app/src/main/java/br/com/ddmsoftware/periodictableexplorer/ads/`, fora das telas:

| Peça | Papel |
|---|---|
| `config/AdsConfig` | IDs, anúncios ligados/desligados, modo de teste, classificação máxima (G), formatos e frequência |
| `child_safety/ChildSafetyPolicy` | decide o tratamento infantil a partir do público e da faixa etária |
| `consent/UmpConsentManager` | Google UMP: consulta, formulário, opções de privacidade e reset |
| `manager/AdRequestGate` | regra única que libera ou bloqueia cada requisição |
| `manager/AdsManager` | único ponto que chama o Google Mobile Ads SDK |

**Debug** usa sempre os IDs de teste oficiais do Google. **Release** só mostra anúncios se os IDs reais forem configurados; sem eles o app sai sem anúncios (e continua 100% funcional):

```properties
# ~/.gradle/gradle.properties ou local.properties
admob.appId=ca-app-pub-XXXXXXXXXXXXXXXX~YYYYYYYYYY
admob.bannerId=ca-app-pub-XXXXXXXXXXXXXXXX/ZZZZZZZZZZ
admob.interstitialId=ca-app-pub-XXXXXXXXXXXXXXXX/WWWWWWWWWW
```

(ou as variáveis de ambiente `ADMOB_APPID`, `ADMOB_BANNERID`, `ADMOB_INTERSTITIALID`). No AdMob, marque o app como direcionado a crianças em *Configurações do app > Configurações de conteúdo para crianças*, e bloqueie categorias sensíveis em *Controles de bloqueio*.

**Onde aparecem:** um banner abaixo da tabela e um no fim do resultado do quiz, sempre com o rótulo "Anúncio" e separados dos botões. Um intersticial pode aparecer só ao sair do resultado de uma partida (jogar de novo, mudar dificuldade ou voltar à tabela), no máximo a cada 3 partidas e 4 minutos, nunca logo ao abrir o app, nunca durante perguntas ou respostas. **Anúncios recompensados ficam desligados**, porque o app é usado por crianças.

## Público-alvo e tratamento infantil

Decisão documentada: **cenário B, público misto** (crianças, adolescentes e adultos). No Play Console, marque todas as faixas etárias do público real (por exemplo, de 6–8 anos até 18+). Marcar qualquer faixa de crianças coloca o app no programa Famílias.

O app **não tem tela de idade**. Por isso todo usuário tem idade desconhecida e recebe o tratamento infantil, que é o mais restritivo:

- `tagForChildDirectedTreatment = TRUE` e `tagForUnderAgeOfConsent = TRUE` em todas as requisições;
- classificação máxima de conteúdo **G**;
- anúncios **não personalizados** (`npa=1`): sem interesses nem remarketing;
- permissão `AD_ID` e APIs de anúncios do Android (`ACCESS_ADSERVICES_*`) **removidas** do manifesto, conferidas no CI por `tools/check_manifest.py`;
- nenhuma permissão sensível (localização, contatos, câmera, microfone, telefone, arquivos).

As regras são aplicadas ao SDK (`RequestConfiguration`) antes de ele ser iniciado e antes de qualquer requisição. Se no futuro houver uma tela neutra de idade, basta trocar o `AgeProvider` em `ads/AdsModule.kt`: só um adulto confirmado sai do tratamento infantil, e no cenário A (só crianças) nem isso.

Somente o Google Mobile Ads SDK é usado, sem mediação. Antes de cada publicação, confira se a versão em `gradle/libs.versions.toml` está na [lista de SDKs autocertificados para Famílias](https://support.google.com/googleplay/android-developer/answer/12825225).

## Consentimento e revogação

- Ao abrir, o app consulta o **Google UMP** (com `tagForUnderAgeOfConsent`). Se a região exigir (ex.: Europa), o formulário do Google aparece; o app abre o conteúdo na hora, sem esperar.
- O estado vem sempre do UMP (`canRequestAds`), nunca de uma cópia local. Sem resposta, com erro ou sem consentimento, nenhum anúncio é pedido.
- **Configurações > Privacidade e preferências de anúncios** reabre o formulário do UMP quando a região tem um; nas outras, explica que os anúncios já são não personalizados.
- **Configurações > Apagar meus dados** apaga favoritos, partidas, estatísticas, preferências e as escolhas do UMP (`ConsentInformation.reset()`), para de pedir anúncios na hora e pergunta de novo como na primeira abertura.
- O app não coleta dados pessoais e não usa os anúncios para segmentar crianças, por isso não pede consentimento parental verificável. **Essa conclusão precisa de revisão jurídica** (LGPD, ECA, COPPA, GDPR/GDPR-K) antes da publicação; veja [docs/publicacao.md](docs/publicacao.md).

## Política de privacidade

O texto está dentro do app (Configurações > Política de privacidade), em 10 idiomas e disponível offline. A versão para publicar na web está em [docs/privacidade.md](docs/privacidade.md). Para mostrar um contato e o link da versão on-line no app, configure:

```properties
privacy.contact=privacidade@seu-dominio.com
privacy.policyUrl=https://seu-dominio.com/privacidade
```

## Testes

- `./gradlew testDebugUnitTest`: dados, busca, filtros, idiomas, quiz, pontuação, estatísticas e **todos os cenários de publicidade infantil** da especificação (`ads/ChildAdsScenariosTest`: criança, idade desconhecida, adulto, app só infantil, público misto, consentimento concedido, negado, revogado, sem resposta, UMP indisponível, AdMob indisponível, sem internet, mudança de preferências) além da frequência do intersticial e da exclusão de dados.
- `./gradlew connectedDebugAndroidTest`: testes de interface (precisa de emulador).

### Validação offline (manual)

1. Instale o APK, ligue o modo avião e abra o app: tabela, busca, filtros, detalhes, favoritos, quiz, estatísticas, idioma, tema e política de privacidade devem funcionar, sem espaço vazio de anúncio.
2. Feche e abra de novo ainda em modo avião: tudo continua igual.
3. Desligue o modo avião: o banner de teste aparece abaixo da tabela.

