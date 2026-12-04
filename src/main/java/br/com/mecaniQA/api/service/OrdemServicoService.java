package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.dto.AtualizarStatusOrdemServicoDTO;
import br.com.mecaniQA.api.dto.OrdemServicoRequestDTO;
import br.com.mecaniQA.api.dto.OrdemServicoResponseDTO;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.RecursoNaoEncontradoException;
import br.com.mecaniQA.api.mapper.OrdemServicoMapper;
import br.com.mecaniQA.api.model.OrdemServico;
import br.com.mecaniQA.api.repository.OrdemServicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrdemServicoService {

    private final OrdemServicoRepository repository;
    private final OrdemServicoMapper mapper;

    public OrdemServicoService(OrdemServicoRepository repository, OrdemServicoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public OrdemServicoResponseDTO criar(OrdemServicoRequestDTO dto) {
        if (dto == null || dto.getStatus() == null) {
            throw new DadosInvalidosException("Status da ordem de serviço não informado");
        }

        OrdemServico ordem = mapper.toModel(null, dto);
        return mapper.toResponse(repository.save(ordem));
    }

    @Transactional
    public OrdemServicoResponseDTO atualizarStatus(Long codigo, AtualizarStatusOrdemServicoDTO dto) {
        if (dto == null || dto.getStatus() == null) {
            throw new DadosInvalidosException("Status da ordem de serviço não informado");
        }

        OrdemServico ordem = repository.findById(codigo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ordem de serviço não encontrada"));
        ordem.setStatus(dto.getStatus());

        return mapper.toResponse(repository.save(ordem));
    }
}
