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
package org.krab.json;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;

/// Generic test cases for testing JSON implementation. The class is
/// "parameterized" by a factory (through the abstract [#getFactory()]
/// method), and testing a concrete implementation is done by subclassing
/// this class.
/// 
/// @author krab5
/// @version 1.0
public abstract class JsonTest {
	
	abstract JsonFactory getFactory();
	
	@Nested
	class JsonEqualityTest {
		static void assertReflexive(JsonValue value) {
			assertTrue(value.equals(value),
					"equality on " + value.getClass().getCanonicalName() + " must be reflexive");
		}
		
		static void assertSymmetric(JsonValue value1, JsonValue value2) {
			assertTrue(value1.equals(value2) == value2.equals(value1),
					"equality on " + value1.getClass().getCanonicalName() + " must be symmetric");
		}
		
		@Test
		public void testHeterogeneous1() {
			JsonValue v1 = JsonTest.this.getFactory().makeValue(true);
			JsonValue v2 = JsonTest.this.getFactory().makeValue("abc");
			assertFalse(v1.equals(v2),
					"two values of different nature cannot be equal");
		}
		
		@Test
		public void testHeterogeneous2() {
			JsonValue v1 = JsonTest.this.getFactory().makeValue(123);
			JsonValue v2 = JsonTest.this.getFactory().makeValue("123");
			assertFalse(v1.equals(v2),
					"two values of different nature cannot be equal");
		}
	}
	
	@Nested
	class JsonNullTest {
		@Test
		public void testEquality() {
			JsonNull n1 = JsonTest.this.getFactory().makeNull();
			JsonNull n2 = JsonTest.this.getFactory().makeNull();
			assertTrue(n1.equals(n2), "null values are always equal");
			assertTrue(n2.equals(n1), "null values are always equal, and equality is symmetric");
		}
		
	}

	@Nested
	class JsonBooleanTest {
		@Test
		public void testConsistency1() {
			JsonBoolean b1 = JsonTest.this.getFactory().makeValue(true);
			assertEquals(true, b1.getValue(),
					"getValue() should return what the value was initially or what it was set to");
		}
		
		@Test
		public void testConsistency2() {
			JsonBoolean b1 = JsonTest.this.getFactory().makeValue(false);
			assertEquals(false, b1.getValue(),
					"getValue() should return what the value was initially or what it was set to");
		}
		
		@Test
		public void testSet() {
			JsonBoolean b1 = JsonTest.this.getFactory().makeValue(false);
			b1.setValue(true);
			assertEquals(true, b1.getValue(),
					"getValue() should return what the value was initially or what it was set to");
		}
		
		@Test
		public void testEquality1() {
			JsonBoolean b1 = JsonTest.this.getFactory().makeValue(false);
			JsonBoolean b2 = JsonTest.this.getFactory().makeValue(false);
			assertTrue(b1.equals(b2),
					"equality between two JSON booleans of same value shall return true");
		}
		
		@Test
		public void testEquality2() {
			JsonBoolean b1 = JsonTest.this.getFactory().makeValue(false);
			JsonBoolean b2 = JsonTest.this.getFactory().makeValue(true);
			assertFalse(b1.equals(b2),
					"equality between two JSON booleans of a different value shall return false");
		}
	}
	
	@Nested
	class JsonStringTest {
		@Test
		public void testConsistency1() {
			JsonString s1 = JsonTest.this.getFactory().makeValue("");
			assertEquals("", s1.getValue(),
					"getValue() should return what the value was initially or what it was set to");
		}
		
		@Test
		public void testConsistency2() {
			JsonString s1 = JsonTest.this.getFactory().makeValue("abc def ghi");
			assertEquals("abc def ghi", s1.getValue(),
					"getValue() should return what the value was initially or what it was set to");
		}
		
		@Test
		public void testSet() {
			JsonString s1 = JsonTest.this.getFactory().makeValue("abc");
			s1.setValue("def");
			assertEquals("def", s1.getValue(),
					"getValue() should return what the value was initially or what it was set to");
		}
		
