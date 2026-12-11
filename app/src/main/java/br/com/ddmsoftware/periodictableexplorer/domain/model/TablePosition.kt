package br.com.ddmsoftware.periodictableexplorer.domain.model

/**
 * Posição de um elemento na grade da tabela (linha e coluna começando em 1).
 * Linhas 1–7 são os períodos; a linha 8 fica vazia como separador;
 * a linha 9 traz os lantanídeos e a 10 os actinídeos, a partir da coluna 3.
 */
data class TablePosition(val row: Int, val column: Int) {
    companion object {
        const val COLUMNS = 18
        const val ROWS = 10
        const val LANTHANIDE_ROW = 9
        const val ACTINIDE_ROW = 10

        fun of(atomicNumber: Int, group: Int?, period: Int): TablePosition = when (atomicNumber) {
            in 57..71 -> TablePosition(LANTHANIDE_ROW, atomicNumber - 57 + 3)
            in 89..103 -> TablePosition(ACTINIDE_ROW, atomicNumber - 89 + 3)
            else -> TablePosition(period, requireNotNull(group) { "Elemento $atomicNumber sem grupo" })
        }
    }
}
