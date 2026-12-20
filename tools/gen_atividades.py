#!/usr/bin/env python3
"""Gera assets/js/atividades.js a partir da lista do app Android (fonte única)."""
import json, pathlib
raiz = pathlib.Path(__file__).resolve().parent.parent
csv = raiz / "android/app/src/main/assets/listaDeTarefas.csv"
itens = [l.replace("\ufeff", "").strip() for l in csv.read_text(encoding="utf-8").splitlines()]
itens = [i for i in itens if i]
assert len(itens) == len(set(itens)), "há atividades repetidas"
js = ("// Gerado por tools/gen_atividades.py a partir de android/app/src/main/assets/listaDeTarefas.csv.\n"
      "// Não edite à mão: altere o CSV e rode o script.\n"
      "window.ATIVIDADES = " + json.dumps(itens, ensure_ascii=False, indent=0) + ";\n")
(raiz / "assets/js/atividades.js").write_text(js, encoding="utf-8")
print(len(itens), "atividades")
