package br.com.mecaniQA.api.mapper;

import br.com.mecaniQA.api.dto.ItemPedidoPecaResponseDTO;
import br.com.mecaniQA.api.dto.PedidoPecasRequestDTO;
import br.com.mecaniQA.api.dto.PedidoPecasResponseDTO;
import br.com.mecaniQA.api.model.ItemPedidoPeca;
import br.com.mecaniQA.api.model.PedidoPecas;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PedidoPecasMapper {

    public PedidoPecas toModel(Long codigo, PedidoPecasRequestDTO dto) {
        return new PedidoPecas(codigo, dto.getStatus(), new ArrayList<>());
    }

    public PedidoPecasResponseDTO toResponse(PedidoPecas pedido) {
        List<ItemPedidoPecaResponseDTO> itens = pedido.getItens() == null
                ? List.of()
                : pedido.getItens().stream()
                        .map(this::toItemResponse)
                        .toList();

        return new PedidoPecasResponseDTO(
                pedido.getCodigo(),
                pedido.getStatus(),
                itens
        );
    }

    private ItemPedidoPecaResponseDTO toItemResponse(ItemPedidoPeca item) {
        return new ItemPedidoPecaResponseDTO(
                item.getPeca().getCodigo(),
                item.getQuantidade()
        );
    }
}
