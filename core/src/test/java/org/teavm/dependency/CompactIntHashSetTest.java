/*
 *  Copyright 2026 Trident contributors.
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package org.teavm.dependency;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import com.carrotsearch.hppc.IntContainer;
import com.carrotsearch.hppc.cursors.IntCursor;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;
import org.junit.Test;

public class CompactIntHashSetTest {
    @Test
    public void emptySet() {
        var set = new CompactIntHashSet();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
        assertFalse(set.contains(0));
        assertFalse(set.remove(0));
        assertArrayEquals(new int[0], set.toArray());
        assertFalse(set.iterator().hasNext());
    }

    @Test
    public void sparseSetStaysSortedAndDeduplicates() {
        var set = new CompactIntHashSet();
        int[] values = { 40, 3, 17, 0, 63, 64, 1, 62, 65 };
        for (int value : values) {
            assertTrue(set.add(value));
        }
        var reference = new java.util.TreeSet<Integer>();
        for (int value : values) {
            reference.add(value);
        }
        for (int value : values) {
            assertFalse(set.add(value));
        }
        assertEquals(reference.size(), set.size());
        assertArrayEquals(toIntArray(reference), set.toArray());
        assertTrue(set.contains(65));
        assertFalse(set.contains(66));
        assertFalse(set.contains(-1));
    }

    @Test
    public void promotionToBlocksPreservesMembershipAndIteration() {
        var set = new CompactIntHashSet();
        var reference = new TreeSet<Integer>();
        var random = new Random(1234567L);
        for (int i = 0; i < 2000; ++i) {
            int value = random.nextInt(100_000);
            boolean added = set.add(value);
            boolean referenceAdded = reference.add(value);
            assertEquals(referenceAdded, added);
        }
        assertTrue(set.size() > 64);
        assertArrayEquals(toIntArray(reference), set.toArray());

        var iterated = new ArrayList<Integer>();
        for (IntCursor cursor : set) {
            iterated.add(cursor.value);
        }
        assertEquals(new ArrayList<>(reference), iterated);

        var visited = new ArrayList<Integer>();
        set.forEach((com.carrotsearch.hppc.procedures.IntProcedure) value -> visited.add(value));
        assertEquals(new ArrayList<>(reference), visited);

        int removed = 0;
        for (Integer value : new ArrayList<>(reference)) {
            if ((value & 3) == 0) {
                assertTrue(set.remove(value));
                reference.remove(value);
                ++removed;
            } else {
                assertTrue(set.contains(value));
            }
        }
        assertTrue(removed > 0);
        assertEquals(reference.size(), set.size());
        assertArrayEquals(toIntArray(reference), set.toArray());

        int predicateRemoved = set.removeAll((int value) -> (value & 1) == 0);
        reference.removeIf(value -> (value & 1) == 0);
        assertTrue(predicateRemoved > 0);
        assertEquals(reference.size(), set.size());
        assertArrayEquals(toIntArray(reference), set.toArray());

        set.clear();
        reference.clear();
        assertEquals(0, set.size());
        assertTrue(set.isEmpty());
        assertArrayEquals(new int[0], set.toArray());
    }

    @Test
    public void addAllAndRejectNegativeValues() {
        var source = new CompactIntHashSet();
        for (int i = 100; i >= 0; i -= 3) {
            source.add(i);
        }
        var set = new CompactIntHashSet();
        assertEquals(source.size(), set.addAll((IntContainer) source));
        assertArrayEquals(source.toArray(), set.toArray());

        var second = new CompactIntHashSet();
        second.add(1001);
        second.add(1002);
        int added = set.addAll((Iterable<? extends IntCursor>) second);
        assertEquals(2, added);
        added = set.addAll((Iterable<? extends IntCursor>) second);
        assertEquals(0, added);
        second.add(1003);
        added = set.addAll((Iterable<? extends IntCursor>) second);
        assertEquals(1, added);
        assertEquals(source.size() + 3, set.size());

        try {
            set.add(-1);
            fail("negative value must be rejected");
        } catch (IllegalArgumentException expected) {
            // ok
        }
        assertFalse(set.contains(-1));
    }

    @Test
    public void ensureCapacityDoesNotChangeMembership() {
        var set = new CompactIntHashSet();
        set.ensureCapacity(10_000);
        assertEquals(0, set.size());
        set.add(255);
        set.add(1);
        assertArrayEquals(new int[] { 1, 255 }, set.toArray());
        assertTrue(set.ramBytesAllocated() > 0);
        assertTrue(set.ramBytesUsed() > 0);
        assertFalse(set.visualizeKeyDistribution(10).isEmpty());
    }

    private static int[] toIntArray(TreeSet<Integer> values) {
        int[] result = new int[values.size()];
        int index = 0;
        for (int value : values) {
            result[index++] = value;
        }
        return result;
    }
}
