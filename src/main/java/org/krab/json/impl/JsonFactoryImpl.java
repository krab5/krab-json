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
package org.krab.json.impl;

import java.io.Reader;
import java.util.Collection;
import java.util.Map;

import org.krab.json.*;
import org.krab.json.impl.parsing.BulkLexer;
import org.krab.json.impl.parsing.Lexer;
import org.krab.json.impl.parsing.Parser;
import org.krab.json.impl.parsing.StreamingLexer;
import org.krab.json.io.JsonParser;

/// This library's implementation of the [JsonFactory][org.krab.json.JsonFactory]
/// interface, which is the factory entry point for the whole implementation.
/// 
/// Any custom implementation of the library's interfaces shall begin by providing
/// such a factory implementation. Of course, an implementation may use this
/// library's implementations for some of its own implementations.
/// 
/// Concretely, the factory simply instantiates the right class for each method.
/// 
/// @author krab5
/// @version 1.0
public class JsonFactoryImpl implements JsonFactory {
	
	/// The constructor.
	public JsonFactoryImpl() {}

	/// {@inheritDoc}
	@Override
	public JsonNumber makeValue(Number value) {
		return new JsonNumberImpl(value);
	}
	
	/// {@inheritDoc}
	@Override
	public JsonNumber makeValue(int value) {
		return this.makeValue(Integer.valueOf(value));
	}
	
	/// {@inheritDoc}
	@Override
	public JsonNumber makeValue(double value) {
		return this.makeValue(Double.valueOf(value));
	}

	/// {@inheritDoc}
	@Override
	public JsonBoolean makeValue(boolean value) {
		return new JsonBooleanImpl(value);
	}

	/// {@inheritDoc}
	@Override
	public JsonString makeValue(String value) {
		return new JsonStringImpl(value);
	}
	
	/// {@inheritDoc}
	@Override
	public JsonValue makeNull() {
		return new JsonNullImpl();
	}

	/// {@inheritDoc}
	@Override
	public JsonObject createObject() {
		return new JsonObjectImpl();
	}

	/// {@inheritDoc}
	@Override
	public JsonObject createObject(Map<String, ? extends JsonValue> input) {
		return new JsonObjectImpl(input);
	}

	/// {@inheritDoc}
	@Override
	public JsonArray createArray() {
		return new JsonArrayImpl();
	}

	/// {@inheritDoc}
	@Override
	public JsonArray createArray(Collection<? extends JsonValue> input) {
		return new JsonArrayImpl(input);
	}
	
	/// {@inheritDoc}
	@Override
	public JsonParser createParser(String source, Reader reader, JsonParser.Type type) {
		Lexer lexer = type == JsonParser.Type.STREAMING 
				? new StreamingLexer(source, reader)
				: new BulkLexer(source, reader);
		return new Parser(this, lexer);
	}

}
