# Tema

Peças comuns dos apps Android do Yago, no estilo dos apps de sistema da One UI, para todos puxarem do mesmo lugar:
valores do guia, tema Compose, componentes, vidro fosco e ícones comuns. Segue o *Guia de design dos apps Android*
(site da Samsung primeiro, números do guia oficial de 2019 onde o site não dá, Galeria onde os dois ficaram para trás).
Nenhuma arte ou código da Samsung entra aqui.

## Partes

| Pasta | Projeto Gradle | O que leva | Quem usa |
|---|---|---|---|
| `valores/` | `:tema-valores` | Cores fixas, tamanhos de texto, medidas e regras do guia, em Kotlin puro, sem Compose | Todos, inclusive a Câmera |
| `ui/` | `:tema-ui` | `Tema`, componentes, vidro (Haze) e ícones comuns | Apps em Compose |
| `amostra/` | `:amostra` | App que mostra cada peça em claro e escuro e tira os prints no CI | Só este repositório |

### Componentes (`com.tema.yrrc`)

- **Tema:** `Tema { }` com a paleta dinâmica para o destaque e os tons fixos do guia para fundo, cartões e texto; fonte do sistema.
- **Cabeçalho:** `BarraTopo` (40 sp aberto, 19 sp recolhido, até 3 botões soltos: ações da tela, lupa, três pontos; o que não cabe vai para o menu), `CabecalhoTitulo`, `EspacoRolagem`, `rememberListaComCabecalho` (lembra aberto ou recolhido), `TopoSelecao`, `LinhaDeBotoes`.
- **Barra de baixo:** `BarraPilula` no padrão da Galeria (60 dp, aba de 77 dp, indicador de 85 × 45 dp, rótulo de 11 sp, cinza neutro), `Modifier.noPe()`, `espacoDaBarra()`.
- **Seleção:** `BarraAcoes` (até 5; com mais, 4 + Mais), `Marca`, `MarcarTudo`.
- **Listas:** `Cartao`, `Divisoria`, `RotuloSecao`, `TituloGrupo`, `Linha`, `LinhaChave`, `Chave`, `GrupoOpcoes`, `LinhaRadio`, `Vazio`.
- **Botões:** `BotaoIcone` (segurar mostra o nome), `Pilula`, `BotaoPilula`, `BotaoTexto`, `Abas`.
- **Janelas:** `Menu`, `ItemMenu`, `BotaoMenu` (ordem do guia, com a linha pontilhada antes de Configurações ou Sobre), `Folha`, `ItemFolha`, `OpcoesDaLista`, `Dialogo`.
- **Pesquisa:** `TelaPesquisa` (recentes com X e "Limpar histórico", sugestões, autocompletar), `CampoBusca`, `Busca` (sem acento, palavras em qualquer ordem), `rememberHistoricoBusca`.
- **Sobre:** `TelaSobre`, `TelaLicencas`.
- **Vidro:** `Modifier.vidro`, `fonteVidro`, `LocalVidro`, `AtrasDoVidro`, `vidroDeJanela`, `CoresNoVidro`, `Pontilhado`.
- **Ícones:** `Desenho`, `Traco`, `Icone`, `IconeVivo` e `Icones` (voltar, fechar, lupa, três pontos, ordenar, marcar, compartilhar, excluir, informações e outros). Grade de 24, traço 1,6, pontas redondas, cantos vivos. Gerados por `scripts/icones.py`; a folha está em `docs/icones.png`.

![Prévia da amostra nos temas claro e escuro](docs/previa.png)

Prints de todas as telas da amostra, nos dois temas, ficam no branch `prints-ci` a cada push no `main`.

## Como um app usa

1. Na raiz do app: `git submodule add https://github.com/Yago-Roberto/Tema.git tema`
2. No `settings.gradle.kts` do app, depois dos `include`: `apply(from = "tema/incluir.gradle.kts")`
3. No `build.gradle.kts` da raiz do app, junto dos outros plugins: `alias(libs.plugins.android.library) apply false`
   (com `android-library = { id = "com.android.library", version.ref = "agp" }` no catálogo).
4. No `app/build.gradle.kts`: `implementation(project(":tema-ui"))`, ou só `project(":tema-valores")` sem Compose.
5. No CI do app: `actions/checkout` com `submodules: true` (repositório privado também precisa de um token com acesso a este).

Cada app fica preso a uma versão do tema e só muda quando o ponteiro do submódulo for atualizado
(`git submodule update --remote tema` e commit). O que é de cada app (telas, textos, ícones próprios, teclas da
Calculadora, visor da Câmera) continua no app.

As versões de AGP, Kotlin, Compose (BOM 2026.12.00) e Haze (2.3.0) seguem as dos apps; o tema pede `minSdk` 31.

## Licença

Apache License 2.0, copyright (C) 2026 Yago Roberto Reis Costa. Ver `LICENSE`. Entra tanto nos apps Apache quanto nos
GPL. Usa AndroidX e Jetpack Compose (Apache 2.0, The Android Open Source Project) e Haze (Apache 2.0, Chris Banes).