		@Test
		public void testEquality1() {
			JsonString s1 = JsonTest.this.getFactory().makeValue("123");
			JsonString s2 = JsonTest.this.getFactory().makeValue("123");
			assertTrue(s1.equals(s2),
					"equality between two JSON strings of same value shall return true");
		}
		
		@Test
		public void testEquality2() {
			JsonString s1 = JsonTest.this.getFactory().makeValue("123");
			JsonString s2 = JsonTest.this.getFactory().makeValue("abc");
			assertFalse(s1.equals(s2),
					"equality between two JSON strings of different values shall return false");
		}
	}
	
	@Nested
	class JsonNumberTest {
		@Test
		public void testConsistencyInt() {
			JsonNumber n1 = JsonTest.this.getFactory().makeValue(12745);
			assertEquals(12745, n1.getValue().intValue(),
					"getValue() should return what the value was initially or what it was set to");
		}
		
		@Test
		public void testConsistencyDouble() {
			JsonNumber n1 = JsonTest.this.getFactory().makeValue(71.697e23);
			assertEquals(71.697e23, n1.getValue().doubleValue(), 1e-6,
					"getValue() should return what the value was initially or what it was set to");
		}
		
		@Test
		public void testConsistenctyBigInteger() {
			JsonNumber n1 = JsonTest.this.getFactory().makeValue(new BigInteger("18273918203899293810238829"));
			assertEquals(new BigInteger("18273918203899293810238829"), n1.getValue(),
					"getValue() should return what the value was initially or what it was set to");
		}
		
		@Test
		public void testHomogenous() {
			JsonNumber n1 = JsonTest.this.getFactory().makeValue(700);
			n1.setValue(Integer.valueOf(695));
			assertEquals(695, n1.getValue(), // Implicit conversion
					"getValue() should return what the value was initially or what it was set to");
		}
		
		@Test
		public void testHeterogeneous() {
			JsonNumber n1 = JsonTest.this.getFactory().makeValue(31.871);
			n1.setValue(Long.valueOf(81999991L));
			assertEquals(81999991L, n1.getValue(), // Implicit conversion
					"getValue() should return what the value was initially or what it was set to");
		}
		
		@Test
		public void testEquality1() {
			JsonNumber n1 = JsonTest.this.getFactory().makeValue(999);
			JsonNumber n2 = JsonTest.this.getFactory().makeValue(999);
			assertTrue(n1.equals(n2),
					"equality between two JSON numbers of same value shall return true");
		}
		
		@Test
		public void testEquality2() {
			JsonNumber n1 = JsonTest.this.getFactory().makeValue(999);
			JsonNumber n2 = JsonTest.this.getFactory().makeValue(78109L);
			assertFalse(n1.equals(n2),
					"equality between two JSON numbers of different values shall return false");
		}
	}
	
	@Nested
	class JsonArrayTest {
		@Test
		public void testEmptyArray() {
			JsonArray arr = JsonTest.this.getFactory().createArray();
			assertEquals(0, arr.getSize(),
					"upon creation, an array must have a size of 0");
		}
		
		@Test
		public void testSize() {
			JsonArray arr = JsonTest.this.getFactory().createArray();
			arr.add(JsonTest.this.getFactory().makeValue(123));
			arr.add(JsonTest.this.getFactory().makeValue(true));
			arr.add(JsonTest.this.getFactory().makeValue("abc"));
			assertEquals(3, arr.getSize(),
					"after three call to 'add', the array must have a size of 3");
		}
		
		@Test
		public void testAccessInBounds() {
			JsonArray arr = JsonTest.this.getFactory().createArray();
			arr.add(JsonTest.this.getFactory().makeValue(123));
			arr.add(JsonTest.this.getFactory().makeValue(true));
			arr.add(JsonTest.this.getFactory().makeValue("abc"));
			assertEquals(
					JsonTest.this.getFactory().makeValue(123),
					arr.get(0),
					"array at index 0 must contain the first item added to it"
				);
			assertEquals(
					JsonTest.this.getFactory().makeValue(true),
					arr.get(1),
					"array at index 1 must contain the second item added to it"
				);
			assertEquals(
					JsonTest.this.getFactory().makeValue("abc"),
					arr.get(2),
					"array at index 2 must contain the third item added to it"
				);
		}
		
