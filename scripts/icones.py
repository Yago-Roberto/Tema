#!/usr/bin/env python3
# SPDX-License-Identifier: Apache-2.0
# Copyright (C) 2026 Yago Roberto Reis Costa
"""Gera os ícones comuns do tema: desenho próprio, no estilo de linhas finas da One UI.

Cada ícone é descrito por traços numa grade de 24x24, com traço de 1,6, pontas redondas e cantos vivos
(o mesmo desenho dos ícones da Calculadora Financeira, do Música, do Documentos e do Gerenciador, que vêm daqui).
Nada é decalcado nem copiado de arte da Samsung.

Saídas:
  ui/src/main/java/com/tema/yrrc/Icones.kt   ícones de uso geral (Compose)
  --previa ARQUIVO.png                        folha com todos eles (precisa do cairosvg)

Uso: python3 scripts/icones.py [--previa ARQUIVO.png]
"""
import argparse
import math
import pathlib

TRACO = 1.6


def _n(v):
    return f"{v:.3f}".rstrip("0").rstrip(".")


def circulo(cx, cy, r):
    return f"M{_n(cx - r)},{_n(cy)} A{_n(r)},{_n(r)} 0 1 0 {_n(cx + r)},{_n(cy)} A{_n(r)},{_n(r)} 0 1 0 {_n(cx - r)},{_n(cy)} Z"


def ret(x, y, w, h, r):
    return (f"M{_n(x + r)},{_n(y)} H{_n(x + w - r)} A{_n(r)},{_n(r)} 0 0 1 {_n(x + w)},{_n(y + r)} V{_n(y + h - r)} "
            f"A{_n(r)},{_n(r)} 0 0 1 {_n(x + w - r)},{_n(y + h)} H{_n(x + r)} A{_n(r)},{_n(r)} 0 0 1 {_n(x)},{_n(y + h - r)} "
            f"V{_n(y + r)} A{_n(r)},{_n(r)} 0 0 1 {_n(x + r)},{_n(y)} Z")


def linhas(x0, x1, ys):
    return [(f"M{_n(x0)},{_n(y)} H{_n(x1)}", "t") for y in ys]


def engrenagem():
    dentes, r_fora, r_dentro = 8, 8.4, 6.5
    passo = 2 * math.pi / dentes
    pontos = []
    for i in range(dentes):
        a = i * passo - math.pi / 2
        for da, r in ((-0.46, r_dentro), (-0.26, r_fora), (0.26, r_fora), (0.46, r_dentro)):
            pontos.append((12 + r * math.cos(a + da * passo), 12 + r * math.sin(a + da * passo)))
    return [("M" + " L".join(f"{_n(x)},{_n(y)}" for x, y in pontos) + " Z", "t"), (circulo(12, 12, 2.9), "t")]


BANDEJA = "M5,13.25 V17 A2.5,2.5 0 0 0 7.5,19.5 H16.5 A2.5,2.5 0 0 0 19,17 V13.25"

