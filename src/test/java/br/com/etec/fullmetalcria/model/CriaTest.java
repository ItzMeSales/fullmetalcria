package br.com.etec.fullmetalcria.model;

import br.com.etec.fullmetalcria.model.enums.*;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes do Cria")
class CriaTest {

    private Cria cria;

    @BeforeEach
    void setUp() {
        cria = new Cria("T3ST", Chassi.SHOTO, Elemento.VENTO, Personalidade.ASTUTO);
    }

    @Test
    @DisplayName("Deve criar um Cria com nome, chassi, elemento e personalidade")
    void constructor_dadosCompletos_criaCriaCorreto() {
        assertEquals("T3ST", cria.getNome());
        assertEquals(Chassi.SHOTO, cria.getChassi());
        assertEquals(Elemento.VENTO, cria.getElemento());
        assertEquals(Personalidade.ASTUTO, cria.getPersonalidade());
    }

    @Test
    @DisplayName("Deve calcular atributos com base no Chassi + Personalidade")
    void constructor_shotoAstuto_atributosCorretos() {
        Atributos attr = cria.getAtributos();
        assertEquals(14, attr.getDurabilidade());
        assertEquals(4, attr.getMira());
        assertEquals(3, attr.getVelocidade());
        assertEquals(2, attr.getCarapaca());
        assertEquals(3, attr.getDano());
        assertEquals(5, attr.getBateria());
    }

    @Test
    @DisplayName("Deve iniciar no ranking Latão com 0 marcos")
    void constructor_novoCria_rankingLataoZeroMarcos() {
        assertEquals(Ranking.LATAO, cria.getRanking());
        assertEquals(0, cria.getMarcos());
    }

    @Test
    @DisplayName("Deve iniciar com 3 pontos de memória e 2 pontos de comando")
    void constructor_novoCria_pontosIniciais() {
        assertEquals(3, cria.getPontosMemoria());
        assertEquals(2, cria.getPontosComando());
    }

    @Test
    @DisplayName("Deve iniciar sem peças, técnicas e status")
    void constructor_novoCria_listasVazias() {
        assertTrue(cria.getPecas().isEmpty());
        assertTrue(cria.getTecnicas().isEmpty());
        assertTrue(cria.getStatusAtivos().isEmpty());
    }

    @Test
    @DisplayName("Deve equipar peça quando há memória suficiente")
    void equiparPeca_memoriaDisponivel_equipaComSucesso() {
        Peca ioio = new Peca("Iô Iô", 1, SlotPeca.PARTE_SUPERIOR, "+1 Dano");
        assertTrue(cria.equiparPeca(ioio));
        assertEquals(1, cria.getPecas().size());
        assertEquals(2, cria.memoriaDisponivel());
    }

    @Test
    @DisplayName("Deve usar toda a memória com peça de 3 pontos")
    void equiparPeca_pecaDe3Memoria_usaTodaMemoria() {
        Peca coleira = new Peca("Coleira", 3, SlotPeca.PARTE_SUPERIOR, "Modo Garoto Mau");
        cria.equiparPeca(coleira);
        assertEquals(0, cria.memoriaDisponivel());
    }

    @Test
    @DisplayName("Deve lançar exceção quando memória insuficiente")
    void equiparPeca_memoriaInsuficiente_lancaExcecao() {
        cria.equiparPeca(new Peca("Peça Grande", 2, SlotPeca.PARTE_SUPERIOR, "..."));
        assertThrows(IllegalStateException.class, () ->
                cria.equiparPeca(new Peca("Peça Maior", 2, SlotPeca.PARTE_INFERIOR, "...")));
    }

    @Test
    @DisplayName("Deve aprender técnica do mesmo elemento")
    void aprenderTecnica_mesmoElemento_aprendeComSucesso() {
        Tecnica t = new Tecnica("Ventania", Elemento.VENTO, 2, "Dano em área");
        assertTrue(cria.aprenderTecnica(t));
        assertEquals(1, cria.getTecnicas().size());
    }

    @Test
    @DisplayName("Deve aprender técnica de elemento Neutro")
    void aprenderTecnica_elementoNeutro_aprendeComSucesso() {
        Tecnica t = new Tecnica("Soco Básico", Elemento.NEUTRO, 1, "Dano básico");
        assertTrue(cria.aprenderTecnica(t));
    }

