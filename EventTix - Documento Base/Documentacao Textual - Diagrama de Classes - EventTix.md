# 📋 Documentação Textual: Diagrama de Classes — EventTix

### 1. Classes de Usuário (Hierarquia)

* **`Usuario`** *(Classe Abstrata)*
* **Atributos:**
* `- id: Long`
* `- email: String`
* `- senha: String`


* **Relacionamentos:** Superclasse de `Cliente`, `Promotor` e `Administrador`.


* **`Cliente`** *(Herda de `Usuario`)*
* **Atributos:**
* `- nomeCompleto: String`
* `- cpf: String`
* `- telefone: String`
* `- dataNascimento: LocalDate`


* **Métodos:**
* `+ calcularIdade(): int`


* **Relacionamentos:** Realiza `1..*` pedidos de compra (`PedidoCompra`).


* **`Promotor`** *(Herda de `Usuario`)*
* **Atributos:**
* `- razaoSocial: String`
* `- cnpj: String`


* **Métodos:**
* `+ cadastrarEvento()`
* `+ consultarVendas()`


* **Relacionamentos:** Cadastra `1..*` eventos (`Evento`).


* **`Administrador`** *(Herda de `Usuario`)*
* **Atributos:**
* `- login: String`


* **Métodos:**
* `+ gerarRelatorioFinanceiro()`





---

### 2. Classes de Negócio (Eventos e Vendas)

* **`Evento`**
* **Atributos:**
* `- id: Long`
* `- titulo: String`
* `- dataHora: LocalDateTime`
* `- local: String`
* `- capacidadeMaxima: int`
* `- classificacaoEtaria: int`


* **Métodos:**
* `+ permitidaIdade(idade: int): boolean`


* **Relacionamentos:** Possui `1..*` lotes de ingressos (`LoteIngresso`).


* **`LoteIngresso`**
* **Atributos:**
* `- id: Long`
* `- nome: String`
* `- precoBase: BigDecimal`
* `- quantidadeDisponivel: int`


* **Métodos:**
* `+ temDisponibilidade(qtd: int): boolean`
* `+ baixarEstoque(qtd: int): void`


* **Relacionamentos:** Referenciado por `0..*` itens de pedido (`ItemPedido`).


* **`PedidoCompra`**
* **Atributos:**
* `- id: Long`
* `- dataCriacao: LocalDate`
* `- status: StatusPedido`
* `- subtotalItens: BigDecimal`
* `- taxaConveniencia: BigDecimal`
* `- valorTotal: BigDecimal`


* **Métodos:**
* `+ adicionarItem(lote: LoteIngresso, qtd: int)`
* `+ calcularTaxaConveniencia(): BigDecimal`
* `+ calcularTotal(): BigDecimal`
* `+ validarIdades(): boolean`
* `+ aprovar(): void`


* **Relacionamentos:** Contém `1..*` itens (`ItemPedido`) e possui `0..1` pagamento (`Pagamento`).


* **`ItemPedido`**
* **Atributos:**
* `- quantidade: int`
* `- subtotal: BigDecimal`


* **Métodos:**
* `+ calcularSubtotal(): BigDecimal`


* **Relacionamentos:** Gera `1..*` ingressos (`Ingresso`) e referencia `1` lote (`LoteIngresso`).


* **`Ingresso`**
* **Atributos:**
* `- id: Long`
* `- qrCode: String`
* `- impresso: boolean`
* `- utilizado: boolean`
* `- nomeParticipante: String`
* `- cpfParticipante: String`
* `- dataNascParticipante: LocalDate`


* **Métodos:**
* `+ calcularIdadeParticipante(): int`
* `+ gerarQRCode(): String`
* `+ imprimirTotem()`




* **`Pagamento`**
* **Atributos:**
* `- id: Long`
* `- valorTotalCobrado: BigDecimal`
* `- modalidade: ModalidadePagamento`
* `- statusTransacao: String`


* **Métodos:**
* `+ processarPagamento(): boolean`





---

### 3. Enumerações

* **`StatusPedido`** *(Enum)*
* `AGUARDANDO_PAGAMENTO`
* `APROVADO`
* `CANCELADO`


* **`ModalidadePagamento`** *(Enum)*
* `PIX`
* `CREDITO`
