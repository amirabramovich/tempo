/**
 * A node is present in the filtered hierarchy iff its node ID passes the predicate and all of its ancestors pass it as well.
 */
fun Hierarchy.filter(nodeIdPredicate: (Int) -> Boolean): Hierarchy {
    if (size == 0) {
        return ArrayBasedHierarchy(IntArray(0), IntArray(0))
    }

    // First pass: count how many nodes will be included
    var validAncestorCount = 0
    var resultSize = 0

    for (i in 0 until size) {
        val currentDepth = depth(i)

        if (currentDepth < validAncestorCount) {
            validAncestorCount = currentDepth
        }

        if (nodeIdPredicate(nodeId(i)) && validAncestorCount == currentDepth) {
            resultSize++
            validAncestorCount++
        }
    }

    // Second pass: populate arrays with exact size
    val filteredNodeIds = IntArray(resultSize)
    val filteredDepths = IntArray(resultSize)
    var index = 0
    validAncestorCount = 0

    for (i in 0 until size) {
        val currentNodeId = nodeId(i)
        val currentDepth = depth(i)

        if (currentDepth < validAncestorCount) {
            validAncestorCount = currentDepth
        }

        if (nodeIdPredicate(currentNodeId) && validAncestorCount == currentDepth) {
            filteredNodeIds[index] = currentNodeId
            filteredDepths[index] = validAncestorCount
            index++
            validAncestorCount++
        }
    }

    return ArrayBasedHierarchy(filteredNodeIds, filteredDepths)
}