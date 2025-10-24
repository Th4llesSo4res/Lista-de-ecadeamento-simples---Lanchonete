import java.util.Random;

class Pedido {
    // CORREÇÃO: Tornar public static para acesso na verificação de duplicidade na ListaPedidos
    public static int contadorId = 1000;

    private int id_pedido;
    private String nome_cliente;
    private int item;
    private int quantidade;
    private double valor;
    private double valor_total;
    private String tipo;

    public Pedido(String nome_cliente, int item, int quantidade, double valor_base, String tipo) {
        this.id_pedido = ++contadorId;
        this.nome_cliente = nome_cliente;
        this.item = item;
        this.quantidade = quantidade;
        this.valor = valor_base;
        this.tipo = tipo;
        calcularValorTotal();
    }

    private void calcularValorTotal() {
        this.valor_total = this.valor * this.quantidade;
        if (this.tipo.equalsIgnoreCase("Urgente")) {
            this.valor_total *= 1.20;
        } else if (this.tipo.equalsIgnoreCase("Prioritário")) {
            this.valor_total *= 1.10;
        }
    }

    public int getId_pedido() { return id_pedido; }
    public String getNome_cliente() { return nome_cliente; }
    public double getValorTotal() { return valor_total; }
    public String getTipo() { return tipo; }
    
    public void setTipo(String tipo) {
        this.tipo = tipo;
        calcularValorTotal();
    }

    @Override
    public String toString() {
        return String.format(
            "ID: %d | Cliente: %s | Item: %d | Qtd: %d | Tipo: %s | Valor Total: R$ %.2f",
            id_pedido, nome_cliente, item, quantidade, tipo, valor_total
        );
    }
}

class No {
    Pedido dado;
    No proximo;

    public No(Pedido dado) {
        this.dado = dado;
        this.proximo = null;
    }
}

public class ListaPedidos {
    private No cabeca;
    private No cauda;
    private int tamanho;

    public ListaPedidos() {
        this.cabeca = null;
        this.cauda = null;
        this.tamanho = 0;
    }

    public int tamanhoDaLista() {
        return this.tamanho;
    }

    public boolean estaVazia() {
        return this.cabeca == null;
    }

    public Pedido obterCabeca() {
        return estaVazia() ? null : cabeca.dado;
    }

    public Pedido obterCauda() {
        return estaVazia() ? null : cauda.dado;
    }
    
    private int calcularPosicaoMedia() {
        if (tamanho <= 1) return tamanho;
        return tamanho / 2;
    }

    public boolean inserirPedido(Pedido novoPedido) {
        
        if (novoPedido.getId_pedido() < Pedido.contadorId) {
            Pedido pedidoExistente = buscarPorId(novoPedido.getId_pedido());
            if (pedidoExistente != null) {
                 System.out.println("-> DUPLICADO! ID " + novoPedido.getId_pedido() + " já existe. Pedido Rejeitado.");
                 return false;
            }
        }
        
        if (novoPedido.getTipo().equalsIgnoreCase("Urgente")) {
            return inserirNoInicio(novoPedido);
        } else if (novoPedido.getTipo().equalsIgnoreCase("Normal")) {
            return inserirNoFim(novoPedido);
        } else if (novoPedido.getTipo().equalsIgnoreCase("Prioritário")) {
            int posicao_m = calcularPosicaoMedia();
            return inserirNaPosicao(novoPedido, posicao_m);
        } else {
            return inserirNoFim(novoPedido);
        }
    }

    public boolean inserirNoInicio(Pedido dado) {
        No novoNo = new No(dado);
        if (estaVazia()) {
            cabeca = novoNo;
            cauda = novoNo;
        } else {
            novoNo.proximo = cabeca;
            cabeca = novoNo;
        }
        tamanho++;
        return true;
    }

    public boolean inserirNoFim(Pedido dado) {
        No novoNo = new No(dado);
        if (estaVazia()) {
            cabeca = novoNo;
            cauda = novoNo;
        } else {
            cauda.proximo = novoNo;
            cauda = novoNo;
        }
        tamanho++;
        return true;
    }

    public boolean inserirNaPosicao(Pedido dado, int posicao) {
        if (posicao < 0 || posicao > tamanho) {
            System.err.println("Posição de inserção inválida.");
            return false;
        }
        if (posicao == 0) return inserirNoInicio(dado);
        if (posicao == tamanho) return inserirNoFim(dado);

        No novoNo = new No(dado);
        No atual = cabeca;
        
        for (int i = 0; i < posicao - 1; i++) {
            atual = atual.proximo;
        }

        novoNo.proximo = atual.proximo;
        atual.proximo = novoNo;
        tamanho++;
        return true;
    }

    public Pedido removerDoInicio() {
        if (estaVazia()) return null;

        Pedido pedidoAtendido = cabeca.dado;
        cabeca = cabeca.proximo;
        tamanho--;

        if (estaVazia()) {
            cauda = null;
        }

        return pedidoAtendido;
    }

    public Pedido removerDoFim() {
        if (estaVazia()) return null;
        if (tamanho == 1) return removerDoInicio();

        No atual = cabeca;
        No anterior = null;

        while (atual.proximo != null) {
            anterior = atual;
            atual = atual.proximo;
        }

        Pedido pedidoCancelado = atual.dado;
        anterior.proximo = null;
        cauda = anterior;
        tamanho--;

        return pedidoCancelado;
    }

