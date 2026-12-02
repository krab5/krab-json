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

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.krab.json.*;
import org.krab.json.util.JsonObjectBuilder;

/// Test case for testing JSON paths expressed directly as sequences of fragments.
/// 
/// @author krab5
/// @version 1.0
public class JsonPathTest {
	private static void containsAll(Collection<? extends JsonValue> result, JsonValue... content) {
		assertEquals(content.length, result.size(), "number of results is not right");
		for (JsonValue ct : content) {
			assertTrue(result.stream().anyMatch(x -> x.equals(ct)),
				String.format(
					"%s (%s) is not contained in the result", ct.toString(), ct.getClass().getSimpleName())
				);
		}
	}
	
	JsonObject object;
	JsonFactory factory = JsonFactory.DEFAULT_FACTORY;

	@BeforeEach
	public void setUp() {
		// { "abc" : {
		//		"def" : 123,
		// 		"abc" : false,
		//      "test" : [28, 29, 30],
		//      "abcde" : {
		//			"abc" : "def",
		//			"def" : "abc" },
		//      "abbbbc" : 27.0 },
		//	 "yes" : 0,
		//   "no" : true,
		//   "values" : ["a", "b", "c"],
		//   "objects" : [
		//   	{ "abc" : 1, "def" : 2 },
		//		{ "abc" : 195, "def" : 196 }]}
		this.object = new JsonObjectBuilder(this.factory)
			.addObject("abc", ob -> ob
				.add("def", 123)
				.add("abc", false)
				.addArray("test", ab -> ab
					.add(28)
					.add(29)
					.add(30))
				.addObject("abcde", ob2 -> ob2
					.add("abc", "def")
					.add("def", "abc"))
				.add("abbbbc", 27.0))
			.add("yes", 0)
			.add("no", true)
			.addArray("values", ab -> ab
				.add("a")
				.add("b")
				.add("c"))
			.addArray("objects", ab -> ab
				.addObject(ob -> ob
					.add("abc", 1)
					.add("def", 2))
				.addObject(ob -> ob
					.add("abc", 195)
					.add("def", 196)))
			.build();
	}
	
	@Test
	public void testSimple1() {
		JsonPath jsonPath = new JsonPath(List.of( // /yes -> 0
				new ObjectPathFragment(new GlobStringValueMatcher("yes")),
				new ValuePathFragment(new NumberValueMatcher(
						new NumberValueMatcher.Bound(), new NumberValueMatcher.Bound()), FragmentType.ANY_TYPE)
			));
		Collection<? extends JsonValue> result = jsonPath.filter(this.object);
		containsAll(result,
				this.factory.makeValue(0));
	}
	
	@Test
	public void testSimple2() {
		JsonPath jsonPath = new JsonPath(List.of( // /no -> true
				new ObjectPathFragment(new GlobStringValueMatcher("no")),
				new ValuePathFragment(new BooleanValueMatcher(true), FragmentType.BOOLEAN)
			));
		Collection<? extends JsonValue> result = jsonPath.filter(this.object);
		containsAll(result,
				this.factory.makeValue(true));
	}
	
	@Test
	public void testSimplePath1() {
		JsonPath jsonPath = new JsonPath(List.of( // /abc/abcde/abc -> "def"
				new ObjectPathFragment(new GlobStringValueMatcher("abc")),
				new ObjectPathFragment(new GlobStringValueMatcher("abcde")),
				new ObjectPathFragment(new GlobStringValueMatcher("abc"))
			));
		Collection<? extends JsonValue> result = jsonPath.filter(this.object);
		containsAll(result,
				this.factory.makeValue("def"));
	}
	
	@Test
	public void testSimplePathArray() {
		JsonPath jsonPath = new JsonPath(List.of( // /objects/[1]/abc -> 195
				new ObjectPathFragment(new GlobStringValueMatcher("objects")),
				new ArrayPathFragment(Optional.of(new ArrayIndices(new ArrayIndices.Range(1, 1)))),
				new ObjectPathFragment(new GlobStringValueMatcher("abc"))
			));
		Collection<? extends JsonValue> result = jsonPath.filter(this.object);
		containsAll(result,
				this.factory.makeValue(195));
	}
	
	@Test
	public void testArrayRange() {
		JsonPath jsonPath = new JsonPath(List.of( // /objects/[*]/abc -> 2, 196
				new ObjectPathFragment(new GlobStringValueMatcher("objects")),
				new ArrayPathFragment(Optional.empty()),
				new ObjectPathFragment(new GlobStringValueMatcher("def"))
			));
		Collection<? extends JsonValue> result = jsonPath.filter(this.object);
		containsAll(result,
				this.factory.makeValue(2),
				this.factory.makeValue(196));
	}
	
	@Test
	public void testGlob1() {
		JsonPath jsonPath = new JsonPath(List.of( // /abc/abc*/=false
				new ObjectPathFragment(new GlobStringValueMatcher("abc")),
				new ObjectPathFragment(new GlobStringValueMatcher("abc", "")),
				new ValuePathFragment(new BooleanValueMatcher(false), FragmentType.ANY_TYPE)
			));
		Collection<? extends JsonValue> result = jsonPath.filter(this.object);
		containsAll(result,
				this.factory.makeValue(false));
	}
	
	@Test
	public void testGlob2() {
		JsonPath jsonPath = new JsonPath(List.of( // /abc/abc*/=false
				new ObjectPathFragment(new GlobStringValueMatcher("abc")),
				new ObjectPathFragment(new GlobStringValueMatcher("abc", "")),
				new ValuePathFragment(new BooleanValueMatcher(false), FragmentType.ANY_TYPE)
			));
		Collection<? extends JsonValue> result = jsonPath.filter(this.object);
		containsAll(result,
				this.factory.makeValue(false));
	}
	
	@Test
	public void testGlob3() {
		JsonPath jsonPath = new JsonPath(List.of( // /abc/a*c
				new ObjectPathFragment(new GlobStringValueMatcher("abc")),
				new ObjectPathFragment(new GlobStringValueMatcher("a", "c"))
			));
		Collection<? extends JsonValue> result = jsonPath.filter(this.object);
		System.out.println(result.toString());
		containsAll(result,
				this.factory.makeValue(false),
				this.factory.makeValue(27.0));
	}
	
	@Test
	public void testGlob4() {
		JsonPath jsonPath = new JsonPath(List.of( // /abc/a*c/=*::decimal
				new ObjectPathFragment(new GlobStringValueMatcher("abc")),
				new ObjectPathFragment(new GlobStringValueMatcher("a", "c")),
				new ValuePathFragment(new AnyValueMatcher(FragmentType.ANY_TYPE), FragmentType.NUMBER)
			));
		Collection<? extends JsonValue> result = jsonPath.filter(this.object);
		containsAll(result,
				this.factory.makeValue(27.0));
	}

}
