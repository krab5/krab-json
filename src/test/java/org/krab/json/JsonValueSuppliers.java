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

import java.util.function.Supplier;

import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ArbitrarySupplier;
import net.jqwik.api.providers.TypeUsage;

/// Just a bunch of suppliers for generating JSON values for
/// property-based testing with jqwik. Using a supplier is done
/// in a `@ForAll` or `@From` annotation, which should be combined
/// with the [WithJsonFactory] annotation to actually provide an
/// annotation.
/// 
/// @author krab5
/// @version 1.0
public class JsonValueSuppliers {
	public static abstract class AbstractJsonValueSupplier<T extends JsonValue> implements ArbitrarySupplier<T> {
		abstract Arbitrary<T> withJsonFactory(JsonFactory factory, TypeUsage targetType);
		
		@Override
		public Arbitrary<T> supplyFor(TypeUsage targetType) {
			WithJsonFactory jsonFactory = targetType.findAnnotation(WithJsonFactory.class).orElseThrow(() ->
				new Error("WithJsonFactory MUST supply a JsonFactory instance"));
			try {
				Supplier<? extends JsonFactory> supplier = jsonFactory.value().getConstructor().newInstance();
				return this.withJsonFactory(supplier.get(), targetType);
			} catch (Exception e) {
				throw new Error("Something went terribly wrong", e);
			}
		}
	}
	
	public static class JsonNullSupplier extends AbstractJsonValueSupplier<JsonNull> {
		@Override
		Arbitrary<JsonNull> withJsonFactory(JsonFactory factory, TypeUsage targetType) {
			return Arbitraries.of(factory.makeNull());
		}
	}
	
	public static class JsonBooleanSupplier extends AbstractJsonValueSupplier<JsonBoolean> {
		@Override
		Arbitrary<JsonBoolean> withJsonFactory(JsonFactory factory, TypeUsage targetType) {
			return Arbitraries.of(factory.makeValue(false), factory.makeValue(true));
		}
	}
	
	public static class JsonStringSupplier extends AbstractJsonValueSupplier<JsonString> {
		@Override
		Arbitrary<JsonString> withJsonFactory(JsonFactory factory, TypeUsage targetType) {
			return Arbitraries.strings().map(factory::makeValue);
		}
	}
	
	public static class JsonNumberSupplier extends AbstractJsonValueSupplier<JsonNumber> {
		@Override
		Arbitrary<JsonNumber> withJsonFactory(JsonFactory factory, TypeUsage targetType) {
			return Arbitraries.bigDecimals().map(factory::makeValue);
		}
	}
	
	public static class JsonArraySupplier extends AbstractJsonValueSupplier<JsonArray> {
		@Override
		Arbitrary<JsonArray> withJsonFactory(JsonFactory factory, TypeUsage targetType) {
			return Arbitraries.recursive(
					() -> Arbitraries.of(factory.createArray()),
					acc -> JsonValueSupplier.anyValue(factory, targetType, JsonValueSupplier.maxDepth(targetType))
						.flatMap(v -> acc.map(arr -> { arr.add(v); return arr; })),
					0, 5);
		}
		
	}
	
	public static class JsonObjectSupplier extends AbstractJsonValueSupplier<JsonObject> {

		@Override
		protected Arbitrary<JsonObject> withJsonFactory(JsonFactory factory, TypeUsage targetType) {
			return Arbitraries.recursive(
					() -> Arbitraries.of(factory.createObject()),
					acc -> Arbitraries.strings().flatMap(key ->
						JsonValueSupplier.anyValue(factory, targetType, JsonValueSupplier.maxDepth(targetType))
							.flatMap(val -> acc.map(obj -> { obj.add(key, val); return obj; }))),
					0, 5);
		}
		
	}
	
	public static class JsonValueSupplier extends AbstractJsonValueSupplier<JsonValue> {
		private static enum ValueType {
			NULL, NUMBER, BOOLEAN, STRING, ARRAY, OBJECT
		}
		
		public static int maxDepth(TypeUsage targetType) {
			return targetType.findAnnotation(MaxDepth.class).map(MaxDepth::value).orElse(3);
		}
		
		public static Arbitrary<JsonValue> anyValue(JsonFactory factory, TypeUsage targetType, int depth) {
			return Arbitraries.of(ValueType.class)
					.flatMap(vt -> switch (vt) {
						case NULL: 
							yield new JsonNullSupplier()
								.withJsonFactory(factory, targetType)
								.map(v -> (JsonValue) v);
						case NUMBER:
							yield new JsonNumberSupplier()
								.withJsonFactory(factory, targetType)
								.map(v -> (JsonValue) v);
						case BOOLEAN:
							yield new JsonBooleanSupplier()
								.withJsonFactory(factory, targetType)
								.map(v -> (JsonValue) v);
						case STRING:
							yield new JsonStringSupplier()
								.withJsonFactory(factory, targetType)
								.map(v -> (JsonValue) v);
						case ARRAY:
							if (depth > 0)
								yield Arbitraries.recursive(
										() -> Arbitraries.of(factory.createArray()),
										acc -> anyValue(factory, targetType, depth - 1)
											.flatMap(val -> acc.map(arr -> { arr.add(val); return arr; })),
										0, 20
									).map(v -> (JsonValue) v);
							else
								yield new JsonNullSupplier()
									.withJsonFactory(factory, targetType)
									.map(v -> (JsonValue) v);
						case OBJECT:
							if (depth > 0)
								yield Arbitraries.recursive(
										() -> Arbitraries.of(factory.createObject()),
										acc -> anyValue(factory, targetType, depth - 1)
											.flatMap(val -> Arbitraries.strings()
												.flatMap(key -> acc
													.map(obj -> { obj.add(key, val); return obj; }))),
										0, 20
									).map(v -> (JsonValue) v);
							else
								yield new JsonNullSupplier()
									.withJsonFactory(factory, targetType)
									.map(v -> (JsonValue) v);
					});
		}
		
		@Override
		protected Arbitrary<JsonValue> withJsonFactory(JsonFactory factory, TypeUsage targetType) {
			return anyValue(factory, targetType, maxDepth(targetType));
		}
		
	}
}
