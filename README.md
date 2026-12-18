# seloGeo — auditoria de audiência para portais

Ferramenta própria de medição de audiência para os portais dos associados.
O valor não está em contar acessos — qualquer ferramenta conta. Está em
dizer de onde veio cada acesso com confiança suficiente para sustentar uma
conversa com o anunciante.

## O problema que motivou o projeto

O caminho usado hoje guarda apenas o **nome** da cidade e, na hora do
relatório, procura esse nome num mapa. Então um acesso vindo de Virgínia,
em Minas Gerais, vira "Virginia, Estados Unidos" — e o associado entrega ao
anunciante um relatório que diz que ele tem leitores no exterior.

A base de geolocalização devolve um registro completo: país, estado,
município e um **código único** para o município. O erro não está na base,
está em descartar esse registro e guardar só o nome.

A correção é a regra que atravessa o projeto inteiro:

> Guarde o registro de localização por inteiro. Consulte sempre pelo código.
> O nome existe só para exibir na tela.

## Como funciona

Um trecho de JavaScript no site do associado envia cada página aberta para
o coletor. O coletor carimba o que só o servidor sabe — o IP real e o
horário — e publica na fila. O processador resolve a localização e grava. O
relatório lê contagens já prontas.

A coleta é por JavaScript, e não por chamada do servidor do associado, por
dois motivos: robô em geral não executa JavaScript, o que filtra tráfego
não-humano de graça; e garante que todos os associados sejam medidos pelo
mesmo critério, seja o site WordPress, Java ou .NET.

## Os três serviços

| Serviço | O que faz | Estado |
|---|---|---|
| `coletor` | Recebe o acesso, valida a chave do portal, publica na fila | Escrito, em teste |
| `processador` | Lê a fila, resolve a localização, grava e agrega | Não iniciado |
| `relatorio` | API de leitura para o painel | Não iniciado |

Cada um é um projeto Maven independente. **Não há módulo comum nem pom pai**,
de propósito: o contrato entre eles é a mensagem JSON, não uma classe Java
compartilhada. Com um módulo comum, mudar um campo obrigaria a recompilar e
reimplantar os dois lados, e eles deixariam de ser independentes.

## As três camadas de dados

A separação entre elas é o produto.

**`auditoriaAcessoBruto`** — o acesso exatamente como chegou, com o IP.
Nunca é alterado. É o registro original que defende o número do associado se
um anunciante questionar meses depois.

**`auditoriaAcesso`** — o mesmo acesso com a localização resolvida e guardada
por inteiro: país, UF, código e nome do município, latitude, longitude e o
raio de precisão declarado pela base. Guarda também a versão da base usada —
sem isso não há como explicar por que o mesmo IP deu resultado diferente em
janeiro e em março.

**`auditoriaAgregadoDiario`** e **`auditoriaAgregadoVisitanteDiario`** —
contagens prontas por dia. São duas tabelas porque **página aberta e pessoa
são números diferentes**: acessos somam entre linhas, pessoas não. Quem abriu
no celular de manhã e no computador à noite aparece duas vezes, e somar conta
a mesma pessoa duas vezes.

## Rodando localmente

Sobe a infraestrutura e roda o coletor pela IDE:

```bash
docker compose up -d kafka sqlserver portal-teste
```

No SQL Server (`localhost,1433`, usuário `sa`, marcar *Trust server
certificate*):

```sql
CREATE DATABASE seloGeo;
```

Depois, nesta ordem: `esquema/auditoria_portais_estrutura.sql` e
`esquema/dados-de-teste.sql`. O segundo termina com um SELECT que deve
devolver o portal de teste — se voltar vazio, o coletor descarta tudo.

Cria o tópico com a retenção acordada:

```bash
docker compose exec kafka /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server localhost:19092 --create \
  --topic auditoria.acesso.bruto --partitions 3 --replication-factor 1 \
  --config retention.ms=604800000
```

Roda o `coletor` pela IDE, deixa um consumidor olhando e abre
`http://localhost:8081`:

```bash
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:19092 --topic auditoria.acesso.bruto
```

## Decisões de projeto

**O coletor nunca faz o leitor esperar.** Ele está no caminho crítico do site
de outra pessoa. As chaves de portal ficam em memória, recarregadas a cada
minuto, para que nenhuma página aberta dependa do banco. O `max.block.ms` do
produtor Kafka está em 100ms, contra os 60 segundos do padrão: preferimos
perder um acesso a segurar a página de alguém.

**O coletor apenas publica, não grava.** Gravar no banco *e* publicar seria
escrita dupla — os dois lados poderiam discordar sem forma limpa de
reconciliar. Quem grava o bruto é o consumidor.

**O `X-Forwarded-For` só é lido vindo de um proxy nosso.** Esse cabeçalho é
escrito pelo cliente e pode ser forjado. Num produto de auditoria, acreditar
nele sem condição é abrir a porta para qualquer um escolher em que cidade
aparece no relatório.

**A auditoria editorial ficou de fora.** Matéria, autor e categoria vivem no
sistema interno de cada associado; só daria para preencher integrando com o
CMS de cada portal. Se um dia entrar, entra como tabela à parte ligada pela
URL, nunca como coluna nas tabelas de acesso.

## Dados pessoais

O IP é dado pessoal pela LGPD. Ele existe apenas na camada bruta, e por
prazo definido: **60 dias**. Passado o prazo, uma rotina anula o campo e a
linha permanece. Cada execução dessa rotina grava uma linha em
`auditoriaExpurgoIp` — cumprir a política é uma coisa, conseguir demonstrar
que cumpriu é outra.

A retenção do tópico Kafka é de 7 dias, deliberadamente menor que a do IP:
mensagem em fila é imutável, e IP vivo num lugar que a rotina de expurgo não
alcança tornaria a prova de expurgo uma mentira.

Para contar pessoas sem guardar o IP, cada acesso recebe um identificador
embaralhado de IP + navegador + um segredo que troca todo dia. Não dá para
voltar dele ao IP, e ele não liga um dia ao outro — de propósito. O efeito
colateral é que **não existe contagem de visitante único mensal** neste
desenho; é troca consciente de granularidade por privacidade.

## Estado atual

- Estrutura das tabelas definida e aplicada
- Coletor escrito, em teste local
- Processador e relatório não iniciados
- A medição da precisão atual — o número do "antes", que prova que a
  correção funcionou — depende de uma exportação de dados reais que está
  pendente com o cliente