# nome no Kotlin -> (nome falado pelo leitor de tela, traços)
ICONES = {
    "Voltar": ("Voltar", [("M19,12 H5.5", "t"), ("M11,6.25 L5.25,12 L11,17.75", "t")]),
    "Avancar": ("Avançar", [("M5,12 H18.5", "t"), ("M13,6.25 L18.75,12 L13,17.75", "t")]),
    "Fechar": ("Fechar", [("M6.5,6.5 L17.5,17.5", "t"), ("M17.5,6.5 L6.5,17.5", "t")]),
    "Lupa": ("Pesquisar", [(circulo(10.75, 10.75, 6), "t"), ("M15.25,15.25 L19.5,19.5", "t")]),
    "TresPontos": ("Mais opções", [(circulo(12, 6, 1.35), "c"), (circulo(12, 12, 1.35), "c"), (circulo(12, 18, 1.35), "c")]),
    "Ordenar": ("Opções da lista", linhas(4.75, 19.25, (7,)) + linhas(4.75, 14.75, (12,)) + linhas(4.75, 10.25, (17,))),
    "Menu": ("Menu", linhas(4.75, 19.25, (7, 12, 17))),
    "Marcar": ("Concluir", [("M5.25,12.5 L9.75,17 L18.75,7.5", "t")]),
    "Compartilhar": ("Compartilhar", [(BANDEJA, "t"), ("M12,15 V4.5", "t"), ("M8,8.5 L12,4.5 L16,8.5", "t")]),
    "Excluir": ("Excluir", [("M4.5,7 H19.5", "t"),
                            ("M9.5,7 V5.5 A1.25,1.25 0 0 1 10.75,4.25 H13.25 A1.25,1.25 0 0 1 14.5,5.5 V7", "t"),
                            ("M6.5,7 L7.3,17.6 A2.25,2.25 0 0 0 9.55,19.75 H14.45 A2.25,2.25 0 0 0 16.7,17.6 L17.5,7", "t"),
                            ("M10.25,10.75 V16", "t"), ("M13.75,10.75 V16", "t")]),
    "Informacoes": ("Informações", [(circulo(12, 12, 8.5), "t"), ("M12,11 V16.5", "t"), (circulo(12, 7.85, 1.05), "c")]),
    "Alerta": ("Atenção", [("M10.4,5.1 L3.9,16.9 A1.8,1.8 0 0 0 5.5,19.6 H18.5 A1.8,1.8 0 0 0 20.1,16.9 L13.6,5.1 A1.8,1.8 0 0 0 10.4,5.1 Z", "t"),
                           ("M12,9.75 V13.5", "t"), (circulo(12, 16.4, 1), "c")]),
    "SetaDireita": ("Abrir", [("M9.5,6.5 L15,12 L9.5,17.5", "t")]),
    "SetaBaixo": ("Abrir", [("M6.5,9.5 L12,15 L17.5,9.5", "t")]),
    "SetaCima": ("Recolher", [("M6.5,14.5 L12,9 L17.5,14.5", "t")]),
    "Copiar": ("Copiar", [(ret(8.5, 8.5, 11, 11, 2.5), "t"),
                          ("M15.5,5.5 A1,1 0 0 0 14.5,4.5 H7 A2.5,2.5 0 0 0 4.5,7 V14.5 A1,1 0 0 0 5.5,15.5", "t")]),
    "Adicionar": ("Adicionar", [("M12,5 V19", "t"), ("M5,12 H19", "t")]),
    "Lista": ("Lista", [(circulo(5.6, y, 1.15), "c") for y in (7, 12, 17)] + linhas(9.25, 19, (7, 12, 17))),
    "Grade": ("Grade", [(ret(x, y, 6.25, 6.25, 1.75), "t") for y in (4.5, 13.25) for x in (4.5, 13.25)]),
    "Relogio": ("Recente", [(circulo(12, 12, 8.25), "t"), ("M12,7.75 V12 L14.9,13.75", "t")]),
    "Configuracoes": ("Configurações", engrenagem()),
    "Codigo": ("Código-fonte", [("M8,7.25 L3.75,12 L8,16.75", "t"), ("M16,7.25 L20.25,12 L16,16.75", "t"), ("M13.5,5.5 L10.5,18.5", "t")]),
    "Abrir": ("Abrir", [("M10.25,5.25 H7.5 A2.25,2.25 0 0 0 5.25,7.5 V16.5 A2.25,2.25 0 0 0 7.5,18.75 H16.5 A2.25,2.25 0 0 0 18.75,16.5 V13.75", "t"),
                        ("M14,4.75 H19.25 V10", "t"), ("M19,5 L11.75,12.25", "t")]),
    "Salvar": ("Salvar", [(BANDEJA, "t"), ("M12,4.5 V14.9", "t"), ("M8,10.9 L12,14.9 L16,10.9", "t")]),
    "Pasta": ("Pasta", [("M3.75,7.5 A2.25,2.25 0 0 1 6,5.25 H9.1 L11.35,7.5 H18 A2.25,2.25 0 0 1 20.25,9.75 V16.5 A2.25,2.25 0 0 1 18,18.75 "
                         "H6 A2.25,2.25 0 0 1 3.75,16.5 Z", "t")]),
    "Coracao": ("Favorito", [("M12,19.25 C9.1,17.25 4.5,13.9 4.5,9.75 C4.5,7.25 6.35,5.35 8.65,5.35 C10.1,5.35 11.3,6.1 12,7.3 "
                              "C12.7,6.1 13.9,5.35 15.35,5.35 C17.65,5.35 19.5,7.25 19.5,9.75 C19.5,13.9 14.9,17.25 12,19.25 Z", "t")]),
}

CABECALHO_KT = """// SPDX-License-Identifier: Apache-2.0
// Copyright (C) 2026 Yago Roberto Reis Costa
// Desenho próprio. Gerado por scripts/icones.py: não edite à mão.
package com.tema.yrrc

/** Ícones de uso geral, comuns a todos os apps. Cada app mantém os próprios desenhos à parte. */
object Icones {{
{corpo}

    /** Todos, na ordem do script, para a folha de prévia. */
    val todos: List<Pair<String, Desenho>> = listOf(
{lista}
    )
}}
"""


def kotlin():
    corpo = []
    for nome, (falado, partes) in ICONES.items():
        corpo.append(f'    val {nome} = Desenho("{falado}", listOf(')
        corpo += [f'        Traco("{d}", {0 if tipo == "c" else TRACO:g}f),' for d, tipo in partes]
        corpo.append("    ))")
    lista = [f'        "{n}" to {n},' for n in ICONES]
    return CABECALHO_KT.format(corpo="\n".join(corpo), lista="\n".join(lista))


def previa():
    col, cel = 9, 120
    alto = math.ceil(len(ICONES) / col) * cel + 40
    g = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{col * cel + 40}" height="{alto}"><rect width="100%" height="100%" fill="#F2F2F2"/>']
    for i, (nome, (_, partes)) in enumerate(ICONES.items()):
        x, y = 20 + (i % col) * cel, 20 + (i // col) * cel
        g.append(f'<g transform="translate({x + 24},{y + 10}) scale(3)">')
        for d, tipo in partes:
            g.append(f'<path d="{d}" fill="#111"/>' if tipo == "c" else
                     f'<path d="{d}" fill="none" stroke="#111" stroke-width="{TRACO}" stroke-linecap="round" stroke-linejoin="miter"/>')
        g.append(f'</g><text x="{x + cel / 2}" y="{y + 104}" font-family="DejaVu Sans" font-size="12" text-anchor="middle" fill="#666">{nome}</text>')
    return "".join(g) + "</svg>"


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--previa", type=pathlib.Path)
    args = ap.parse_args()
    raiz = pathlib.Path(__file__).resolve().parents[1]
    (raiz / "ui/src/main/java/com/tema/yrrc/Icones.kt").write_text(kotlin(), encoding="utf-8")
    if args.previa:
        import cairosvg
        cairosvg.svg2png(bytestring=previa().encode(), write_to=str(args.previa), scale=1.4)


if __name__ == "__main__":
    main()
