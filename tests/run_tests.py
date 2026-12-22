"""Testes automatizados da versão web do Tente Algo Novo (navegador real, via Playwright).

Uso:  python tests/run_tests.py            (usa o Chromium do Playwright)
      CHROME=/caminho/chrome python tests/run_tests.py
Sai com código 1 se algum teste falhar.
"""
import pathlib, functools, http.server, json, os, re, socketserver, sys, threading
from playwright.sync_api import sync_playwright
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import comum

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PORT = int(os.environ.get('PORT', '8798'))
results = []


def serve():
    class Q(http.server.SimpleHTTPRequestHandler):
        def log_message(self, *a): pass
    socketserver.TCPServer.allow_reuse_address = True
    srv = socketserver.TCPServer(('127.0.0.1', PORT), functools.partial(Q, directory=ROOT))
    threading.Thread(target=srv.serve_forever, daemon=True).start()
    return srv


def check(name, cond, info=''):
    results.append((name, bool(cond)))
    print(('  OK  ' if cond else 'FALHOU') + f'  {name}' + (f'  [{info}]' if info and not cond else ''))


# Páginas de leitura: existem, estão no sitemap, são legíveis sem JavaScript e seguem os dados do aplicativo
def _paginas_de_leitura():
    import pathlib, re as _re
    raiz = pathlib.Path(__file__).resolve().parent.parent; mapa = (raiz / 'sitemap.xml').read_text(encoding='utf-8')
    fluxo = next((raiz / '.github/workflows').glob('*.yml')).read_text(encoding='utf-8')
    for slug in ['atividades']:
        h = (raiz / slug / 'index.html').read_text(encoding='utf-8')
        texto = _re.sub(r'<[^>]+>', ' ', h[h.index('<main'):h.index('</main>')])
        check('página ' + slug + ': no sitemap, publicada e com texto no HTML', f'/{slug}/</loc>' in mapa and slug.split('/')[0] in fluxo and len(texto.split()) > 300 and h.count('<h1') == 1)
    ini = (raiz / 'index.html').read_text(encoding='utf-8')
    check('resumo do produto na página inicial', 'id="em-resumo"' in ini and 'Quanto custa' in ini)

_paginas_de_leitura()

def ler(p):
    return open(os.path.join(ROOT, p), encoding='utf-8').read()


