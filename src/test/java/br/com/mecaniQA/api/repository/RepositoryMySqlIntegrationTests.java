package br.com.mecaniQA.api.repository;

import br.com.mecaniQA.api.model.CategoriaPeca;
import br.com.mecaniQA.api.model.ItemPedidoPeca;
import br.com.mecaniQA.api.model.OrdemServico;
import br.com.mecaniQA.api.model.Peca;
import br.com.mecaniQA.api.model.PedidoPecas;
import br.com.mecaniQA.api.model.Servico;
import br.com.mecaniQA.api.model.StatusOrdemServico;
import br.com.mecaniQA.api.model.StatusPedidoPecas;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.mysql.MySQLContainer;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class RepositoryMySqlIntegrationTests {

    private static MySQLContainer mysql;

    @Autowired
    private PecaRepository pecaRepository;

    @Autowired
    private ServicoRepository servicoRepository;

    @Autowired
    private OrdemServicoRepository ordemRepository;

    @Autowired
    private PedidoPecasRepository pedidoRepository;

    @DynamicPropertySource
    static void configurarBanco(DynamicPropertyRegistry registry) {
        if (DockerClientFactory.instance().isDockerAvailable()) {
            mysql = new MySQLContainer("mysql:8.0.36")
                    .withDatabaseName("mecaniqa")
                    .withUsername("test")
                    .withPassword("test");
            mysql.start();

            registry.add("spring.datasource.url", mysql::getJdbcUrl);
            registry.add("spring.datasource.username", mysql::getUsername);
            registry.add("spring.datasource.password", mysql::getPassword);
            registry.add("spring.datasource.driver-class-name", mysql::getDriverClassName);
        }
    }

    @AfterAll
    static void encerrarContainer() {
        if (mysql != null && mysql.isRunning()) {
            mysql.stop();
        }
    }

    @BeforeEach
    void limparBanco() {
        pedidoRepository.deleteAll();
        ordemRepository.deleteAll();
        servicoRepository.deleteAll();
        pecaRepository.deleteAll();
    }

    @Test
    void deveExecutarCrudCompletoComSpringDataJpa() {
        LocalDateTime agora = LocalDateTime.of(2026, 10, 20, 9, 0);

        Peca peca = pecaRepository.save(new Peca(
                null, "Pastilha de freio", "7890000000013", "MecaniQA", 10,
                55.0, 89.9, CategoriaPeca.FREIOS, "M", "Cinza", agora, agora
        ));
        assertThat(peca.getCodigo()).isNotNull();
        assertThat(pecaRepository.findById(peca.getCodigo())).isPresent();
        peca.setQuantidadeEstoque(25);
        pecaRepository.save(peca);
        assertThat(pecaRepository.findById(peca.getCodigo()).orElseThrow().getQuantidadeEstoque())
                .isEqualTo(25);

        Servico servico = servicoRepository.save(
                new Servico(null, "Troca de pastilhas", 60, 150.0, agora, agora)
        );
        assertThat(servicoRepository.findAllByOrderByCodigoAsc()).hasSize(1);
        servico.setCustoTabelado(175.0);
        servicoRepository.save(servico);
        assertThat(servicoRepository.findById(servico.getCodigo()).orElseThrow().getCustoTabelado())
                .isEqualTo(175.0);

        OrdemServico ordem = ordemRepository.save(OrdemServico.builder()
                .status(StatusOrdemServico.ABERTO)
                .build());
        ordem.setStatus(StatusOrdemServico.EM_EXECUCAO);
        ordemRepository.save(ordem);
        assertThat(ordemRepository.findById(ordem.getCodigo()).orElseThrow().getStatus())
                .isEqualTo(StatusOrdemServico.EM_EXECUCAO);

        PedidoPecas pedido = pedidoRepository.save(
                new PedidoPecas(null, StatusPedidoPecas.ORCANDO, new ArrayList<>())
        );
        PedidoPecas pedidoParaItem = pedidoRepository.findByIdWithItens(pedido.getCodigo()).orElseThrow();
        pedidoParaItem.adicionarItem(new ItemPedidoPeca(pedidoParaItem, peca, 2));
        pedidoRepository.saveAndFlush(pedidoParaItem);

        PedidoPecas pedidoPersistido = pedidoRepository.findByIdWithItens(pedido.getCodigo()).orElseThrow();
        assertThat(pedidoPersistido.getItens()).hasSize(1);
        assertThat(pedidoPersistido.getItens().getFirst().getQuantidade()).isEqualTo(2);
        assertThat(pedidoPersistido.getItens().getFirst().getPeca().getCodigo()).isEqualTo(peca.getCodigo());

        pedidoPersistido.setStatus(StatusPedidoPecas.PAGO_FATURADO);
        pedidoRepository.save(pedidoPersistido);
        assertThat(pedidoRepository.findByIdWithItens(pedido.getCodigo()).orElseThrow().getStatus())
                .isEqualTo(StatusPedidoPecas.PAGO_FATURADO);

        pedidoRepository.deleteById(pedido.getCodigo());
        ordemRepository.deleteById(ordem.getCodigo());
        servicoRepository.deleteById(servico.getCodigo());
        pecaRepository.deleteById(peca.getCodigo());

        assertThat(pedidoRepository.existsById(pedido.getCodigo())).isFalse();
        assertThat(ordemRepository.existsById(ordem.getCodigo())).isFalse();
        assertThat(servicoRepository.existsById(servico.getCodigo())).isFalse();
        assertThat(pecaRepository.existsById(peca.getCodigo())).isFalse();
    }
}
