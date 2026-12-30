package cicada

data class LocalHeard(val lang: String, val text: String)

interface LocalHearing {
    val ready: Boolean
    fun transcribe(pcm16k: ShortArray, languageHint: String? = null): LocalHeard?
}
