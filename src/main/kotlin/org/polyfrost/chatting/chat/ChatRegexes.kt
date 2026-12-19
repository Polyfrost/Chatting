package org.polyfrost.chatting.chat

data class ChatRegexes(val regexList: List<String>?) {
    val compiledRegexList: MutableList<Regex> = regexList.orEmpty().mapNotNullTo(arrayListOf()) { runCatching { Regex(it) }.getOrNull() }
}
