# DeliveryFácil

Sistema de pedidos de delivery de comida em **Java puro** (console), feito para o Eclipse, sem nenhuma
dependência externa. Demonstra seis padrões de projeto trabalhando juntos, com princípios GRASP e
fundamentos de POO.

| Categoria        | Padrão          | Onde está                                                              |
|------------------|-----------------|------------------------------------------------------------------------|
| Criacional       | Singleton       | `auditoria/AuditLog`                                               |
| Criacional       | Factory Method  | `produto/ProductFactory` + `SnackFactory`, `DrinkFactory`, `DessertFactory` |
| Estrutural       | Facade          | `fachada/DeliveryFacade`                                               |
| Estrutural       | Proxy (proteção)| `seguranca/DeliveryProxy`                                              |
| Comportamental   | Strategy        | `pagamento/PaymentStrategy` + `PixPayment`, `CardPayment`, `CashPayment` |
| Comportamental   | Observer        | `dominio/OrderObserver` + `observador/*` (Cliente, Cozinha, Entregas, SalesReport) |

## Como executar no Eclipse

1. **File > Import > General > Existing Projects into Workspace** e escolha a pasta `DeliveryFacil`.
2. Clique com o botão direito em `src/deliveryfacil/app/Main.java > Run As > Java Application`.
3. Na tela inicial, escolha **4 - Demonstração automática** para ver os 6 padrões em ação, ou entre como
   Cliente, Funcionário ou Administrador.

Testes das regras de negócio (sem JUnit): `src/deliveryfacil/test/TesteDeRegras.java > Run As > Java Application`.

Fora do Eclipse (JDK 8+): `./executar.sh` (Linux/Mac) ou `executar.bat` (Windows).

Se os acentos aparecerem trocados no console do Eclipse: **Run > Run Configurations > Common > Encoding**
e escolha o mesmo valor em *Window > Preferences > General > Workspace > Text file encoding* (UTF-8).

## Pacotes

| Pacote       | Responsabilidade                                                       |
|--------------|------------------------------------------------------------------------|
| `app`        | Interface de console, demonstração e montagem do sistema (`Main`)      |
| `fachada`    | Interface `SistemaDelivery` e a fachada que coordena os subsistemas    |
| `seguranca`  | Perfis, permissões e o Proxy de proteção                               |
| `dominio`    | Pedido, itens, status, repositório de pedidos e contrato do Observer   |
| `produto`    | Hierarquia de produtos e as fábricas                                   |
| `pagamento`  | Estratégias de pagamento                                               |
| `observador` | Observadores (cliente, cozinha, entregas, relatório de vendas)         |
| `servico`    | Cardápio e estoque                                                     |
| `auditoria`  | Log de auditoria (Singleton)                                           |
| `excecao`    | Exceções de negócio                                                    |
| `util`       | Dinheiro (`BigDecimal`), sequência de ids, texto                       |
| `teste`      | Testes automáticos das regras                                          |

## Documentação

| Arquivo | Conteúdo |
|---------|----------|
| `docs/DeliveryFacil_Documentacao_Tecnica.docx` | Documentação técnica completa (objetivo, problema, funcionalidades, padrões, GRASP, POO, execução no Eclipse e diagramas UML) |
| `docs/uml/geral.png` | Diagrama de classes UML, visão geral |
| `docs/uml/*.png` e `*.svg` | Um diagrama por padrão (Singleton, Factory Method, Facade, Proxy, Strategy, Observer) |
