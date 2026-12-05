---
name: nova-issue
description: Escreve o rascunho de uma issue do pecasbr-api a partir de um pedido ou de um plano aprovado, usando os templates do repositório. Use quando o mantenedor pedir para criar, escrever ou rascunhar uma issue.
---

# Nova issue

Transforma um pedido em issue pronta para revisão. O formato vem dos templates; esta skill só diz como preenchê-los.

## Passos
1. Escolha o template: `.github/ISSUE_TEMPLATE/bug.md` para defeito, `.github/ISSUE_TEMPLATE/tarefa.md` para o resto. Leia o arquivo e mantenha as seções dele.
2. Preencha com fatos. Confirme no código os caminhos e nomes que citar. O que não puder confirmar vira pergunta, não afirmação.
3. Título no imperativo, em português, até uns 70 caracteres, sem prefixo de tipo (ex.: `Validar token no webhook legado`).
4. Mantenha o escopo para um PR pequeno. Se o texto pedir mais que isso, proponha dividir em issues.
5. Mostre o rascunho completo (título e corpo) e espere aprovação.
6. Só depois de aprovado, crie a issue pelo GitHub MCP, se ele estiver disponível; senão entregue título e corpo para o mantenedor colar. Não defina responsáveis nem labels sem pedido. Informe o número da issue criada.

## Cuidados
- O repositório é público. Nunca inclua segredos, dados pessoais nem valores de configuração real.
- Para falha de segurança, descreva só o suficiente para priorizar (área e impacto, sem passo a passo de exploração) e sugira registrá-la em um aviso de segurança privado do repositório.