		@Test
		public void testAccessOutOfBounds() {
			JsonArray arr = JsonTest.this.getFactory().createArray();
			arr.add(JsonTest.this.getFactory().makeValue(123));
			arr.add(JsonTest.this.getFactory().makeValue(true));
			arr.add(JsonTest.this.getFactory().makeValue("abc"));
			assertEquals(
					JsonTest.this.getFactory().makeNull(),
					arr.get(15),
					"array accessed out of bounds shall return the null value (JsonNull)"
				);
		}
		
		@Test
		public void testEquality1() {
			JsonArray arr1 = JsonTest.this.getFactory().createArray();
			arr1.add(JsonTest.this.getFactory().makeValue(123));
			arr1.add(JsonTest.this.getFactory().makeValue(true));
			arr1.add(JsonTest.this.getFactory().makeValue("abc"));
			JsonArray arr2 = JsonTest.this.getFactory().createArray();
			arr2.add(JsonTest.this.getFactory().makeValue(123));
			arr2.add(JsonTest.this.getFactory().makeValue(true));
			arr2.add(JsonTest.this.getFactory().makeValue("abc"));
			assertTrue(arr1.equals(arr2),
					"arrays with the same elements in the same order shall be equal");
		}
		
		@Test
		public void testEquality2() {
			JsonArray arr1 = JsonTest.this.getFactory().createArray();
			arr1.add(JsonTest.this.getFactory().makeValue(123));
			arr1.add(JsonTest.this.getFactory().makeValue(true));
			arr1.add(JsonTest.this.getFactory().makeValue("abc"));
			JsonArray arr2 = JsonTest.this.getFactory().createArray();
			arr2.add(JsonTest.this.getFactory().makeValue("abc"));
			arr2.add(JsonTest.this.getFactory().makeValue(123));
			arr2.add(JsonTest.this.getFactory().makeValue(true));
			assertFalse(arr1.equals(arr2),
					"arrays with the same elements in a different order shall not be equal");
		}
		
		@Test
		public void testEquality3() {
			JsonArray arr1 = JsonTest.this.getFactory().createArray();
			arr1.add(JsonTest.this.getFactory().makeValue(123));
			arr1.add(JsonTest.this.getFactory().makeValue(true));
			arr1.add(JsonTest.this.getFactory().makeValue("abc"));
			arr1.add(JsonTest.this.getFactory().makeValue(12.5));
			JsonArray arr2 = JsonTest.this.getFactory().createArray();
			arr2.add(JsonTest.this.getFactory().makeValue("abc"));
			arr2.add(JsonTest.this.getFactory().makeValue(123));
			arr2.add(JsonTest.this.getFactory().makeValue(true));
			assertFalse(arr1.equals(arr2),
					"arrays of different sizes shall not be equal");
		}
		
		@Test
		public void testIterator() {
			JsonArray arr = JsonTest.this.getFactory().createArray();
			arr.add(JsonTest.this.getFactory().makeValue(123));
			arr.add(JsonTest.this.getFactory().makeValue(true));
			arr.add(JsonTest.this.getFactory().makeValue("abc"));
			Iterator<JsonValue> it = arr.iterator();
			assertEquals(JsonTest.this.getFactory().makeValue(123), it.next(),
					"array iterator shall return elements in the order they were added");
			assertEquals(JsonTest.this.getFactory().makeValue(true), it.next(),
					"array iterator shall return elements in the order they were added");
			assertEquals(JsonTest.this.getFactory().makeValue("abc"), it.next(),
					"array iterator shall return elements in the order they were added");
			assertFalse(it.hasNext(),
					"array iterator shall not continue past the array's bound");
		}
		