def main():
    srv = serve()
    errors = []
    csv = [l.replace('\ufeff', '').strip() for l in ler('android/app/src/main/assets/listaDeTarefas.csv').splitlines()]
    csv = [l for l in csv if l]

    # Arquivos estáticos
    js = ler('assets/js/atividades.js')
    dados = json.loads(js[js.index('['):js.rindex(']') + 1])
    check('atividades.js igual ao CSV do Android (rode tools/gen_atividades.py)', dados == csv, f'{len(dados)} x {len(csv)}')
    check('lista sem repetições', len(set(csv)) == len(csv))
    check('total de 225 atividades', len(csv) == 225 and '225' in ler('index.html') and '225' in ler('README.md'), len(csv))
    fora = ['Escreva as histórias por trás de cada cicatriz que você tem em seu corpo', 'Liste os seus medos e crie um plano para que eles nunca se concretizem', 'Identifique hábitos que você tenha que possam estar incomodando outras pessoas', 'Identifique todas as causas de estresse na sua vida e faça uma lista', 'Crie uma lista de coisas que você detesta', 'Hoje será o seu primeiro dia sem fumar', 'Vá até um bar novo', 'Leia sobre a segunda guerra mundial', 'Faça uma refeição vendado', 'Ande descalço', 'Informe a sua família que você é doador de órgãos', 'Reflita sobre qual legado você gostaria de deixar para o mundo', 'Perdoe alguém', 'Tente ficar em silêncio a maior parte do dia', 'Não reclame de nada durante todo o dia', 'Liste as responsabilidades que você não gostaria de ter', 'Liste pontos que você sabe que pode melhorar no trabalho', 'Hoje não adicione açúcar em nada', 'Hoje não adicione sal em nada', 'Não coma carne por 1 dia']
    check('itens inadequados ao apoio em saúde mental não voltam (revisão de 21/12/2026)', not set(fora) & set(csv), set(fora) & set(csv))
    check('nenhuma atividade sugere bebida alcoólica', not any(w in l.lower() for l in csv for w in ['vinho', 'cerveja', 'cachaça']))
    textos = ''.join(ler(p) for p in ['index.html', 'assets/js/app.js', 'README.md', 'NOTICE.md', 'CHANGELOG.md'] ) + '\n'.join(csv)
    check('nenhum travessão (em dash)', '\u2014' not in textos)
    for erro in ['Vá à um', 'Pintrest', 'à pelo menos', 'Veja videos']:
        check(f'ortografia corrigida: "{erro}"', erro not in '\n'.join(csv))
    html = ler('index.html')
    ld = json.loads(re.search(r'<script type="application/ld\+json">(.*?)</script>', html, re.S).group(1))
    check('JSON-LD válido', '@graph' in ld)
    check('meta description entre 70 e 170 caracteres', 70 <= len(re.search(r'name="description" content="([^"]+)"', html).group(1)) <= 170)
    json.loads(ler('manifest.webmanifest'))
    check('manifest válido', True)

    with sync_playwright() as p:
        kw = {'executable_path': os.environ['CHROME']} if os.environ.get('CHROME') else {}
        b = p.chromium.launch(**kw)
        ctx = b.new_context(viewport={'width': 390, 'height': 844})
        ctx.route(re.compile(r'gc\.zgo\.at|goatcounter\.com'), lambda r: r.fulfill(status=200, content_type='text/javascript', body=''))
        pg = ctx.new_page()
        pg.on('pageerror', lambda e: errors.append(str(e)))
        pg.on('console', lambda m: errors.append(m.text) if m.type == 'error' else None)
        base = f'http://127.0.0.1:{PORT}/'
        pg.goto(base)
        check('tela inicial com título', pg.locator('#v-home h1').inner_text().startswith('Que tal tentar'))
        check('três cartões com texto alternativo', pg.locator('.card img[alt]').count() == 3)
        check('sem rolagem horizontal no celular', pg.evaluate('document.documentElement.scrollWidth <= innerWidth'))

        # Sortear
        pg.click('a[href="#sortear"]')
        pg.wait_for_selector('#v-sortear', state='visible', timeout=5000)
        check('abre a tela de sorteio', pg.locator('#v-sortear').is_visible())
        vistas = set()
        for _ in range(30):
            pg.click('#btSortear')
            t = pg.locator('#sorteada').inner_text()
            check_ok = t in csv
            if not check_ok:
                break
            vistas.add(t)
        check('sorteio mostra atividades da lista', check_ok)
        check('sorteio não repete (30 sorteios, 30 diferentes)', len(vistas) == 30, str(len(vistas)))
        pg.click('#btFeito')
        feita = pg.locator('#sorteada').inner_text()
        check('marcar como feita', 'Você já fez 1' in pg.locator('#progresso').inner_text())
        pg.click('.view:not([hidden]) .back')
        pg.wait_for_selector('#v-home', state='visible', timeout=5000)
        check('Voltar retorna ao início', pg.locator('#v-home').is_visible())

        # Listar
        pg.goto(base + '#listar')
        check('lista mostra todas as atividades', pg.locator('#lista li').count() == len(csv), str(pg.locator('#lista li').count()))
        check('atividade feita aparece riscada', pg.locator('#lista li.feito').count() == 1)
        pg.fill('#busca', 'musica')
        n = pg.locator('#lista li').count()
        check('busca ignora acentos', n > 0 and all('music' in __import__('unicodedata').normalize('NFD', x.lower()).encode('ascii','ignore').decode() for x in pg.locator('#lista li button.item').all_inner_texts()), str(n))
        pg.fill('#busca', '')

        # Incluir
        pg.goto(base + '#incluir')
        pg.click('#formIncluir button[type=submit]')
        check('não salva atividade vazia', 'escreva' in pg.locator('#msgIncluir').inner_text())
        pg.fill('#nova', '  Visitar a feira   de artesanato  ')
        pg.click('#formIncluir button[type=submit]')
        check('salva atividade nova', 'Salvo' in pg.locator('#msgIncluir').inner_text())
        pg.fill('#nova', 'sorria para um ESTRANHO')
        pg.click('#formIncluir button[type=submit]')
        check('recusa atividade repetida', 'já está' in pg.locator('#msgIncluir').inner_text())
        pg.fill('#nova', '<img src=x onerror=alert(1)>')
        pg.click('#formIncluir button[type=submit]')
        pg.goto(base + '#listar')
        check('atividade incluída aparece na lista', pg.locator('#lista li', has_text='Visitar a feira de artesanato').count() == 1)
        check('texto incluído não vira HTML (XSS)', pg.locator('#lista img').count() == 0)
        pg.reload()
        check('dados persistem após recarregar', pg.locator('#lista li .tag').count() == 2 and pg.locator('#lista li.feito').count() == 1)
        pg.locator('#lista li', has_text='Visitar a feira').locator('.rm').click()
        check('remover atividade própria', pg.locator('#lista li', has_text='Visitar a feira').count() == 0)
        check('atividades originais não têm botão remover', pg.locator('#lista li', has_text=csv[0]).locator('.rm').count() == 0)

        # localStorage corrompido não quebra
        pg.evaluate("localStorage.setItem('tentealgonovo_v1','{quebrado')")
        pg.goto(base + '#listar'); pg.reload()
        check('localStorage corrompido não quebra a lista', pg.locator('#lista li').count() == len(csv))

        # Sobre e copiar referência
        ctx.grant_permissions(['clipboard-read', 'clipboard-write'], origin=base.rstrip('/'))
        pg.goto(base + '#sobre')
        check('tela Sobre com CVV 188', '188' in pg.locator('#v-sobre').inner_text())
        pg.click('#btCopiar')
        pg.wait_for_timeout(200)
        clip = pg.evaluate('navigator.clipboard.readText()')
        check('copiar referência com Acesso em', clip.startswith('BOTTACIN, Wallace') and 'Acesso em:' in clip)
        check('hash desconhecido volta ao início', (pg.goto(base + '#xyz') or True) and pg.locator('#v-home').is_visible())

        comum.identidade(pathlib.Path(__file__).resolve().parent.parent, check)
        comum.toque(b, base, ['', '#listar', '#sobre', 'atividades/', 'privacidade/', 'termos/'], check)
        check('sem erros no console', not errors, '; '.join(errors[:3]))
        b.close()
    srv.shutdown()
    failed = [n for n, ok in results if not ok]
    print(f'\n{len(results) - len(failed)}/{len(results)} testes passaram')
    sys.exit(1 if failed else 0)


if __name__ == '__main__':
    main()
