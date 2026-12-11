# Checklist de publicação no Google Play

Este é o caminho do projeto até a loja. Itens marcados com **(você)** dependem de contas, decisões ou revisões que só o responsável pelo app pode fazer.

## 1. Antes de gerar o release

- [ x ] **(você)** Criar o app no AdMob e os blocos de anúncio *Banner adaptativo* e *Intersticial*. Configurar `admob.appId`, `admob.bannerId` e `admob.interstitialId` (README, seção "Anúncios").
- [ x ] **(você)** No AdMob: *Configurações do app > Configurações de conteúdo para crianças* marcado; *Controles de bloqueio > Conteúdo sensível e categorias gerais* bloqueando tudo que não for adequado a crianças; classificação máxima **G**; anúncios personalizados desligados.
- [ ] **(você)** No AdMob: *Privacidade e mensagens* > criar a mensagem do RGPD (Europa) e, se distribuir nos EUA, a de leis estaduais. O app já chama o UMP.
- [ ] Conferir se a versão de `play-services-ads` em `gradle/libs.versions.toml` está na [lista de SDKs autocertificados para Famílias](https://support.google.com/googleplay/android-developer/answer/12825225). Não adicionar mediação nem outras redes.
- [ ] **(você)** Criar a chave de upload e configurar `release.*` (README, seção "Release").
- [ ] **(você)** Publicar [docs/privacidade.md](privacidade.md) numa URL pública, trocar `[CONTATO]` e configurar `privacy.contact` e `privacy.policyUrl`.
- [ ] Aumentar `versionCode` (e `versionName`) em `app/build.gradle.kts` a cada envio.
- [ ] `./gradlew testDebugUnitTest lintDebug bundleRelease` sem erros (o CI faz isso em cada PR).
- [ ] `python3 tools/check_manifest.py <manifesto mesclado do release>` sem erros: nada de `AD_ID`, `ACCESS_ADSERVICES_*` nem permissões sensíveis.
- [ ] Teste manual offline (README, "Validação offline") e com internet usando o APK de release num aparelho real.

## 2. Revisão jurídica **(você)**

O código aplica o tratamento mais restritivo, mas **conformidade jurídica não pode ser presumida**. Peça a um especialista para revisar, considerando LGPD, ECA, COPPA, GDPR/GDPR-K e as políticas Google Play Famílias e AdMob:

- [ ] A decisão de **não** ter tela de idade e tratar todos como crianças.
- [ ] A conclusão de que não é preciso consentimento parental verificável, porque o app não coleta dados pessoais e os anúncios são contextuais, não personalizados e marcados como infantis.
- [ ] O texto da política de privacidade e o contato do responsável.
- [ ] As respostas de Segurança dos dados abaixo.

## 3. Play Console

**Público-alvo e conteúdo**
- [ ] Faixas etárias: marcar todas as do público real (por exemplo, 6–8, 9–12, 13–15, 16–17 e 18+). Isso inclui o app no programa Famílias.
- [ ] "O app pode atrair crianças?" Sim.
- [ ] Anúncios: **Sim, contém anúncios**.
- [ ] Política de privacidade: a URL publicada.
- [ ] Permissões: o app não usa o ID de publicidade (declarar que **não** usa `AD_ID`).
- [ ] Classificação de conteúdo (IARC): app educativo, sem violência, sem compras, sem interação entre usuários, sem compartilhamento de localização.
- [ ] Apps governamentais / financeiros / de saúde: não se aplica.

**Segurança dos dados** (baseado no [guia do Google para o SDK de anúncios](https://developers.google.com/admob/android/privacy/play-data-disclosure); confira se o guia mudou)

| Pergunta | Resposta |
|---|---|
ok | Coleta ou compartilha dados? | Sim (pelo SDK de anúncios do Google) |
ok | Dados coletados pelo app em si | Nenhum dado pessoal sai do aparelho |
| Tipos coletados pelo SDK | Localização aproximada (pelo IP), Informações e desempenho do app (diagnóstico), Atividade no app (interações com anúncios), IDs do dispositivo ou outros IDs (ID do conjunto de apps) |
| Finalidade | Publicidade, prevenção de fraudes, análise do anúncio |
| Compartilhado com terceiros? | Sim, com o Google, para publicidade |
| Criptografado em trânsito? | Sim |
| O usuário pode pedir exclusão? | Sim: Configurações > Apagar meus dados (dados locais) e política do Google para os dados do Google |
| Segue a Política para Famílias? | Sim |

**Ficha da loja**

- Nome: `Periodic Table Explorer`
- Descrição curta (pt-BR): `Tabela periódica interativa e quiz de química, offline, em 10 idiomas.`
- Descrição curta (en): `Interactive periodic table and chemistry quiz, offline, in 10 languages.`
- Descrição completa (pt-BR):

  > Explore os 118 elementos químicos numa tabela periódica colorida e interativa. Toque num elemento para ver massa atômica, configuração eletrônica, propriedades físicas e textos sobre onde ele aparece, para que serve e curiosidades do dia a dia.
  >
  > Teste o que aprendeu no Quiz dos Elementos, com três níveis, cronômetro opcional, explicação a cada resposta e estatísticas do seu progresso.
  >
  > • Funciona sem internet
  > • 10 idiomas
  > • Busca por nome, símbolo ou número e filtros por família e estado físico
  > • Favoritos, tema claro e escuro, layout para tablets
  > • Dados científicos da IUPAC, do NIST e do PubChem
  >
  > Adequado para todas as idades. Os anúncios são sempre não personalizados e adequados para crianças, e nunca aparecem durante as perguntas.

- Descrição completa (en):

  > Explore all 118 chemical elements in a colorful, interactive periodic table. Tap an element to see its atomic mass, electron configuration, physical properties and texts about where it is found, what it is used for and everyday curiosities.
  >
  > Test what you learned in the Element Quiz, with three levels, an optional timer, an explanation after every answer and statistics of your progress.
  >
  > • Works offline
  > • 10 languages
  > • Search by name, symbol or number, and filter by family and state
  > • Favorites, light and dark themes, tablet layout
  > • Scientific data from IUPAC, NIST and PubChem
  >
  > Suitable for all ages. Ads are always non-personalized and child-appropriate, and never appear during questions.

- [ ] **(você)** Ícone 512×512, imagem de destaque 1024×500 e capturas de tela de celular e tablet (podem ser feitas no emulador com o APK de release).
- [ ] Categoria: Educação. Marcar "Professor aprovado" só se o app for avaliado pelo programa.

## 4. Envio

1. `./gradlew bundleRelease` com a chave configurada.
2. Play Console > Teste interno > criar versão > enviar `app/build/outputs/bundle/release/app-release.aab`.
3. Testar a versão interna num aparelho real (com e sem internet).
4. Promover para produção.

## Critérios de aceite da especificação

| ID | Critério | Onde está |
|---|---|---|
| AC01–AC02 | Kotlin nativo, abre e compila no Android Studio | todo o projeto; CI compila em cada PR |
| AC03–AC06 | 118 elementos, detalhes, busca e filtros offline | `presentation/screens/periodic_table`, `element_details`, `domain/model/ElementSearch` |
| AC07–AC10 | Quiz, pontuação, estatísticas e favoritos persistidos | `domain/quiz`, `presentation/screens/quiz_*`, Room |
| AC11–AC13 | 10 idiomas, automático e manual | `res/values-*`, `assets/elements/i18n`, `localization/AppLocales` |
| AC14–AC15 | Celular e tablet | layout de dois painéis a partir de 840 dp |
| AC16–AC17 | AdMob funcional, sem internet nada bloqueia | `ads/manager/AdsManager`, `ChildAdsScenariosTest` |
| AC18 | Banco local persistente | Room + DataStore |
| AC19–AC22 | Privacidade, consentimento, revogação, tratamento infantil | `ads/consent`, `ads/child_safety`, Configurações > Privacidade |
| AC23–AC25 | SDK compatível com Famílias, identificadores, conteúdo por idade | só Google Mobile Ads SDK, `AD_ID` removido, classificação G |
| AC26 | APK e AAB | `assembleRelease` e `bundleRelease` no CI |