    @Test
    @DisplayName("Deve lançar exceção ao aprender técnica do elemento vantajoso")
    void aprenderTecnica_elementoVantajoso_lancaExcecao() {
        Tecnica fogo = new Tecnica("Chama", Elemento.FOGO, 2, "Dano de fogo");
        assertThrows(IllegalStateException.class, () -> cria.aprenderTecnica(fogo));
    }

    @Test
    @DisplayName("Não deve estar derrotado com Durabilidade > 0")
    void isDerrotado_durabilidadePositiva_retornaFalse() {
        assertFalse(cria.isDerrotado());
    }

    @Test
    @DisplayName("Deve estar derrotado com Durabilidade = 0")
    void isDerrotado_durabilidadeZero_retornaTrue() {
        cria.getAtributos().setDurabilidade(0);
        assertTrue(cria.isDerrotado());
    }

    @Test
    @DisplayName("Deve aplicar dano reduzido pela Carapaça")
    void receberDano_comCarapaca_reduzDano() {
        int danoEfetivo = cria.receberDano(5);
        assertEquals(3, danoEfetivo);
        assertEquals(11, cria.getAtributos().getDurabilidade());
    }

    @Test
    @DisplayName("Não deve causar dano negativo (mínimo 0)")
    void receberDano_danoMenorQueCarapaca_danoZero() {
        int danoEfetivo = cria.receberDano(1);
        assertEquals(0, danoEfetivo);
        assertEquals(14, cria.getAtributos().getDurabilidade());
    }

    @Test
    @DisplayName("Deve aplicar status de batalha")
    void aplicarStatus_emChamas_adicionaStatus() {
        cria.aplicarStatus(StatusEfeito.EM_CHAMAS);
        assertTrue(cria.getStatusAtivos().contains(StatusEfeito.EM_CHAMAS));
    }

    @Test
    @DisplayName("Não deve duplicar status já aplicado")
    void aplicarStatus_statusJaAplicado_naoDuplica() {
        cria.aplicarStatus(StatusEfeito.EM_CHAMAS);
        cria.aplicarStatus(StatusEfeito.EM_CHAMAS);
        assertEquals(1, cria.getStatusAtivos().size());
    }

    @Test
    @DisplayName("Deve remover status de batalha")
    void removerStatus_statusExistente_removeComSucesso() {
        cria.aplicarStatus(StatusEfeito.PARALISADO);
        cria.removerStatus(StatusEfeito.PARALISADO);
        assertFalse(cria.getStatusAtivos().contains(StatusEfeito.PARALISADO));
    }

    @Test
    @DisplayName("Deve limpar tudo ao preparar para novo combate")
    void prepararParaCombate_comStatusEPecasAtivadas_limpaTudo() {
        cria.aplicarStatus(StatusEfeito.EM_CHAMAS);
        Peca peca = new Peca("Teste", 1, SlotPeca.PARTE_SUPERIOR, "Teste");
        cria.equiparPeca(peca);
        peca.ativar();

        cria.prepararParaCombate();

        assertTrue(cria.getStatusAtivos().isEmpty());
        assertFalse(peca.isAtivada());
    }

    @Test
    @DisplayName("Deve ganhar marcos")
    void ganharMarcos_ganhar3Marcos_total3() {
        cria.ganharMarcos(3);
        assertEquals(3, cria.getMarcos());
    }

    @Test
    @DisplayName("Deve acumular marcos")
    void ganharMarcos_ganhar2eMais3_total5() {
        cria.ganharMarcos(2);
        cria.ganharMarcos(3);
        assertEquals(5, cria.getMarcos());
    }

    @Test
    @DisplayName("Deve calcular atributos de Shooter/Bruto corretamente")
    void constructor_shooterBruto_atributosCorretos() {
        Cria shooterBruto = new Cria("T35T", Chassi.SHOOTER, Elemento.FOGO, Personalidade.BRUTO);
        Atributos attr = shooterBruto.getAtributos();

        assertEquals(11, attr.getDurabilidade());
        assertEquals(3, attr.getMira());
        assertEquals(3, attr.getVelocidade());
        assertEquals(1, attr.getCarapaca());
        assertEquals(4, attr.getDano());
        assertEquals(6, attr.getBateria());
    }

    @Test
    @DisplayName("Cria de Fogo não pode aprender técnica de Água")
    void aprenderTecnica_fogoAprendeAgua_lancaExcecao() {
        Cria criaFogo = new Cria("F0G0", Chassi.SHOTO, Elemento.FOGO, Personalidade.HUMILDE);
        Tecnica tecnicaAgua = new Tecnica("Tsunami", Elemento.AGUA, 3, "Ataque de água poderoso");

        assertThrows(IllegalStateException.class, () -> {
            criaFogo.aprenderTecnica(tecnicaAgua);
        });
    }

