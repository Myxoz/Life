package com.myxoz.life.lifeui.navresultregistry

class NavResultRegistry {
    private var pending: NavigateForResult<*>? = null

    fun <T> register(callback: (T) -> Unit) {
        pending = NavigateForResult(callback)
    }

    @PublishedApi
    internal fun consumeNavResult(): NavigateForResult<*>? {
        return pending.also { pending = null }
    }

    @Suppress("UNCHECKED_CAST")
    inline fun <reified T> consume() = consumeNavResult() as? NavigateForResult<T>
}