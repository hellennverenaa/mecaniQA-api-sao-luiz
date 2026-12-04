package br.com.mecaniQA.api.mapper;

import br.com.mecaniQA.api.dto.PecaRequestDTO;
import br.com.mecaniQA.api.dto.PecaResponseDTO;
import br.com.mecaniQA.api.model.Peca;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class PecaMapper {

    public Peca toModel(Long codigo, PecaRequestDTO dto, LocalDateTime agora) {
        return new Peca(
                codigo,
                dto.getNome(),
                dto.getCodigoBarras(),
                dto.getFornecedorMarca(),
                dto.getQuantidadeEstoque(),
                dto.getPrecoCusto(),
                dto.getPrecoVenda(),
                dto.getCategoria(),
                dto.getTamanho(),
                dto.getCor(),
                agora,
                agora
        );
    }

    public PecaResponseDTO toResponse(Peca peca) {
        return new PecaResponseDTO(
                peca.getCodigo(),
                peca.getNome(),
                peca.getCodigoBarras(),
                peca.getFornecedorMarca(),
                peca.getQuantidadeEstoque(),
                peca.getPrecoCusto(),
                peca.getPrecoVenda(),
                peca.getCategoria(),
                peca.getTamanho(),
                peca.getCor(),
                peca.getDataCadastro(),
                peca.getDataAtualizacao()
        );
    }
}
