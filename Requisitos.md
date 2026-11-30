# Documento de requisitos · Gestão de encomendas condominiais

A II Unidade fornece o painel MVP, as estórias e as referências de interface. A III Unidade fornece a estrutura de artefatos e pede a demonstração de dois casos de uso no protótipo executável. A demonstração adota UC01 e UC05. As pontuações GUT abaixo são estimativas propostas para este protótipo.

## Painel MVP

| Dimensão | Escopo |
| --- | --- |
| É | Sistema de gestão das encomendas que chegam à portaria de um condomínio residencial. |
| Faz | Registra o recebimento, mantém a lista de pendências, gera avisos internos e registra retirada, devolução e cancelamento. |
| É externo ao MVP | Administração geral do condomínio, comércio eletrônico, transporte e controle físico de acesso. |
| Está fora do fluxo | Rastreamento externo, pagamentos e envio por e-mail, SMS ou WhatsApp. |

## Estórias e matriz GUT

A prioridade corresponde ao produto de gravidade, urgência e tendência, em escalas de 1 a 5. Empates preservam a ordem do fluxo.

| ID | Estória | G | U | T | Total |
| --- | --- | ---: | ---: | ---: | ---: |
| EU01 | Como portaria, quero registrar a chegada e o destinatário. | 5 | 5 | 5 | 125 |
| EU05 | Como portaria, quero confirmar quem retirou a encomenda e quando. | 5 | 5 | 4 | 100 |
| EU02 | Como portaria, quero localizar pendências por unidade ou busca. | 4 | 5 | 4 | 80 |
| EU03 | Como morador, quero consultar encomendas destinadas a mim. | 4 | 4 | 4 | 64 |
| EU04 | Como morador, quero ver os avisos de novas encomendas. | 4 | 4 | 3 | 48 |
| EU06 | Como administrador ou portaria, quero consultar as alterações de uma encomenda. | 4 | 3 | 3 | 36 |

## Protótipos de baixa resolução

```text
Portaria · EU01 e EU02
┌─────────────────────────────────────────────────────┐
│ Painel       [Recebidas] [Pendentes] [Retiradas]     │
│ Buscar por código ou unidade      [Nova encomenda] │
│ Código | Unidade | Morador | Situação | [Detalhes]  │
│ Nova: [Unidade] [Morador] [Transportadora]           │
│       [Rastreio] [Descrição]              [Salvar]  │
└─────────────────────────────────────────────────────┘

Morador · EU03 e EU04
┌─────────────────────────────────────────────────────┐
│ Painel   Minhas encomendas   Notificações           │
│ Código | Unidade | Recebimento | Situação           │
│ Nova encomenda recebida          [Ver encomenda]    │
│                                  [Marcar como lidas]│
└─────────────────────────────────────────────────────┘

Detalhe · EU05 e EU06
┌─────────────────────────────────────────────────────┐
│ ENC-000001                      Aguardando retirada │
│ Unidade | Morador | Recebido em | Recebido por       │
│ [Operação] [Pessoa] [Observação]       [Confirmar]  │
│ Histórico: data, ação, funcionário e responsável    │
└─────────────────────────────────────────────────────┘
```

## Casos de uso

```mermaid
flowchart LR
    P[Portaria]
    M[Morador]
    A[Administrador]
    subgraph Sistema
      UC01([UC01 Registrar recebimento])
      UC02([UC02 Consultar pendências])
      UC03([UC03 Consultar minhas encomendas])
      UC04([UC04 Consultar e marcar avisos])
      UC05([UC05 Confirmar retirada])
      UC06([UC06 Consultar histórico])
      UC07([UC07 Registrar devolução ou cancelamento])
    end
    P --- UC01 & UC02 & UC05 & UC06 & UC07
    M --- UC03 & UC04
    A --- UC06
```

| Caso | Início e cenário principal | Pós-condição e caminhos alternativos |
| --- | --- | --- |
| UC01 / EU01 | A portaria autenticada abre o registro, escolhe unidade e morador e informa a transportadora. A API valida unidade ativa e vínculo e grava Encomenda, Eventos e Notificação na mesma transação. | O código é exibido com a situação Aguardando retirada. Campos inválidos, morador sem vínculo ou unidade inativa impedem o registro. |
| UC02 / EU02 | A portaria consulta o painel de pendências e pode pesquisar por unidade, código, morador ou transportadora. | A lista mostra as pendências encontradas. Uma busca sem resultados exibe o estado vazio. |
| UC03 / EU03 | O morador autenticado abre as encomendas para consultar a situação e os dados de cada objeto destinado a si. | O detalhe é exibido. Um código ausente ou pertencente a outro morador retorna 404. |
| UC04 / EU04 | O morador abre os avisos da sua conta, pode visitar a encomenda e registrar a leitura dos avisos exibidos. | Os avisos lidos deixam de compor o indicador. Uma caixa vazia informa a ausência de avisos. |
| UC05 / EU05 | A portaria autenticada abre uma encomenda pendente e identifica quem a retira. A API transiciona a Encomenda para Retirada, grava um Evento com autor e data e cria o aviso ao morador. | O item sai das pendências. Pessoa ausente gera erro de validação. Uma segunda confirmação retorna conflito e preserva o histórico original. |
| UC06 / EU06 | A portaria ou a administração abre uma encomenda e consulta os Eventos em ordem de registro. | O histórico apresenta datas, autores, ação e demais dados registrados. Um código ausente retorna 404. |
| UC07 | A portaria abre uma pendência, escolhe devolução ou cancelamento e informa o motivo. Para devolução, identifica quem recebeu o objeto. | O item sai das pendências e a operação fica no histórico. Dados incompletos ou item encerrado impedem a ação. |

## Classes de domínio

```mermaid
classDiagram
    class Unidade {
      codigo
      ativa
    }
    class Usuario {
      nome
      login
      perfil
    }
    class Encomenda {
      id
      transportadora
      rastreio
      descricao
      estado
      recebidoEm
      encerradoEm
    }
    class Evento {
      momento
      tipo
      responsavel
      observacao
    }
    class Notificacao {
      momento
      mensagem
      lida
    }
    Unidade "0..*" -- "0..*" Usuario : vínculo de moradia
    Unidade "1" -- "0..*" Encomenda
    Usuario "1" -- "0..*" Encomenda : destinatário
    Usuario "1" -- "0..*" Encomenda : recebido por
    Encomenda "1" *-- "1..*" Evento
    Usuario "1" -- "0..*" Evento : autor
    Encomenda "1" *-- "1..*" Notificacao
    Usuario "1" -- "0..*" Notificacao : destinatário
```

## Transições e critérios de aceite

| Origem | Ação | Destino |
| --- | --- | --- |
| Entrada | Registrar com vínculo válido | Aguardando retirada |
| Aguardando retirada | Confirmar com pessoa identificada | Retirada |
| Aguardando retirada | Devolver com motivo e pessoa identificada | Devolvida |
| Aguardando retirada | Cancelar com motivo | Cancelada |

- A rastreabilidade pode ser verificada pelos registros de encomenda e evento, que associam data, estado e funcionário.
- A lista de pendências usa o estado persistido e permite busca por unidade.
- A criação da encomenda e do aviso ao destinatário pertence à mesma transação.
- Os estados de encerramento são terminais. A atualização exige o estado pendente, inclusive quando duas requisições chegam simultaneamente.
- O protótipo usa unidades, vínculos e contas demonstrativas provisionadas na inicialização. O acesso do morador é limitado aos objetos em que ele é o destinatário.
