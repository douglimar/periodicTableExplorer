# Ficha da Play Store

Tudo o que a ficha do Periodic Explorer precisa, em inglês (`en-US`), português (`pt-BR`) e espanhol (`es-ES` e `es-419`, mesmo conteúdo), na estrutura do [`fastlane supply`](https://docs.fastlane.tools/actions/supply/):

| Arquivo | Uso no Play Console | Limite |
|---|---|---|
| `title.txt` | Nome do app | 30 caracteres |
| `short_description.txt` | Descrição curta | 80 caracteres |
| `full_description.txt` | Descrição completa | 4.000 caracteres |
| `changelogs/<versionCode>.txt` | Notas da versão | 500 caracteres |
| `images/icon.png` | Ícone do app | 512×512 PNG |
| `images/featureGraphic.png` | Imagem de destaque | 1024×500 PNG |
| `images/phoneScreenshots/` | Capturas de celular | 1080×1920 |

O nome mostrado no aparelho continua `Periodic Explorer`; o nome da ficha acrescenta "Chemistry"/"Química" para ajudar na busca. Ao lançar uma versão nova, crie `changelogs/<novo versionCode>.txt`.

## Enviar

Manualmente: Play Console > Crescimento > Presença na loja > Ficha principal da loja (e a tradução em pt-BR). Ou, com uma conta de serviço configurada:

```
fastlane supply --package_name com.periodicexplorer --skip_upload_apk --skip_upload_aab
```

## Capturas de tela

As 5 imagens de `phoneScreenshots/` são **imagens de referência**: as telas foram desenhadas em HTML a partir dos textos (`res/values*/strings.xml`), dos dados (`assets/elements`) e das cores (`theme/Color.kt`) reais do app, e ficam dentro de um banner com título. Elas reproduzem o layout das telas, mas não são capturas do aparelho. Quando possível, troque-as por capturas reais (Android Studio > Running Devices > Take screenshot) passando-as pelo mesmo `generate.js`. Capturas de tablet não foram geradas; o Play aceita a ficha sem elas.

## Gerar as imagens de novo

Na raiz do repositório (precisa do Playwright com Chromium e da fonte Inter):

```
node tools/store_assets/mockups.js /tmp/shots     # telas de referência (phone/<locale>/*.png)
node tools/store_assets/generate.js /tmp/shots    # ícone, imagem de destaque e banners
rm -rf fastlane/metadata/android/es-419 && cp -r fastlane/metadata/android/es-ES fastlane/metadata/android/es-419
```

Para usar capturas reais, coloque-as em `/tmp/shots/phone/<locale>/<tela>.png` (nomes em `captions.json`) e rode só o `generate.js`.

Títulos das capturas e da imagem de destaque: `tools/store_assets/captions.json`. Ícone: `tools/store_assets/icon.svg`, o mesmo desenho de `app/src/main/res/drawable/ic_launcher_foreground.xml`.
