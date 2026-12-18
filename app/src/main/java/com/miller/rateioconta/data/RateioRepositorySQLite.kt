package com.miller.rateioconta.data

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import com.miller.rateioconta.data.RateioDatabaseHelper.Companion.COLUNA_COMPARTILHADA
import com.miller.rateioconta.data.RateioDatabaseHelper.Companion.COLUNA_ID
import com.miller.rateioconta.data.RateioDatabaseHelper.Companion.COLUNA_NOME
import com.miller.rateioconta.data.RateioDatabaseHelper.Companion.COLUNA_PESSOA
import com.miller.rateioconta.data.RateioDatabaseHelper.Companion.COLUNA_VALOR_CENTAVOS
import com.miller.rateioconta.data.RateioDatabaseHelper.Companion.TABELA_DESPESAS
import com.miller.rateioconta.data.RateioDatabaseHelper.Companion.TABELA_PESSOA_PARA_RATEAR
import com.miller.rateioconta.data.RateioDatabaseHelper.Companion.TABELA_TODAS_AS_PESSOAS
import com.miller.rateioconta.model.Despesa

/** Implementação de [RateioRepository] sobre o banco SQLite do aplicativo. */
class RateioRepositorySQLite(private val helper: RateioDatabaseHelper) : RateioRepository {

    /**
     * Grava o nome em todasAsPessoas (histórico usado nas sugestões) e em pessoaParaRatear
     * (participantes do rateio atual).
     */
    override fun cadastrarPessoa(nome: String): ResultadoCadastro {
        val nomeLimpo = normalizarNome(nome)
        if (nomeLimpo.isEmpty()) return ResultadoCadastro.NOME_INVALIDO

        val db = helper.writableDatabase
        db.beginTransaction()
        try {
            val valores = ContentValues().apply { put(COLUNA_NOME, nomeLimpo) }
            db.insertWithOnConflict(
                TABELA_TODAS_AS_PESSOAS, null, valores, SQLiteDatabase.CONFLICT_IGNORE
            )
            val id = db.insertWithOnConflict(
                TABELA_PESSOA_PARA_RATEAR, null, valores, SQLiteDatabase.CONFLICT_IGNORE
            )
            db.setTransactionSuccessful()
            return if (id == -1L) ResultadoCadastro.JA_PARTICIPA else ResultadoCadastro.CADASTRADA
        } finally {
            db.endTransaction()
        }
    }

    override fun sugerirNomes(prefixo: String, limite: Int): List<String> {
        val termo = normalizarNome(prefixo)
        if (termo.isEmpty()) return emptyList()

        val padrao = termo
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_") + "%"

        helper.readableDatabase.query(
            TABELA_TODAS_AS_PESSOAS,
            arrayOf(COLUNA_NOME),
            "$COLUNA_NOME LIKE ? ESCAPE '\\'",
            arrayOf(padrao),
            null, null,
            "$COLUNA_NOME COLLATE NOCASE",
            limite.toString()
        ).use { cursor ->
            val nomes = mutableListOf<String>()
            while (cursor.moveToNext()) nomes += cursor.getString(0)
            return nomes
        }
    }

    override fun listarPessoasParaRatear(): List<String> {
        helper.readableDatabase.query(
            TABELA_PESSOA_PARA_RATEAR,
            arrayOf(COLUNA_NOME),
            null, null, null, null,
            COLUNA_ID
        ).use { cursor ->
            val nomes = mutableListOf<String>()
            while (cursor.moveToNext()) nomes += cursor.getString(0)
            return nomes
        }
    }

    override fun adicionarDespesa(valorCentavos: Long, compartilhada: Boolean, pessoa: String?): Long {
        require(valorCentavos > 0) { "O valor da despesa deve ser maior que zero" }
        require(compartilhada || !pessoa.isNullOrBlank()) {
            "Despesa específica precisa de quem paga"
        }

        val valores = ContentValues().apply {
            put(COLUNA_VALOR_CENTAVOS, valorCentavos)
            put(COLUNA_COMPARTILHADA, if (compartilhada) 1 else 0)
            if (compartilhada) putNull(COLUNA_PESSOA) else put(COLUNA_PESSOA, pessoa)
        }
        return helper.writableDatabase.insertOrThrow(TABELA_DESPESAS, null, valores)
    }

    override fun listarDespesas(): List<Despesa> {
        helper.readableDatabase.query(
            TABELA_DESPESAS,
            arrayOf(COLUNA_ID, COLUNA_VALOR_CENTAVOS, COLUNA_COMPARTILHADA, COLUNA_PESSOA),
            null, null, null, null,
            COLUNA_ID
        ).use { cursor ->
            val despesas = mutableListOf<Despesa>()
            while (cursor.moveToNext()) {
                despesas += Despesa(
                    id = cursor.getLong(0),
                    valorCentavos = cursor.getLong(1),
                    compartilhada = cursor.getInt(2) == 1,
                    pessoa = if (cursor.isNull(3)) null else cursor.getString(3)
                )
            }
            return despesas
        }
    }

    override fun removerDespesa(id: Long) {
        helper.writableDatabase.delete(TABELA_DESPESAS, "$COLUNA_ID = ?", arrayOf(id.toString()))
    }

    /** Apaga participantes e despesas do rateio atual, mantendo o histórico de nomes. */
    override fun iniciarNovoRateio() {
        val db = helper.writableDatabase
        db.beginTransaction()
        try {
            db.delete(TABELA_DESPESAS, null, null)
            db.delete(TABELA_PESSOA_PARA_RATEAR, null, null)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun normalizarNome(nome: String): String = nome.trim().replace(Regex("\\s+"), " ")
}
