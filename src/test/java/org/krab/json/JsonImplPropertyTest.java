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

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.function.Supplier;

import org.krab.json.JsonValueSuppliers.JsonValueSupplier;

import net.jqwik.api.*;

/// Property-based testing for this library's default JSON implementation.
/// 
/// If you provide your own implementation, feel free to copy-paste the code
/// and change the result of the factory supplier (I could not figure how
/// to pass an arbitrary factory through an annotation...).
/// 
/// TODO: extend the tests a little bit
/// 
/// @author krab5
/// @version 1.0
@Group
public class JsonImplPropertyTest {
	public static class JsonFactorySupplier implements Supplier<JsonFactory> {
		public JsonFactorySupplier() {}
		
		@Override
		public JsonFactory get() { return JsonFactory.DEFAULT_FACTORY; }
	}
	
	@Property
	void testEqualityReflexive(
			@ForAll(supplier=JsonValueSupplier.class) 
			@WithJsonFactory(JsonFactorySupplier.class)
			@MaxDepth(2)
			JsonValue value) {
		assertEquals(value, value);
	}
	
}
