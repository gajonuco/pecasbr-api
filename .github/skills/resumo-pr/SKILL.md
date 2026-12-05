---
name: resumo-pr
description: Redige a descrição do PR a partir do diff real e dos testes executados, usando o template de PR do repositório. Use quando o mantenedor pedir a descrição, o resumo ou o fechamento de uma tarefa pronta para PR.
---

# Resumo de PR

Produz a descrição do PR com base em evidência. O formato vem de `.github/pull_request_template.md`; esta skill diz como preenchê-lo.

## Passos
1. Reúna a evidência: `git branch --show-current`, `git log main..HEAD --oneline`, `git diff main...HEAD --stat` e, onde precisar, o diff completo. O número da issue vem do nome da branch (`feature/<nº>-<slug>`); se não houver, pergunte.
2. Leia `.github/pull_request_template.md` e preencha todas as seções, na ordem.
3. Testes: informe só o que foi executado nesta conversa, com comando e resultado. Se nada foi rodado, escreva "não executado" e ofereça rodar `./mvnw -B test`. Não cite cobertura sem relatório.
4. Impacto: compare o diff com as perguntas do template (contrato da API, área sensível, script SQL). Se uma entidade mudou, confirme o script em `docs/migrations/`.
5. Explique o que mudou e por quê. Não liste arquivo por arquivo: o diff já mostra.
6. Coloque `Closes #<nº>` na primeira seção.
7. Mostre o texto e espere aprovação. Criar ou editar o PR só se o mantenedor pedir, e a branch precisa já estar publicada por ele (`git push`).

## Cuidados
- Separe o que foi visto (diff, saída de comando) do que é inferência, e marque a inferência.
- Sem segredos, tokens ou dados pessoais no texto.
