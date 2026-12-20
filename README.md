# Tente Algo Novo

**Aplicativo para promoção da qualidade de vida e tratamentos não farmacológicos em saúde mental na farmácia clínica.**

[![Abrir o aplicativo](https://img.shields.io/badge/abrir-aplicativo%20web-674fa3)](https://wallacebottacin.github.io/tente-algo-novo/)
[![DOI](https://zenodo.org/badge/DOI/10.5281/zenodo.25461041.svg)](https://doi.org/10.5281/zenodo.25461041)
[![Licença: GPL v3](https://img.shields.io/badge/licen%C3%A7a-GPL--3.0-blue)](LICENSE)

O Tente Algo Novo sugere atividades simples para o dia a dia: cuidar de si, se aproximar das pessoas, descobrir arte e música, se movimentar, organizar a vida. São 225 sugestões, inspiradas nas abordagens não farmacológicas em saúde mental, como a ativação comportamental. O farmacêutico clínico pode recomendar o aplicativo como apoio dentro do plano de cuidado de cada pessoa.

**Use agora, sem instalar nada:** https://wallacebottacin.github.io/tente-algo-novo/

<p align="center">
  <img src="docs/img/appPhone1.png" width="200" alt="Tela inicial">
  <img src="docs/img/appPhone2.png" width="200" alt="Sorteio">
  <img src="docs/img/appPhone3.png" width="200" alt="Lista de coisas">
  <img src="docs/img/appPhone4.png" width="200" alt="Incluir atividade">
</p>

## O que faz

- **Sortear:** mostra uma atividade surpresa. Na versão web, não repete até passar por todas.
- **Listar:** mostra todas as atividades. Na versão web, dá para buscar e marcar o que já fez.
- **Incluir:** a pessoa acrescenta as próprias atividades, que entram no sorteio.

Não há cadastro, anúncios nem coleta de dados. O que a pessoa inclui ou marca fica guardado só no aparelho.

> O Tente Algo Novo é um apoio ao bem-estar. Não faz diagnóstico, não é dispositivo médico e não substitui o acompanhamento por profissionais de saúde. Em sofrimento intenso, ligue 188 (CVV, gratuito, 24 horas) ou, em emergência, 192 (SAMU).

## Estrutura do repositório

| Pasta | Conteúdo |
|---|---|
| `android/` | App Android original (Java, Android Studio), com as correções da versão 1.1.0 |
| `android/app/src/main/assets/listaDeTarefas.csv` | **Lista de atividades**, uma por linha. É a fonte única para o Android e para a web |
| `index.html`, `assets/` | Versão web (PWA), sem dependências e sem etapa de compilação |
| `tools/gen_atividades.py` | Gera `assets/js/atividades.js` a partir do CSV |
| `tests/` | Testes automatizados da versão web (Playwright) |

A cada alteração em `main`, o GitHub Actions roda os testes, compila o app Android e publica a versão web no GitHub Pages.

## Como sugerir novas atividades

Abra uma *issue* ou um *pull request* alterando `android/app/src/main/assets/listaDeTarefas.csv` (uma atividade por linha, em português, começando por um verbo no imperativo). Depois rode `python3 tools/gen_atividades.py` para atualizar a versão web.

## Compilar o app Android

Abra a pasta `android/` no Android Studio, ou rode na linha de comando (JDK 17):

```bash
cd android
./gradlew assembleDebug
```

O APK de teste fica em `android/app/build/outputs/apk/debug/`.

## Como citar

> BOTTACIN, Wallace Entringer; BOTTACIN, Wadham Entringer; REIS, Walleri Christini Torelli; SOUZA, Thaís Teles de; MELCHIORS, Ana Carolina. **Tente Algo Novo**: aplicativo para promoção da qualidade de vida e tratamentos não farmacológicos em saúde mental na farmácia clínica. Versão 1.1.0. Recife: Lab Coral, Universidade Federal de Pernambuco, 2026. Software. DOI: 10.5281/zenodo.25461041. Disponível em: https://wallacebottacin.github.io/tente-algo-novo/.

O DOI 10.5281/zenodo.25461041 (Zenodo) aponta sempre para a versão mais recente; cada versão também tem DOI próprio no Zenodo. O arquivo [`CITATION.cff`](CITATION.cff) permite gerar a citação em APA e BibTeX pelo botão "Cite this repository" do GitHub.

## Autoria e licença

Wallace Entringer Bottacin, Wadham Entringer Bottacin, Walleri Christini Torelli Reis, Thaís Teles de Souza e Ana Carolina Melchiors. Programa de computador registrado no INPI (processo BR512025001690-5). Mantido pelo [Lab Coral](https://labcoral.org) (Laboratório de Saúde Digital e IA Aplicada à Clínica), Departamento de Ciências Farmacêuticas, Universidade Federal de Pernambuco.

Software livre sob a [GNU GPL v3 ou posterior](LICENSE), com o termo adicional de atribuição descrito em [`NOTICE.md`](NOTICE.md): versões modificadas podem ser distribuídas, desde que mantenham o crédito textual e a referência ao projeto original e deixem claro quem fez as modificações.
