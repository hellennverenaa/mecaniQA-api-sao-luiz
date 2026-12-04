package br.com.mecaniQA.api.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos_pecas")
public class PedidoPecas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo")
    private Long codigo;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private StatusPedidoPecas status;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("codigo ASC")
    private List<ItemPedidoPeca> itens = new ArrayList<>();

    public PedidoPecas() {
    }

    public PedidoPecas(Long codigo, StatusPedidoPecas status, List<ItemPedidoPeca> itens) {
        this.codigo = codigo;
        this.status = status;
        this.itens = itens != null ? itens : new ArrayList<>();
    }

    public void adicionarItem(ItemPedidoPeca item) {
        item.setPedido(this);
        this.itens.add(item);
    }

    public Long getCodigo() {
        return codigo;
    }

    public void setCodigo(Long codigo) {
        this.codigo = codigo;
    }

    public StatusPedidoPecas getStatus() {
        return status;
    }

    public void setStatus(StatusPedidoPecas status) {
        this.status = status;
    }

    public List<ItemPedidoPeca> getItens() {
        return itens;
    }

    public void setItens(List<ItemPedidoPeca> itens) {
        this.itens = itens != null ? itens : new ArrayList<>();
    }
}
