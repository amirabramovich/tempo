import kotlin.test.*

class FilterTest {
    @Test
    fun testFilter() {
        val unfiltered: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11),
            intArrayOf(0, 1, 2, 3, 1, 0, 1, 0, 1, 1, 2))
        val filteredActual: Hierarchy = unfiltered.filter { nodeId -> nodeId % 3 != 0 }
        val filteredExpected: Hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 5, 8, 10, 11),
            intArrayOf(0, 1, 1, 0, 1, 2))
        assertEquals(filteredExpected.formatString(), filteredActual.formatString())
    }

    @Test
    fun `empty hierarchy returns empty result`() {
        val hierarchy = ArrayBasedHierarchy(IntArray(0), IntArray(0))
        val filtered = hierarchy.filter { true }

        assertEquals(0, filtered.size)
    }

    @Test
    fun `filter that accepts all nodes returns identical hierarchy`() {
        // Tree: 1 -> 2 -> 3
        val hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3),
            intArrayOf(0, 1, 2)
        )
        val filtered = hierarchy.filter { true }

        assertEquals(3, filtered.size)
        assertEquals("1:0, 2:1, 3:2", formatHierarchy(filtered))
    }

    @Test
    fun `filter that rejects all nodes returns empty hierarchy`() {
        val hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3, 4, 5),
            intArrayOf(0, 1, 2, 1, 0)
        )
        val filtered = hierarchy.filter { false }

        assertEquals(0, filtered.size)
    }

    @Test
    fun `filter rejects root node - removes entire tree`() {
        // Tree: 1 -> 2 -> 3
        val hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3),
            intArrayOf(0, 1, 2)
        )
        val filtered = hierarchy.filter { it != 1 }

        assertEquals(0, filtered.size)
    }

    @Test
    fun `filter rejects middle node - removes node and all descendants`() {
        // Tree: 1 -> 2 -> 3 -> 4
        //           -> 5
        val hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3, 4, 5),
            intArrayOf(0, 1, 2, 3, 1)
        )
        val filtered = hierarchy.filter { it != 2 }

        // Expected: 1 -> 5 (nodes 2, 3, 4 are removed)
        assertEquals(2, filtered.size)
        assertEquals("1:0, 5:1", formatHierarchy(filtered))
    }

    @Test
    fun `filter rejects leaf node only`() {
        // Tree: 1 -> 2 -> 3
        val hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3),
            intArrayOf(0, 1, 2)
        )
        val filtered = hierarchy.filter { it != 3 }

        // Expected: 1 -> 2
        assertEquals(2, filtered.size)
        assertEquals("1:0, 2:1", formatHierarchy(filtered))
    }

    @Test
    fun `example from documentation`() {
        // Tree:
        // 1
        // - 2
        // - - 3
        // - - - 4
        // - 5
        // 6
        // - 7
        // 8
        // - 9
        // - 10
        // - - 11
        val hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11),
            intArrayOf(0, 1, 2, 3, 1, 0, 1, 0, 1, 1, 2)
        )

        // Filter out node 3
        val filtered = hierarchy.filter { it != 3 }

        // Expected: node 3 and its descendant 4 are removed
        // Result:
        // 1
        // - 2
        // - 5
        // 6
        // - 7
        // 8
        // - 9
        // - 10
        // - - 11
        assertEquals(9, filtered.size)
        assertEquals("1:0, 2:1, 5:1, 6:0, 7:1, 8:0, 9:1, 10:1, 11:2", formatHierarchy(filtered))
    }

    @Test
    fun `filter multiple roots independently`() {
        // Forest with 3 roots:
        // 1 -> 2
        // 3 -> 4
        // 5 -> 6
        val hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3, 4, 5, 6),
            intArrayOf(0, 1, 0, 1, 0, 1)
        )

        // Filter out root 3
        val filtered = hierarchy.filter { it != 3 }

        // Expected: trees with roots 1 and 5 remain
        assertEquals(4, filtered.size)
        assertEquals("1:0, 2:1, 5:0, 6:1", formatHierarchy(filtered))
    }

    @Test
    fun `filter keeps only specific branch`() {
        // Tree:
        // 1
        // - 2
        // - - 3
        // - 4
        // - - 5
        val hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3, 4, 5),
            intArrayOf(0, 1, 2, 1, 2)
        )

        // Keep only even numbers
        val filtered = hierarchy.filter { it % 2 == 0 }

        // Expected:
        // Since 1 is odd, entire tree is removed
        assertEquals(0, filtered.size)
    }

    @Test
    fun `filter with even numbers when root is even`() {
        // Tree:
        // 2
        // - 3
        // - - 4
        // - 5
        // - - 6
        val hierarchy = ArrayBasedHierarchy(
            intArrayOf(2, 3, 4, 5, 6),
            intArrayOf(0, 1, 2, 1, 2)
        )

        // Keep only even numbers
        val filtered = hierarchy.filter { it % 2 == 0 }

        // Expected: 2 only (3 and 5 fail, so their children are excluded)
        assertEquals(1, filtered.size)
        assertEquals("2:0", formatHierarchy(filtered))
    }

    @Test
    fun `filter preserves depth adjustment`() {
        // Tree:
        // 1
        // - 2
        // - - 3
        // - - - 4
        // - - - - 5
        val hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3, 4, 5),
            intArrayOf(0, 1, 2, 3, 4)
        )

        // Remove node 3
        val filtered = hierarchy.filter { it != 3 }

        // Expected: 1 -> 2 (nodes 3, 4, 5 removed)
        assertEquals(2, filtered.size)
        assertEquals("1:0, 2:1", formatHierarchy(filtered))
    }

    @Test
    fun `filter with complex predicate`() {
        // Tree:
        // 10
        // - 20
        // - - 30
        // - 25
        // 15
        // - 35
        val hierarchy = ArrayBasedHierarchy(
            intArrayOf(10, 20, 30, 25, 15, 35),
            intArrayOf(0, 1, 2, 1, 0, 1)
        )

        // Keep nodes divisible by 5
        val filtered = hierarchy.filter { it % 5 == 0 }

        // Expected:
        // 10 -> 20 -> 30
        //    -> 25
        // 15 -> 35
        assertEquals(6, filtered.size)
        assertEquals("10:0, 20:1, 30:2, 25:1, 15:0, 35:1", formatHierarchy(filtered))
    }

    @Test
    fun `filter single node tree that passes`() {
        val hierarchy = ArrayBasedHierarchy(
            intArrayOf(42),
            intArrayOf(0)
        )
        val filtered = hierarchy.filter { it == 42 }

        assertEquals(1, filtered.size)
        assertEquals("42:0", formatHierarchy(filtered))
    }

    @Test
    fun `filter single node tree that fails`() {
        val hierarchy = ArrayBasedHierarchy(
            intArrayOf(42),
            intArrayOf(0)
        )
        val filtered = hierarchy.filter { it != 42 }

        assertEquals(0, filtered.size)
    }

    @Test
    fun `filter removes middle siblings`() {
        // Tree:
        // 1
        // - 2
        // - 3
        // - 4
        // - 5
        val hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3, 4, 5),
            intArrayOf(0, 1, 1, 1, 1)
        )

        // Remove nodes 3 and 4
        val filtered = hierarchy.filter { it != 3 && it != 4 }

        // Expected: 1 -> 2, 1 -> 5
        assertEquals(3, filtered.size)
        assertEquals("1:0, 2:1, 5:1", formatHierarchy(filtered))
    }

    @Test
    fun `filter with deep nesting`() {
        // Deep tree: 1 -> 2 -> 3 -> 4 -> 5 -> 6 -> 7 -> 8 -> 9 -> 10
        val hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10),
            intArrayOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9)
        )

        // Remove node 5
        val filtered = hierarchy.filter { it != 5 }

        // Expected: 1 -> 2 -> 3 -> 4 (nodes 5-10 removed)
        assertEquals(4, filtered.size)
        assertEquals("1:0, 2:1, 3:2, 4:3", formatHierarchy(filtered))
    }

    @Test
    fun `filter returns to shallower depth correctly`() {
        // Forest:
        // 1
        // - 2
        // - - 3
        // 4
        // - 5
        val hierarchy = ArrayBasedHierarchy(
            intArrayOf(1, 2, 3, 4, 5),
            intArrayOf(0, 1, 2, 0, 1)
        )

        // Remove node 2
        val filtered = hierarchy.filter { it != 2 }

        // Expected: 1 (alone), 4 -> 5
        assertEquals(3, filtered.size)
        assertEquals("1:0, 4:0, 5:1", formatHierarchy(filtered))
    }

    @Test
    fun `original hierarchy is not modified`() {
        val nodeIds = intArrayOf(1, 2, 3)
        val depths = intArrayOf(0, 1, 2)
        val hierarchy = ArrayBasedHierarchy(nodeIds, depths)

        hierarchy.filter { it != 2 }

        // Verify original arrays unchanged
        assertEquals(1, nodeIds[0])
        assertEquals(2, nodeIds[1])
        assertEquals(3, nodeIds[2])
        assertEquals(0, depths[0])
        assertEquals(1, depths[1])
        assertEquals(2, depths[2])
    }

    // Helper function to format hierarchy for easy comparison
    private fun formatHierarchy(hierarchy: Hierarchy): String {
        return (0 until hierarchy.size).joinToString(", ") { i ->
            "${hierarchy.nodeId(i)}:${hierarchy.depth(i)}"
        }
    }
}