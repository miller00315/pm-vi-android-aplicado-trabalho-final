package com.miller.rateioconta.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RateioRepositoryTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private lateinit var helper: RateioDatabaseHelper
    private lateinit var repository: RateioRepository

    @Before
    fun setUp() {
        helper = RateioDatabaseHelper(context, nome = null)
        repository = RateioRepositorySQLite(helper)
    }

    @After
    fun tearDown() {
        helper.close()
    }

    @Test
    fun cadastrarPessoa_gravaNasDuasTabelas() {
        assertEquals(ResultadoCadastro.CADASTRADA, repository.cadastrarPessoa("Maria da Silva"))

        assertEquals(listOf("Maria da Silva"), repository.listarPessoasParaRatear())
        assertEquals(listOf("Maria da Silva"), repository.sugerirNomes("Mar"))
    }

    @Test
    fun cadastrarPessoa_normalizaEspacos() {
        repository.cadastrarPessoa("  José   Pereira ")

        assertEquals(listOf("José Pereira"), repository.listarPessoasParaRatear())
    }

    @Test
    fun cadastrarPessoa_rejeitaNomeVazio() {
        assertEquals(ResultadoCadastro.NOME_INVALIDO, repository.cadastrarPessoa("   "))
        assertTrue(repository.listarPessoasParaRatear().isEmpty())
    }

    @Test
    fun cadastrarPessoa_naoDuplicaParticipante() {
        repository.cadastrarPessoa("Pedro Lima")

        assertEquals(ResultadoCadastro.JA_PARTICIPA, repository.cadastrarPessoa("pedro lima"))
        assertEquals(listOf("Pedro Lima"), repository.listarPessoasParaRatear())
    }

    @Test
    fun listarPessoasParaRatear_mantemOrdemDeCadastro() {
        listOf("Maria da Silva", "José Pereira", "Pedro Lima").forEach(repository::cadastrarPessoa)

        assertEquals(
            listOf("Maria da Silva", "José Pereira", "Pedro Lima"),
            repository.listarPessoasParaRatear()
        )
    }

    @Test
    fun sugerirNomes_filtraPorPrefixoSemDiferenciarMaiusculas() {
        listOf("Maria da Silva", "Mariana Souza", "Pedro Lima").forEach(repository::cadastrarPessoa)

        assertEquals(listOf("Maria da Silva", "Mariana Souza"), repository.sugerirNomes("mari"))
        assertEquals(listOf("Pedro Lima"), repository.sugerirNomes("P"))
        assertTrue(repository.sugerirNomes("").isEmpty())
        assertTrue(repository.sugerirNomes("Z").isEmpty())
    }

    @Test
    fun sugerirNomes_trataCuringasComoTextoLiteral() {
        repository.cadastrarPessoa("Ana")

        assertTrue(repository.sugerirNomes("%").isEmpty())
        assertTrue(repository.sugerirNomes("_na").isEmpty())
    }

    @Test
    fun sugerirNomes_respeitaLimite() {
        (1..8).forEach { repository.cadastrarPessoa("Pessoa $it") }

        assertEquals(5, repository.sugerirNomes("Pes").size)
        assertEquals(3, repository.sugerirNomes("Pes", limite = 3).size)
    }

    @Test
    fun adicionarDespesa_persisteCompartilhadaEEspecifica() {
        repository.cadastrarPessoa("José Pereira")
        repository.adicionarDespesa(4500, compartilhada = true, pessoa = "José Pereira")
        repository.adicionarDespesa(1000, compartilhada = false, pessoa = "José Pereira")

        val despesas = repository.listarDespesas()

        assertEquals(2, despesas.size)
        assertEquals(4500L, despesas[0].valorCentavos)
        assertTrue(despesas[0].compartilhada)
        assertNull("Quem Paga é ignorado em despesa compartilhada", despesas[0].pessoa)
        assertEquals(1000L, despesas[1].valorCentavos)
        assertFalse(despesas[1].compartilhada)
        assertEquals("José Pereira", despesas[1].pessoa)
    }

    @Test(expected = IllegalArgumentException::class)
    fun adicionarDespesa_rejeitaValorZero() {
        repository.adicionarDespesa(0, compartilhada = true, pessoa = null)
    }

    @Test(expected = IllegalArgumentException::class)
    fun adicionarDespesa_especificaSemPagante() {
        repository.adicionarDespesa(1000, compartilhada = false, pessoa = null)
    }

    @Test
    fun removerDespesa_apagaApenasARegistro() {
        val primeira = repository.adicionarDespesa(1000, compartilhada = true, pessoa = null)
        repository.adicionarDespesa(2000, compartilhada = true, pessoa = null)

        repository.removerDespesa(primeira)

        assertEquals(listOf(2000L), repository.listarDespesas().map { it.valorCentavos })
    }

    @Test
    fun iniciarNovoRateio_limpaRateioMasMantemSugestoes() {
        repository.cadastrarPessoa("Maria da Silva")
        repository.adicionarDespesa(4500, compartilhada = true, pessoa = null)

        repository.iniciarNovoRateio()

        assertTrue(repository.listarPessoasParaRatear().isEmpty())
        assertTrue(repository.listarDespesas().isEmpty())
        assertEquals(listOf("Maria da Silva"), repository.sugerirNomes("Ma"))
    }

    @Test
    fun dadosPersistemAoReabrirOBanco() {
        val nomeArquivo = "rateio-teste-persistencia.db"
        context.deleteDatabase(nomeArquivo)
        try {
            RateioDatabaseHelper(context, nomeArquivo).use { arquivo ->
                val repo = RateioRepositorySQLite(arquivo)
                repo.cadastrarPessoa("Maria da Silva")
                repo.adicionarDespesa(1500, compartilhada = true, pessoa = null)
            }

            RateioDatabaseHelper(context, nomeArquivo).use { reaberto ->
                val repo = RateioRepositorySQLite(reaberto)
                assertEquals(listOf("Maria da Silva"), repo.listarPessoasParaRatear())
                assertEquals(listOf(1500L), repo.listarDespesas().map { it.valorCentavos })
            }
        } finally {
            context.deleteDatabase(nomeArquivo)
        }
    }
}
