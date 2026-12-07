# Controle de Gastos

Aplicativo Android desenvolvido para registrar, organizar e acompanhar despesas pessoais. Permite controlar gastos por categorias, consultar o histórico, anexar fotos de comprovantes e converter valores entre real brasileiro e dólar americano.

## O que o aplicativo faz

- Registra gastos informando nome, valor e categoria.
- Organiza despesas nas categorias Alimentação, Moradia, Transporte, Saúde, Contas e Outros.
- Salva os registros no banco de dados local, permitindo consultar os gastos posteriormente.
- Exibe os gastos organizados por categoria.
- Permite visualizar, editar e excluir gastos.
- Permite adicionar fotos como comprovantes utilizando a câmera do aparelho.
- Consulta a cotação atual do dólar pela internet.
- Converte valores entre real brasileiro (BRL) e dólar americano (USD).
- Permite utilizar o valor convertido diretamente no registro de um gasto.
- Mantém preferências do usuário salvas no dispositivo.

## Telas do aplicativo

- **Início:** permite registrar novos gastos e visualizar os totais.
- **Organizar Gastos:** apresenta os gastos separados por categorias.
- **Detalhes da Categoria:** mostra os registros de uma categoria, permitindo visualizar, editar e excluir despesas.
- **Conversor de Moedas:** consulta a cotação do dólar e realiza conversões entre real e dólar.

## Tecnologias utilizadas

- Kotlin
- Android Studio
- Jetpack Compose
- Material Design
- Navigation Compose
- Room Database
- DataStore Preferences
- Câmera do dispositivo
- API AwesomeAPI (cotação USD/BRL)

## Como executar

1. Instale o Android Studio.
2. Clone este repositório:

   ```bash
   git clone URL_DO_SEU_REPOSITORIO
   ```

3. Abra o projeto no Android Studio.
4. Aguarde a sincronização do Gradle.
5. Conecte um celular Android com a depuração USB ativada ou inicie um emulador.
6. Selecione o dispositivo e clique em **Run**.

**Observação:** é necessário ter conexão com a internet para consultar a cotação do dólar. Os dados de gastos são armazenados localmente no dispositivo.

## Armazenamento de dados

O aplicativo utiliza o Room Database para armazenar os gastos registrados, incluindo nome, valor, categoria, moeda e caminho da foto do comprovante.

O DataStore Preferences é utilizado para armazenar preferências do usuário.

## Autor

Desenvolvido como projeto semestral da disciplina de Programação para Dispositivos Móveis.

ULBRA — 2026/2
