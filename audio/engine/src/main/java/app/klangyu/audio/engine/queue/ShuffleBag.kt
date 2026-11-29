package app.klangyu.audio.engine.queue

class ShuffleBag {
    private val bag = ArrayDeque<Long>()
    private var sourceIds: List<Long> = emptyList()

    fun setSource(ids: List<Long>) {
        sourceIds = ids
        refill()
    }

    fun next(): Long? {
        if (bag.isEmpty()) refill()
        return bag.removeFirstOrNull()
    }

    fun peekRemaining(): List<Long> = bag.toList()

    private fun refill() {
        bag.clear()
        if (sourceIds.isEmpty()) return
        bag.addAll(sourceIds.shuffled())
    }

    fun clear() {
        bag.clear()
        sourceIds = emptyList()
    }
}