		@Test
		public void testCreationByCopy() {
			List<JsonValue> values = new ArrayList<>();
			values.add(JsonTest.this.getFactory().makeValue(true));
			values.add(JsonTest.this.getFactory().makeValue("false"));
			JsonArray arr1 = JsonTest.this.getFactory().createArray(values);
			JsonArray arr2 = JsonTest.this.getFactory().createArray();
			arr2.add(JsonTest.this.getFactory().makeValue(true));
			arr2.add(JsonTest.this.getFactory().makeValue("false"));
			
			values.add(JsonTest.this.getFactory().makeValue(111));
			
			assertEquals(arr2.getSize(), arr1.getSize(),
					"adding to the list passed to createArray(Collection) after the creation shall" +
			        "not modify the array");
			assertEquals(arr2, arr1,
					"adding to the list passed to createArray(Collection) after the creation shall" +
					"not modify the array");
		}
	}
	
	@Nested
	class JsonObjectTest {
		@Test
		public void testSimpleAccess1() {
			JsonObject obj = JsonTest.this.getFactory().createObject();
			obj.add("key", JsonTest.this.getFactory().makeValue("value"));
			assertEquals(JsonTest.this.getFactory().makeValue("value"), obj.get("key"),
					"accessing a key added with a value shall return that value (semantically)");
		}
		
		@Test
		public void testSimpleAccess2() {
			JsonObject obj = JsonTest.this.getFactory().createObject();
			obj.add("key1", JsonTest.this.getFactory().makeValue(123));
			obj.add("key2", JsonTest.this.getFactory().makeValue("123"));
			assertEquals(JsonTest.this.getFactory().makeValue("123"), obj.get("key2"),
					"accessing a key added with a value shall return that value (semantically)");
		}
		
		@Test
		public void testAccessNull() {
			JsonObject obj = JsonTest.this.getFactory().createObject();
			obj.add("key1", JsonTest.this.getFactory().makeValue(123));
			obj.add("key2", JsonTest.this.getFactory().makeValue("123"));
			assertEquals(JsonTest.this.getFactory().makeNull(), obj.get("key3"),
					"accessing a non existent key in an object shall return the JSON null value (JsonNull)");
		}
		
		@Test
		public void testOverwrite1() {
			JsonObject obj = JsonTest.this.getFactory().createObject();
			obj.add("key", JsonTest.this.getFactory().makeValue(123));
			obj.add("key", JsonTest.this.getFactory().makeValue("456"));
			assertEquals(JsonTest.this.getFactory().makeValue("456"), obj.get("key"),
					"adding an existing key to an object shall overwrite its value");
		}
		
		@Test
		public void testOverwrite2() {
			JsonObject obj = JsonTest.this.getFactory().createObject();
			obj.add("key", JsonTest.this.getFactory().makeValue(123));
			obj.add("key", JsonTest.this.getFactory().makeValue("456"));
			obj.add("key", JsonTest.this.getFactory().makeValue(false));
			assertEquals(JsonTest.this.getFactory().makeValue(false), obj.get("key"),
					"adding an existing key to an object shall overwrite its value");
		}
		
		@Test
		public void testConsistency() {
			JsonObject obj = JsonTest.this.getFactory().createObject();
			obj.add("key1", JsonTest.this.getFactory().makeValue(123));
			obj.add("key2", JsonTest.this.getFactory().makeValue("123"));
			obj.add("key3", JsonTest.this.getFactory().makeValue(123.0));
			assertTrue(obj.keyList().contains("key1"),
					"adding a key to the object must add it to the key list");
			assertTrue(obj.keyList().contains("key2"),
					"adding a key to the object must add it to the key list");
			assertTrue(obj.keyList().contains("key3"),
					"adding a key to the object must add it to the key list");
		}
		
		@Test
		public void testCannonicity() {
			JsonObject obj = JsonTest.this.getFactory().createObject();
			obj.add("key3", JsonTest.this.getFactory().makeValue(123));
			obj.add("key4", JsonTest.this.getFactory().makeValue("123"));
			obj.add("key1", JsonTest.this.getFactory().makeValue(123.0));
			assertEquals(List.of("key3", "key4", "key1"), obj.keyList(),
					"the key list must enforce the order in which the key are added");
		}
		
