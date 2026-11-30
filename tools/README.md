# Ferramentas do port

Scripts usados para portar o código de 1.7.10 para 1.21.1. Rodam com Python 3 a partir da raiz do repositório.

| Script | O que faz |
|---|---|
| `port.py ORIGEM DESTINO` | Tradução mecânica de um arquivo (imports e nomes MCP → Mojang 1.21). Atenção: `new ResourceLocation(s)` com um argumento vira `fromNamespaceAndPath(s)`; troque à mão por `ResourceLocation.parse(s)`. |
| `fixent.py ARQUIVOS...` | Troca acessos de campo da Entity 1.7.10 (`posX`, `motionY`, `rotationYaw`, `worldObj`...) pelos métodos da 1.21. Não usar em classes que têm campos próprios com esses nomes (ex.: `DimensionalCoords`). |
| `strip.py ARQUIVO 'regex'` | Remove os métodos que não batem com a regex (construtores ficam) e deixa uma linha `// STUB(port)`. |
| `stubbody.py ARQUIVO 'nomes' 'motivo'` | Troca o corpo dos métodos pelo `// STUB(port): motivo`, mantendo a assinatura (só da classe de fora). |
| `stuberr.py 'regex de arquivo' 'motivo'` | Usa a saída do `errs.sh` e aplica o `stubbody.py` nos métodos que têm erro de compilação. |
| `errs.sh [prefixo]` | Compila e lista os erros por arquivo (`/tmp/err.txt` e `/tmp/errfull.txt`). Com prefixo, mostra os erros daquele arquivo. |
| `deps.py`, `closure.py` | Análise de dependências entre as classes do original. |

Durante o trabalho dá para pôr `options.compilerArgs += ['-Xmaxerrs', '5000'] // TEMP` dentro do bloco `tasks.withType(JavaCompile)` do `build.gradle`, para ver todos os erros. Tire antes de cada commit.
