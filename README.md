# Aerial 🎪

O **Aerial** é um aplicativo Android nativo (Java) para organizar treinos e aulas de artes circenses: controla a fila de alunos nos aparelhos, o progresso de cada aluno em cada movimento e um acervo de movimentos aéreos com fotos e vídeos. Os dados ficam em uma planilha do Google (Google Sheets API v4).

## Funcionalidades

* **Fila:** adicionar alunos à fila de espera, reordenar (arrastar) e remover (deslizar).
* **Tabela:** matriz alunos × movimentos com o status de cada um (já fez, aprendeu, não consegue), ordenação, busca e votação de dificuldade.
* **Acervo de movimentos:** descrição por seções (montagem, desmontagem, dicas), fotos e vídeos, com links entre movimentos.
* **Galeria:** vídeos em rolagem circular.
* **Horários:** grade de oficinas (página do Canva).

## Arquitetura

MVVM com **LiveData**, organizada em camadas. As camadas `model` e `data` não dependem de telas e, em sua maior parte, nem do Android, então são testáveis na JVM.

```
com.example.ufabcirco
├── MainActivity                  abas + liga/desliga a sincronização com o ciclo de vida
├── model/                        domínio puro (imutável): Pessoa, Movimento, Postagem,
│                                 StatusMovimento, TipoMovimento, NivelDificuldade,
│                                 FilaDePessoas, CadastroDePessoas, CatalogoDeMovimentos,
│                                 OrdenacaoMovimentos, DescricaoMovimento, TextoComReferencias
├── data/                         PlanilhaRemota (interface) ← PlanilhaGoogleSheets
│                                 PlanilhaConversor (linhas ⇄ domínio), SnapshotPlanilha,
│                                 SincronizadorPlanilha (ciclo de leitura/envio), ConectividadeRede
├── viewmodel/                    CircoViewModel (coordena modelo + sincronização), EventoUnico
└── ui/
    ├── principal/                AbaPrincipal (enum), AbasPagerAdapter
    ├── fila/  tabela/  galeria/  perfil/  movimento/  horarios/  video/
    └── comum/                    Paleta, Dimensoes, CircoDialogBuilder, OutlineTextView, ...
```

## Como rodar

### Pré-requisitos
* Android Studio recente e JDK 17.
* Chave de API do Google (leitura) e conta de serviço (escrita) com acesso à planilha.

### Configuração
1. Mude `local.properties.example` para `local.properties` e preencha `API_KEY` e `google.sheets.service.key`.
2. A primeira coluna possui em suas primeiras linhas o cabeçalho (Movimento, Tipo!, Dificuldade!, Foto!, Video!, Info!, Text!, Variantes!) e após isso, segue o nome dos participantes. Nas colunas seguintes, segue o nome dos movimentos. O aplicativo é usado para tecido acrobático, mas mudando apenas a planilha, pode ser modificado para ensinar qualquer modalidade (lira, dança, ioga, trapézio, etc)

### APK
Baixe o mais recente em https://github.com/krodfer/silkApp/releases