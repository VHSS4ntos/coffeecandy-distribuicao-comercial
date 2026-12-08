# Sistema de Distribuição e Representação Comercial

Projeto final da disciplina de **Programação Orientada a Objetos** — **UTFPR Campus Santa Helena** (Equipe **CoffeeCandy**).

## Tecnologias Utilizadas
- **Java 17**
- **Swing + JCalendar (`JDateChooser`)** para interface gráfica desktop
- **H2 Database (modo embarcado em arquivo)** via **JDBC**
- **Maven** (`maven-shade-plugin` para geração de `.jar` executável único)

## Arquitetura em Camadas
- `model` e `model.dto`: Entidades de domínio (`Entidade`, `EntidadeCadastral`, `Pessoa`, `Endereco`, `Setor`, `Representante`, `Cliente`, `Fornecedor`, `Produto`, `Pedido`, `ItemPedido`, `StatusPedido`) e DTOs (`FiltroPedido`, `LinhaFaturamento`, `TipoAgrupamento`).
- `dao` e `dao.jdbc`: Contratos genéricos (`GenericDAO`, `CadastroDAO`) e implementações JDBC isoladas com controle transacional e inicialização automática de `schema.sql` e `dados-exemplo.sql`.
- `service`: Regras de negócio, validações de formulário, unicidade, CPF/CNPJ, vínculo territorial entre representante e cliente e ciclo de status dos pedidos (`CadastroService`, `PedidoService`, `RelatorioService`).
- `controller`: Controladores MVC que desacoplam as telas das camadas inferiores.
- `view`: Painéis e diálogos Swing reutilizáveis (`PainelCadastroBase`, `DialogFormularioBase`, `PainelPedidos`, `DialogPedido`, `PainelRelatorioFaturamento`, `PainelInicio`, `TelaPrincipal`).

## Preenchimento automático de endereço pelo CEP

Os formulários de **Cliente** e **Fornecedor** consultam o **ViaCEP** assim que o CEP fica completo (8 dígitos) ou quando o usuário pressiona Enter. Logradouro, bairro, cidade e UF são preenchidos automaticamente; apenas o **número** continua sendo digitado manualmente.

- O ViaCEP é **gratuito e não exige chave de API** (`https://viacep.com.br/ws/{cep}/json/`).
- A consulta roda em segundo plano (`SwingWorker`), sem travar a janela.
- É necessária conexão com a internet. Se o serviço estiver indisponível, o sistema avisa e permite preencher o endereço manualmente.
- A integração fica em `service/ConsultaCepService`, `controller/CepController` e `view/util/BuscaCepUI`.

## Como Compilar e Executar

### Executar pelo script (Linux/macOS)
```bash
./executar.sh            # compila se necessário e abre o sistema
./executar.sh --rebuild  # força recompilação antes de abrir
```
O script usa o `java` do PATH e o jar em `target/distribuicao-comercial.jar`, recompilando automaticamente quando o código-fonte for mais recente que o jar.

### Executar pelo script (Windows)
```bat
executar.bat            :: compila se necessário e abre o sistema
executar.bat --rebuild  :: força recompilação antes de abrir
```
Também pode ser aberto com duplo clique. O script usa `mvnw.cmd` e o `java` do PATH.

### Executar o `.jar` empacotado (com todas as dependências)
```powershell
.\mvnw.cmd clean package
java -jar target\distribuicao-comercial.jar
```

### Executar diretamente via Maven
```powershell
.\mvnw.cmd exec:java
```

### Executar os testes automatizados (JUnit 5)
```powershell
.\mvnw.cmd test
```
No Linux/macOS, use `sh mvnw test` (o wrapper ainda não tem permissão de execução no repositório).

> Na primeira execução, o sistema cria automaticamente o banco H2 na pasta `./dados/` e carrega os registros iniciais de exemplo.
