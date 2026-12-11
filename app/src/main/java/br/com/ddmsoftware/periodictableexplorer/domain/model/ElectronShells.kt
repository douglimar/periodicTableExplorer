package br.com.ddmsoftware.periodictableexplorer.domain.model

/** Calcula elétrons por camada (K, L, M…) a partir da configuração eletrônica. */
object ElectronShells {
    private val cores = mapOf(
        "[He]" to "1s2",
        "[Ne]" to "1s2 2s2 2p6",
        "[Ar]" to "1s2 2s2 2p6 3s2 3p6",
        "[Kr]" to "1s2 2s2 2p6 3s2 3p6 3d10 4s2 4p6",
        "[Xe]" to "1s2 2s2 2p6 3s2 3p6 3d10 4s2 4p6 4d10 5s2 5p6",
        "[Rn]" to "1s2 2s2 2p6 3s2 3p6 3d10 4s2 4p6 4d10 5s2 5p6 4f14 5d10 6s2 6p6",
    )
    private val subshell = Regex("""(\d)([spdf])(\d+)""")

    fun expand(configuration: String): String =
        configuration.trim().split(Regex("\\s+")).joinToString(" ") { cores[it] ?: it }

    fun fromConfiguration(configuration: String): List<Int> {
        val shells = IntArray(8)
        var maxShell = 0
        for (token in expand(configuration).split(" ")) {
            val match = subshell.matchEntire(token) ?: continue
            val n = match.groupValues[1].toInt()
            shells[n] += match.groupValues[3].toInt()
            if (n > maxShell) maxShell = n
        }
        return shells.slice(1..maxShell)
    }
}
