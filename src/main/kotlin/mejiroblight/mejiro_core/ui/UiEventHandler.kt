package mejiroblight.mejiro_core.ui

fun interface UiEventHandler<E> {
    fun handle(event: E)
}