		@Test
		public void testEqualitySameOrder() {
			JsonObject obj1 = JsonTest.this.getFactory().createObject();
			obj1.add("key1", JsonTest.this.getFactory().makeValue(true));
			obj1.add("key2", JsonTest.this.getFactory().makeValue("abc"));
			obj1.add("key3", JsonTest.this.getFactory().makeValue(123));
			JsonObject obj2 = JsonTest.this.getFactory().createObject();
			obj2.add("key1", JsonTest.this.getFactory().makeValue(true));
			obj2.add("key2", JsonTest.this.getFactory().makeValue("abc"));
			obj2.add("key3", JsonTest.this.getFactory().makeValue(123));
			assertTrue(obj1.equals(obj2),
					"two objects with the same key-value pairs must be equal");
		}
		
		@Test
		public void testEqualityDifferentOrder() {
			JsonObject obj1 = JsonTest.this.getFactory().createObject();
			obj1.add("key1", JsonTest.this.getFactory().makeValue(true));
			obj1.add("key2", JsonTest.this.getFactory().makeValue("abc"));
			obj1.add("key3", JsonTest.this.getFactory().makeValue(123));
			obj1.add("key4", JsonTest.this.getFactory().makeValue(4.56));
			JsonObject obj2 = JsonTest.this.getFactory().createObject();
			obj2.add("key1", JsonTest.this.getFactory().makeValue(true));
			obj2.add("key3", JsonTest.this.getFactory().makeValue(123));
			obj2.add("key2", JsonTest.this.getFactory().makeValue("abc"));
			obj2.add("key4", JsonTest.this.getFactory().makeValue(4.56));
			assertTrue(obj1.equals(obj2),
					"two objects with the same key-value pairs must be equal, idependently of key order");
		}
		
		@Test
		public void testEqualityDifferentKeys() {
			JsonObject obj1 = JsonTest.this.getFactory().createObject();
			obj1.add("key1", JsonTest.this.getFactory().makeValue(true));
			obj1.add("key2", JsonTest.this.getFactory().makeValue("abc"));
			obj1.add("key3", JsonTest.this.getFactory().makeValue(123));
			obj1.add("key4", JsonTest.this.getFactory().makeValue(4.56));
			JsonObject obj2 = JsonTest.this.getFactory().createObject();
			obj2.add("key1", JsonTest.this.getFactory().makeValue(true));
			obj2.add("key2", JsonTest.this.getFactory().makeValue(123));
			obj2.add("key3", JsonTest.this.getFactory().makeValue("abc"));
			obj2.add("key5", JsonTest.this.getFactory().makeValue(4.56));
			assertFalse(obj1.equals(obj2),
					"two objects with different key-value pairs must not be equal");
		}
		
		@Test
		public void testEqualityDifferentValues() {
			JsonObject obj1 = JsonTest.this.getFactory().createObject();
			obj1.add("key1", JsonTest.this.getFactory().makeValue(true));
			obj1.add("key2", JsonTest.this.getFactory().makeValue("abc"));
			obj1.add("key3", JsonTest.this.getFactory().makeValue(123));
			JsonObject obj2 = JsonTest.this.getFactory().createObject();
			obj2.add("key1", JsonTest.this.getFactory().makeValue(false));
			obj2.add("key2", JsonTest.this.getFactory().makeValue("abc"));
			obj2.add("key3", JsonTest.this.getFactory().makeValue(123));
			assertFalse(obj1.equals(obj2),
					"two objects with different key-value pairs must not be equal");
		}
		
		@Test
		public void testCreationByCopy() {
			Map<String,JsonValue> map = new HashMap<>();
			map.put("key1", JsonTest.this.getFactory().makeValue(123));
			map.put("key2", JsonTest.this.getFactory().makeValue("abc"));
			JsonObject obj1 = JsonTest.this.getFactory().createObject(map);
			
			map.put("key3", JsonTest.this.getFactory().makeValue(true));
			
			assertEquals(JsonTest.this.getFactory().makeNull(), obj1.get("key3"),
					"adding an entry to the map used with createObject(Map) shall not modify the object");
		}
	}
}