    public Pedido removerDaPosicao(int posicao) {
        if (posicao < 0 || posicao >= tamanho || estaVazia()) return null;
        if (posicao == 0) return removerDoInicio();
        if (posicao == tamanho - 1) return removerDoFim();

        No atual = cabeca;
        No anterior = null;

        for (int i = 0; i < posicao; i++) {
            anterior = atual;
            atual = atual.proximo;
        }

        Pedido pedidoCancelado = atual.dado;
        anterior.proximo = atual.proximo;
        tamanho--;

        return pedidoCancelado;
    }
    
    public Pedido cancelarAleatorio() {
        if (estaVazia()) return null;
        Random rand = new Random();
        int k = rand.nextInt(tamanho);
        
        System.out.println("-> Cancelamento de última hora na posição aleatória k = " + k);
        return removerDaPosicao(k);
    }
    

    public Pedido buscarPorId(int id) {
        No atual = cabeca;
        while (atual != null) {
            if (atual.dado.getId_pedido() == id) {
                return atual.dado;
            }
            atual = atual.proximo;
        }
        return null;
    }

    public String buscarPorPosicao(int N) {
        if (N <= 0 || estaVazia()) return "Nenhum pedido para exibir.";
        
        StringBuilder sb = new StringBuilder();
        No atual = cabeca;
        int count = 0;

        sb.append("--- Próximos ").append(Math.min(N, tamanho)).append(" Pedidos ---\n");
        
        while (atual != null && count < N) {
            sb.append(atual.dado.toString()).append("\n");
            atual = atual.proximo;
            count++;
        }
        return sb.toString();
    }

    public void imprimirLista() {
        if (estaVazia()) {
            System.out.println("A lista de pedidos está vazia.");
            return;
        }

        No atual = cabeca;
        int ordem = 1;
        System.out.println("--- Lista de Pedidos (Ordem de Atendimento) ---");
        while (atual != null) {
            System.out.println(ordem++ + ". " + atual.dado.toString());
            atual = atual.proximo;
        }
        System.out.println("----------------------------------------------");
    }
    
    public static void main(String[] args) {
        
        ListaPedidos lista = new ListaPedidos();

        System.out.println("--- 1. INSERÇÃO DE PEDIDOS (Urgente, Normal, Prioritário) ---");
        
        lista.inserirPedido(new Pedido("Ana", 1, 2, 15.0, "Normal"));
        lista.inserirPedido(new Pedido("Bruno", 2, 1, 10.0, "Normal"));
        lista.inserirPedido(new Pedido("Carla", 3, 3, 5.0, "Normal"));

        System.out.print("Tentando inserir Prioritário... ");
        lista.inserirPedido(new Pedido("Prioritario1", 4, 1, 25.0, "Prioritário"));
        System.out.println("Inserido na Posição 1.");

        System.out.print("Tentando inserir Urgente... ");
        lista.inserirPedido(new Pedido("Urgente1", 5, 2, 50.0, "Urgente"));
        System.out.println("Inserido no Início (Posição 0).");
        
        System.out.print("Tentando inserir Prioritário (m=2)... ");
        lista.inserirPedido(new Pedido("Prioritario2", 6, 1, 100.0, "Prioritário"));
        System.out.println("Inserido na Posição 2.");
        
        lista.inserirPedido(new Pedido("Urgente2", 7, 1, 75.0, "Urgente"));

        lista.imprimirLista();
        System.out.println("Tamanho atual: " + lista.tamanhoDaLista());
        System.out.println("Cabeça: " + (lista.obterCabeca() != null ? lista.obterCabeca().getNome_cliente() : "N/A"));
        System.out.println("Cauda: " + (lista.obterCauda() != null ? lista.obterCauda().getNome_cliente() : "N/A"));

        System.out.println("\n--- PICO DE DEMANDA: Inserindo 50 pedidos Normais rapidamente ---");
        for (int i = 0; i < 50; i++) {
             lista.inserirPedido(new Pedido("ClientePico" + (i+1), 1, 1, 10.0, "Normal"));
        }
        System.out.println("Total de pedidos após o pico: " + lista.tamanhoDaLista());
        
        System.out.println("\n--- 3. BUSCAR POR POSIÇÃO (Próximos 5) ---");
        System.out.println(lista.buscarPorPosicao(5));
        
        System.out.println("\n--- 2. REMOÇÕES (Atendido, Cancelamento Fim, Cancelamento K) ---");

        Pedido atendido = lista.removerDoInicio();
        System.out.println("REMOVIDO (Atendido/Início): " + atendido.getNome_cliente());
        
        Pedido canceladoFim = lista.removerDoFim();
        System.out.println("REMOVIDO (Cancelado/Fim): " + canceladoFim.getNome_cliente());
        
        Pedido canceladoPos = lista.removerDaPosicao(1);
        System.out.println("REMOVIDO (Cancelado/Posição 1): " + canceladoPos.getNome_cliente());
        
        lista.imprimirLista();
        
        int id_procurado = atendido.getId_pedido();
        System.out.println("\n--- 3. BUSCAR POR ID ---");
        Pedido pBuscado = lista.buscarPorId(id_procurado);
        System.out.println("Busca por ID " + id_procurado + ": " + (pBuscado != null ? "Encontrado - " + pBuscado.getNome_cliente() : "Não Encontrado (removido)"));
        
        System.out.println("\n--- CANCELAMENTO ALEATÓRIO (k) ---");
        Pedido canceladoAleatorio = lista.cancelarAleatorio();
        System.out.println("REMOVIDO (Cancelado Aleatório): " + (canceladoAleatorio != null ? canceladoAleatorio.getNome_cliente() : "Nenhum (Lista Vazia)"));

        lista.imprimirLista();
        System.out.println("Tamanho final: " + lista.tamanhoDaLista());
    }
}