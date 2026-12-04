package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.dto.AdicionarItemPedidoPecaDTO;
import br.com.mecaniQA.api.dto.AtualizarStatusPedidoPecasDTO;
import br.com.mecaniQA.api.dto.PedidoPecasRequestDTO;
import br.com.mecaniQA.api.dto.PedidoPecasResponseDTO;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.RecursoNaoEncontradoException;
import br.com.mecaniQA.api.mapper.PedidoPecasMapper;
import br.com.mecaniQA.api.model.ItemPedidoPeca;
import br.com.mecaniQA.api.model.Peca;
import br.com.mecaniQA.api.model.PedidoPecas;
import br.com.mecaniQA.api.repository.PecaRepository;
import br.com.mecaniQA.api.repository.PedidoPecasRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoPecasService {

    private final PedidoPecasRepository repository;
    private final PecaRepository pecaRepository;
    private final PedidoPecasMapper mapper;

    public PedidoPecasService(PedidoPecasRepository repository,
                              PecaRepository pecaRepository,
                              PedidoPecasMapper mapper) {
        this.repository = repository;
        this.pecaRepository = pecaRepository;
        this.mapper = mapper;
    }

    @Transactional
    public PedidoPecasResponseDTO criar(PedidoPecasRequestDTO dto) {
        if (dto == null || dto.getStatus() == null) {
            throw new DadosInvalidosException("Status do pedido não informado");
        }

        PedidoPecas pedido = mapper.toModel(null, dto);
        return mapper.toResponse(repository.save(pedido));
    }

    @Transactional
    public PedidoPecasResponseDTO adicionarItem(Long codigo, AdicionarItemPedidoPecaDTO dto) {
        if (dto == null || dto.getCodigoPeca() == null || dto.getQuantidade() == null ||
                dto.getQuantidade() <= 0) {
            throw new DadosInvalidosException("Peça ou quantidade inválida");
        }

        PedidoPecas pedido = repository.findByIdWithItens(codigo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado"));
        Peca peca = pecaRepository.findById(dto.getCodigoPeca())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada"));

        pedido.adicionarItem(new ItemPedidoPeca(pedido, peca, dto.getQuantidade()));
        PedidoPecas pedidoSalvo = repository.saveAndFlush(pedido);
        return mapper.toResponse(pedidoSalvo);
    }

    @Transactional
    public PedidoPecasResponseDTO atualizarStatus(Long codigo, AtualizarStatusPedidoPecasDTO dto) {
        if (dto == null || dto.getStatus() == null) {
            throw new DadosInvalidosException("Status do pedido não informado");
        }

        PedidoPecas pedido = repository.findByIdWithItens(codigo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado"));
        pedido.setStatus(dto.getStatus());

        return mapper.toResponse(repository.save(pedido));
    }
}
