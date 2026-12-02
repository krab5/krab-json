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

/// Test case for glob matching, where globs are expressed as _strings_.
/// 
/// @author krab5
/// @version 1.0
public class GlobStringTest {
	
	@Test
	public void testNoGlob1() {
		GlobStringValueMatcher matcher = GlobStringValueMatcher.fromString("abcd");
		assertTrue(matcher.matches("abcd"));
	}
	
	@Test
	public void testNoGlob2() {
		GlobStringValueMatcher matcher = GlobStringValueMatcher.fromString("abcd");
		assertFalse(matcher.matches("abc"));
	}
	
	@Test
	public void testPrefix1() {
		GlobStringValueMatcher matcher = GlobStringValueMatcher.fromString("abc*");
		assertTrue(matcher.matches("abcdefg"));
	}
	
	@Test
	public void testPrefix2() {
		GlobStringValueMatcher matcher = GlobStringValueMatcher.fromString("abc*");
		assertFalse(matcher.matches("abdefg"));
	}
	
	@Test
	public void testPrefix3() {
		GlobStringValueMatcher matcher = GlobStringValueMatcher.fromString("abc*");
		assertTrue(matcher.matches("abc"));
	}
	
	@Test
	public void testSuffix1() {
		GlobStringValueMatcher matcher = GlobStringValueMatcher.fromString("*def");
		assertTrue(matcher.matches("abcdef"));
	}
	
	@Test
	public void testSuffix2() {
		GlobStringValueMatcher matcher = GlobStringValueMatcher.fromString("*def");
		assertFalse(matcher.matches("abcef"));
	}
	
	@Test
	public void testSuffix3() {
		GlobStringValueMatcher matcher = GlobStringValueMatcher.fromString("*def");
		assertTrue(matcher.matches("def"));
	}
	
	@Test
	public void testInfix1() {
		GlobStringValueMatcher matcher = GlobStringValueMatcher.fromString("abc*def");
		assertTrue(matcher.matches("abcdef"));
	}
	
	@Test
	public void testInfix2() {
		GlobStringValueMatcher matcher = GlobStringValueMatcher.fromString("abc*def");
		assertTrue(matcher.matches("abcxxxxxxxxdef"));
	}
	
	@Test
	public void testInfix3() {
		GlobStringValueMatcher matcher = GlobStringValueMatcher.fromString("abc*def");
		assertFalse(matcher.matches("abcef"));
	}
	
	@Test
	public void testNominal1() {
		GlobStringValueMatcher matcher = GlobStringValueMatcher.fromString("*abc*def*");
		assertTrue(matcher.matches("abcdef"));
	}
	
	@Test
	public void testNominal2() {
		GlobStringValueMatcher matcher = GlobStringValueMatcher.fromString("*abc*def*");
		assertTrue(matcher.matches("xxxxabcdef"));
	}
	
	@Test
	public void testNominal3() {
		GlobStringValueMatcher matcher = GlobStringValueMatcher.fromString("*abc*def*");
		assertTrue(matcher.matches("abcxxxxxdef"));
	}
	
	@Test
	public void testNominal4() {
		GlobStringValueMatcher matcher = GlobStringValueMatcher.fromString("*abc*def*");
		assertTrue(matcher.matches("abcdefxxxxxxxxx"));
	}
	
	@Test
	public void testNominal5() {
		GlobStringValueMatcher matcher = GlobStringValueMatcher.fromString("*abc*def*");
		assertTrue(matcher.matches("xxabcxxxdefxxx"));
	}

	@Test
	public void testEscaped1() {
		GlobStringValueMatcher matcher = GlobStringValueMatcher.fromString("ab\\**cd\\*");
		assertTrue(matcher.matches("ab*xxxxxcd*"));
	}
	
	@Test
	public void testEscaped2() {
		GlobStringValueMatcher matcher = GlobStringValueMatcher.fromString("ab\\**cd\\*");
		assertFalse(matcher.matches("abxxxxxcd*"));
	}
	
	@Test
	public void testEdge1() {
		GlobStringValueMatcher matcher = GlobStringValueMatcher.fromString("a*c");
		assertTrue(matcher.matches("abxxxxxc"));
	}

}
