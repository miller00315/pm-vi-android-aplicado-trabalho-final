package com.miller.rateioconta.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Banco SQLite do aplicativo. Passar [nome] nulo cria um banco em memória (usado nos testes).
 */
class RateioDatabaseHelper(
    context: Context,
    nome: String? = NOME_BANCO
) : SQLiteOpenHelper(context, nome, null, VERSAO) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABELA_TODAS_AS_PESSOAS (
                $COLUNA_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUNA_NOME TEXT NOT NULL UNIQUE COLLATE NOCASE
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $TABELA_PESSOA_PARA_RATEAR (
                $COLUNA_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUNA_NOME TEXT NOT NULL UNIQUE COLLATE NOCASE
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE $TABELA_DESPESAS (
                $COLUNA_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUNA_VALOR_CENTAVOS INTEGER NOT NULL CHECK ($COLUNA_VALOR_CENTAVOS > 0),
                $COLUNA_COMPARTILHADA INTEGER NOT NULL,
                $COLUNA_PESSOA TEXT,
                CHECK ($COLUNA_COMPARTILHADA = 1 OR $COLUNA_PESSOA IS NOT NULL)
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABELA_DESPESAS")
        db.execSQL("DROP TABLE IF EXISTS $TABELA_PESSOA_PARA_RATEAR")
        db.execSQL("DROP TABLE IF EXISTS $TABELA_TODAS_AS_PESSOAS")
        onCreate(db)
    }

    companion object {
        const val NOME_BANCO = "rateio.db"
        const val VERSAO = 1

        const val TABELA_TODAS_AS_PESSOAS = "todasAsPessoas"
        const val TABELA_PESSOA_PARA_RATEAR = "pessoaParaRatear"
        const val TABELA_DESPESAS = "despesas"

        const val COLUNA_ID = "_id"
        const val COLUNA_NOME = "nome"
        const val COLUNA_VALOR_CENTAVOS = "valor_centavos"
        const val COLUNA_COMPARTILHADA = "compartilhada"
        const val COLUNA_PESSOA = "pessoa"
    }
}