    // ==================== TESTES NOVOS ====================

    @Test
    @DisplayName("Cria Neutro pode aprender técnica de qualquer elemento")
    void aprenderTecnica_criaNeutro_aprendeQualquerElemento() {
        Cria criaNeutro = new Cria("NB3UTR0", Chassi.SHOTO, Elemento.NEUTRO, Personalidade.HUMILDE);

        Tecnica fogo = new Tecnica("Chama", Elemento.FOGO, 2, "Dano de fogo");
        Tecnica agua = new Tecnica("Jato", Elemento.AGUA, 2, "Dano de água");

        assertTrue(criaNeutro.aprenderTecnica(fogo));
        assertTrue(criaNeutro.aprenderTecnica(agua));
        assertEquals(2, criaNeutro.getTecnicas().size());
    }

    @Test
    @DisplayName("Custo efetivo deve ser +1 para elemento diferente")
    void custoEfetivo_elementoDiferente_custaMais() {
        Tecnica tecnicaFogo = new Tecnica("Chama", Elemento.FOGO, 2, "Ataque de fogo");

        assertEquals(2, tecnicaFogo.custoEfetivo(Elemento.FOGO));
        assertEquals(3, tecnicaFogo.custoEfetivo(Elemento.VENTO));
        assertEquals(3, tecnicaFogo.custoEfetivo(Elemento.AGUA));

        Tecnica tecnicaNeutra = new Tecnica("Soco", Elemento.NEUTRO, 1, "Soco básico");

        assertEquals(1, tecnicaNeutra.custoEfetivo(Elemento.FOGO));
        assertEquals(1, tecnicaNeutra.custoEfetivo(Elemento.NEUTRO));
        assertEquals(1, tecnicaNeutra.custoEfetivo(Elemento.AGUA));
    }

    @Test
    @DisplayName("Peça quebrada não pode ser ativada")
    void ativar_pecaQuebrada_retornaFalse() {
        Peca peca = new Peca("Espada Frágil", 2, SlotPeca.PARTE_SUPERIOR, "Dano+1");
        peca.quebrar();

        assertFalse(peca.ativar());
        assertTrue(peca.isQuebrada());
    }

    @Test
    @DisplayName("Peça consertada pode ser ativada novamente")
    void ativar_pecaConsertada_retornaTrue() {
        Peca peca = new Peca("Espada Frágil", 2, SlotPeca.PARTE_SUPERIOR, "Dano+1");
        peca.quebrar();
        peca.consertar();

        assertTrue(peca.ativar());
        assertFalse(peca.isQuebrada());
    }

    @Test
    @DisplayName("Deve calcular atributos de Beast/Cuidadoso corretamente")
    void constructor_beastCuidadoso_atributosCorretos() {
        Cria beastCuidadoso = new Cria("B34ST", Chassi.BEAST, Elemento.TERRA, Personalidade.CUIDADOSO);
        Atributos attr = beastCuidadoso.getAtributos();

        assertEquals(14, attr.getDurabilidade());
        assertEquals(4, attr.getMira());
        assertEquals(3, attr.getVelocidade());
        assertEquals(4, attr.getCarapaca());
        assertEquals(2, attr.getDano());
        assertEquals(5, attr.getBateria());
    }
    
@Test
@DisplayName("Não deve permitir equipar peça além do limite de memória")
void equiparPeca_ultrapassaLimiteMemoria_lancaExcecao() {
    cria.equiparPeca(new Peca("Armadura", 2, SlotPeca.PARTE_SUPERIOR, "+2 Defesa"));

    IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> cria.equiparPeca(
                    new Peca("Canhão Pesado", 2, SlotPeca.PARTE_INFERIOR, "+5 Dano")
            )
    );

    assertTrue(exception.getMessage().contains("Memória insuficiente"));
}


@Test
@DisplayName("Preparar para combate deve remover múltiplos status")
void prepararParaCombate_variosStatus_removeTodos() {
    cria.aplicarStatus(StatusEfeito.EM_CHAMAS);
    cria.aplicarStatus(StatusEfeito.PARALISADO);

    cria.prepararParaCombate();

    assertTrue(cria.getStatusAtivos().isEmpty());
}

@Test
@DisplayName("Receber dano muito alto deve derrotar o Cria")
void receberDano_danoMuitoAlto_criaDerrotado() {
    cria.receberDano(50);

    assertTrue(cria.isDerrotado());
}

    }
