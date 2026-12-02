/* krab-json - Krab's lightweight JSON library
 * Copyright (C) 2026 krab5
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 */
package org.krab.json.path;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import java.util.Iterator;

/// Test case for the array indices mechanisms in paths.
/// 
/// @author krab5
/// @version 1.0
public class ArrayIndicesTest {
	public static void checkSequence(Iterable<Integer> actual, int... expected) {
		Iterator<Integer> it = actual.iterator();
		for (int i : expected) {
			assertTrue(it.hasNext(), "input does not have the same size");
			assertEquals(i, (int) it.next());
		}
		assertFalse(it.hasNext(), "input does not have the same size");
	}

	@Test
	public void testExact() {
		ArrayIndices ai = new ArrayIndices(
				new ArrayIndices.Range(0)
			);
		checkSequence(ai, 0);
	}
	
	@Test
	public void testSimpleRange() {
		ArrayIndices ai = new ArrayIndices(
				new ArrayIndices.Range(4, 9)
			);
		checkSequence(ai, 4, 5, 6, 7, 8, 9);
	}
	
	@Test
	public void testDisjointRanges() {
		ArrayIndices ai = new ArrayIndices(
				new ArrayIndices.Range(1, 3),
				new ArrayIndices.Range(5),
				new ArrayIndices.Range(9, 10)
			);
		checkSequence(ai, 1, 2, 3, 5, 9, 10);
	}
	
	@Test
	public void testUnsorted() {
		ArrayIndices ai = new ArrayIndices(
				new ArrayIndices.Range(9, 10),
				new ArrayIndices.Range(1, 3),
				new ArrayIndices.Range(5)
			);
		checkSequence(ai, 1, 2, 3, 5, 9, 10);
	}
	
	@Test
	public void testUnnormalized1() {
		ArrayIndices ai = new ArrayIndices(
				new ArrayIndices.Range(1, 3),
				new ArrayIndices.Range(3, 5)
			);
		checkSequence(ai, 1, 2, 3, 4, 5);
	}
	
	@Test
	public void testUnnormalized2() {
		ArrayIndices ai = new ArrayIndices(
				new ArrayIndices.Range(1, 3),
				new ArrayIndices.Range(2, 5)
			);
		checkSequence(ai, 1, 2, 3, 4, 5);
	}
	
	@Test
	public void testUnnormalized3() {
		ArrayIndices ai = new ArrayIndices(
				new ArrayIndices.Range(3, 4),
				new ArrayIndices.Range(2, 5)
			);
		checkSequence(ai, 2, 3, 4, 5);
	}

}
