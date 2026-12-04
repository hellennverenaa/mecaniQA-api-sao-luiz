package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.dto.PecaRequestDTO;
import br.com.mecaniQA.api.dto.PecaResponseDTO;
import br.com.mecaniQA.api.exception.DadosInvalidosException;
import br.com.mecaniQA.api.exception.RecursoNaoEncontradoException;
import br.com.mecaniQA.api.mapper.PecaMapper;
import br.com.mecaniQA.api.model.Peca;
import br.com.mecaniQA.api.repository.PecaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PecaService {

    private final PecaRepository repository;
    private final PecaMapper mapper;

    public PecaService(PecaRepository repository, PecaMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public PecaResponseDTO cadastrar(PecaRequestDTO dto) {
        validar(dto);
        Peca peca = mapper.toModel(null, dto, LocalDateTime.now());
        return mapper.toResponse(repository.save(peca));
    }

    public List<PecaResponseDTO> listar() {
        return repository.findAllByOrderByCodigoAsc().stream().map(mapper::toResponse).toList();
    }

    public PecaResponseDTO buscarPorCodigo(Long codigo) {
        Peca peca = repository.findById(codigo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada"));
        return mapper.toResponse(peca);
    }

    @Transactional
    public PecaResponseDTO atualizar(Long codigo, PecaRequestDTO dto) {
        validar(dto);
        Peca peca = repository.findById(codigo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Peça não encontrada"));

        peca.setNome(dto.getNome());
        peca.setCodigoBarras(dto.getCodigoBarras());
        peca.setFornecedorMarca(dto.getFornecedorMarca());
        peca.setQuantidadeEstoque(dto.getQuantidadeEstoque());
        peca.setPrecoCusto(dto.getPrecoCusto());
        peca.setPrecoVenda(dto.getPrecoVenda());
        peca.setCategoria(dto.getCategoria());
        peca.setTamanho(dto.getTamanho());
        peca.setCor(dto.getCor());
        peca.setDataAtualizacao(LocalDateTime.now());

        return mapper.toResponse(repository.save(peca));
    }

    @Transactional
    public void excluir(Long codigo) {
        if (!repository.existsById(codigo)) {
            throw new RecursoNaoEncontradoException("Peça não encontrada");
        }
        repository.deleteById(codigo);
    }

    private void validar(PecaRequestDTO dto) {
        if (dto == null || dto.getCodigoBarras() == null || dto.getFornecedorMarca() == null ||
                dto.getQuantidadeEstoque() == null || dto.getPrecoCusto() == null ||
                dto.getPrecoVenda() == null || dto.getCategoria() == null) {
            throw new DadosInvalidosException("Dados obrigatórios da peça não informados");
        }
    }
}
