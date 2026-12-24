# 0004 - Histórico de auditoria do agente de IA

## Status
Aceito

## Contexto
O administrador precisa investigar reclamações e comportamentos inesperados do agente.
O log de depuração do provedor misturava conversas ao log da aplicação, sem controle de acesso nem prazo.

## Decisão
Gravar cada interação em `tbl_auditoria_agente`, com e-mail, cartão, CPF e telefone mascarados.
Reter por 90 dias, com exclusão automática. Consulta somente por `ADMIN`, em `GET /agente/auditoria`.
O e-mail do cliente autenticado é guardado à parte, para permitir atender reclamações.
Conversas continuam proibidas no log da aplicação.

## Alternativas consideradas
- Log do provedor em nível INFO: difícil de consultar e sem controle de acesso.
- Não guardar nada: impede a investigação.

## Consequências
A aplicação passa a armazenar dados pessoais e precisa informar isso ao cliente.
O mascaramento não reconhece nomes nem endereços em texto livre.
O resultado das ações é informado pelo navegador e não comprova o que ocorreu no carrinho.
Requisições barradas pelo limite por IP ou pela validação não são gravadas.
