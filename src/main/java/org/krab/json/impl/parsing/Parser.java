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
package org.krab.json.impl.parsing;

import java.io.IOException;

import org.krab.json.*;
import org.krab.json.exception.JsonParseException;
import org.krab.json.io.JsonParser;

/// This library's implementation of the [JsonParser][org.krab.json.io.JsonParser]
/// interface, which parses a JSON string into a [JsonValue][org.krab.json.JsonValue].
/// 
/// This parser uses a _lexer_, that turns a string into a stream of _tokens_. These
/// tokens are what is being parsed by the parser, and what is effectively turned into
/// a [JsonValue][org.krab.json.JsonValue]. Lexers are specified using the [Lexer]
/// interface, and two implementations are provided: [StreamingLexer] and [BulkLexer].
/// 
/// The parser is perfectly agnostic of the implementation of the base JSON classes,
/// by being parameterized by the factory to be used. In essence, the parser's
/// implementation and the factory's implementation may be change independently from
/// one another.
/// 
/// Technically-wise, this parser is a direct "hand-crafted" implementation of the
/// [grammar found in the JSON spec](https://www.json.org/json-en.html).
/// 
/// @author krab5
/// @version 1.0
public class Parser implements JsonParser {
	/// A class representing a parsing result, which is either a success or... the
	/// end of an array? This code is a bit of boiler plate (more info in the
	/// documentation of [#parseArray()]).
	/// 
	/// The type closely resembles an optional type; it was made to avoid semantical
	/// confusion.
	/// 
	/// @param <T> type contained in this result
	private abstract static sealed class Result<T> permits Success, EndArray {
		/// Default constructor.
		public Result() {}
		
		/// Is this result a success.
		/// 
		/// @return true iff the result a success (i.e., the [Success] subclass)
		public abstract boolean isSuccess();
		
		/// Is this result an end array marker.
		/// 
		/// @return true if the result is end array (i.e., the [EndArray] subclass)
		public abstract boolean isEndArray();
		
		/// Returns the value held by this result. If the value does not exist,
		/// fails with an exception.
		/// 
		/// @return the value in the result
		/// @throws IllegalStateException thrown if there is no value (not a [Success])
		public T get() {
			throw new IllegalStateException("cannot get the object on non-Success value");
		}
		
		/// Create a [Success] with the given value.
		/// 
		/// @param <T> type of the value
		/// @param value the value to put in the success
		/// @return the success containing the value
		public static <T> Result<T> makeSuccess(T value) {
			return new Success<>(value);
		}
		
		/// Create an [EndArray] end of array marker.
		/// 
		/// @param <T> type for the result
		/// @return the end of array marker
		public static <T> Result<T> makeEndArray() {
			return new EndArray<T>();
		}
	}
	
	/// [Result] subclass representing a success, containing a value.
	/// 
	/// @param <T> success's value type
	private final static class Success<T> extends Result<T> {
		/// The value
		private final T value;
		
		/// Create a success with the given value.
		/// 
		/// @param value the value
		public Success(T value) {
			this.value = value;
		}
		
		/// {@inheritDoc}
		/// 
		/// Returns true.
		@Override public boolean isSuccess() { return true; }
		
		/// {@inheritDoc}
		/// 
		/// Returns false.
		@Override public boolean isEndArray() { return false; }
		
		/// {@inheritDoc}
		/// 
		/// Returns the value.
		@Override
		public T get() {
			return this.value;
		}
	}
	
	/// [Result] sub-class representing the end of an array.
	/// 
	/// @param <T> generic type of the result (unused)
	private final static class EndArray<T> extends Result<T> {
		/// Default constructor.
		public EndArray() {}
		
		/// {@inheritDoc}
		/// 
		/// Returns false.
		@Override public boolean isSuccess() { return false; }
		
		/// {@inheritDoc}
		/// 
		/// Returns true.
		@Override public boolean isEndArray() { return true; }
	}
	
	/// Factory to be used when creating values
	private JsonFactory factory;
	
	/// This parser's lexer
	private Lexer lexer;
	
	
	/// Create a new parser from a JSON factory and a lexer.
	/// The lexer contains the source to be parse within it.
	/// 
	/// @param factory factory to use when creating JSON values
	/// @param lexer token stream source to parse from
	public Parser(JsonFactory factory, Lexer lexer) {
		this.factory = factory;
		this.lexer = lexer;
	}
	
	
	/// {@inheritDoc}
	/// 
	/// A valid JSON string contains exactly one value; it is thus
	/// expected that after parsing the string, nothing is left
	/// (i.e. the end of string was reached).
	@Override
	public JsonValue parse() throws IOException, JsonParseException {
		JsonValue result = this.parseValue(false).get();
		this.checkTokenIs(Token.Type.END);
		
		return result;
	}
	
	/// Parse a value. This is essentially the main rule of the grammar.
	/// 
	/// A value is either:
	///   - a string
	///   - a number
	///   - a boolean
	///   - the token `null`
	///   - an object (parsed through [#parseObject()])
	///   - an array (parsed through [#parseArray()])
	/// 
	/// An argument specifies whether or not the rule has been called in the context of
	/// an array, to treat accordingly a closing square bracket. The return type of
	/// this method is also [Result]. Both of these facts are related to how arrays
	/// are parsed.
	/// 
	/// @param inArray tell if the method is called within the parsing of an array value
	/// @return the JSON value parsed from the lexer
	/// @throws IOException possibly thrown by the lexer when accessing the resource
	/// @throws JsonParseException thrown when an invalid token is detected (a colon, an
	///            illegal closing square/curly bracket, etc.)
	private Result<JsonValue> parseValue(boolean inArray) throws IOException, JsonParseException {
		Token tkn = this.lexer.nextToken();
		
		return switch (tkn.getTokenType()) {
			case STRING -> Result.makeSuccess(this.factory.makeValue(tkn.asString()));
			case NUMBER -> Result.makeSuccess(this.factory.makeValue(tkn.asNumber()));
			case BOOLEAN -> Result.makeSuccess(this.factory.makeValue(tkn.asBoolean()));
			case NULL -> Result.makeSuccess(this.factory.makeNull());
			case OPEN_CURLY -> Result.makeSuccess(this.parseObject());
			case OPEN_BRACKET -> Result.makeSuccess(this.parseArray());
			case CLOSE_BRACKET -> {
				if (inArray)
					yield Result.makeEndArray();
				else
					throw new JsonParseException(this.lexer.getSource(), tkn.getTokenLine(), tkn.getTokenColumn(),
						"unexpected token " + tkn.getTokenType().name() + "; was expecting a value at this point"
					);
			}
			default -> throw new JsonParseException(this.lexer.getSource(), tkn.getTokenLine(), tkn.getTokenColumn(),
					"unexpected token " + tkn.getTokenType().name() + "; was expecting a value at this point"
				);
		};
	}
	
	/// Parse an object. An object is a comma-separated list of key-value pairs 
	/// delimited by curly brackets, where keys are strings and values are any 
	/// JSON value, and the pairs are separated using colons. Values are parsed
	/// using [#parseValue(boolean)].
	/// 
	/// @return created JSON value, which is an object
	/// @throws IOException possibly thrown by the lexer when accessing the resource
	/// @throws JsonParseException thrown when the object is ill-formed (missing colon,
	///           missing comma, etc.)
	private JsonValue parseObject() throws IOException, JsonParseException {
		JsonObject obj = this.factory.createObject();
		
		boolean cont = true;
		Token tkn;
		
		do {
			tkn = this.lexer.nextToken();
			
			if (tkn.getTokenType() == Token.Type.CLOSE_CURLY) { // This is required for empty objects {}
				cont = false;
			} else {
				if (tkn.getTokenType() != Token.Type.STRING)
					this.throwUnexpected(tkn, Token.Type.STRING);
				
				String key = tkn.asString();
				this.checkTokenIs(Token.Type.COLON);
				JsonValue value = this.parseValue(false).get(); // Should be safe
				obj.add(key, value);
				
				tkn = this.lexer.nextToken();
				
				if (tkn.getTokenType() == Token.Type.CLOSE_CURLY) {
					cont = false;
				} else {
					if (tkn.getTokenType() != Token.Type.COMMA)
						this.throwUnexpected(tkn, Token.Type.COMMA);
				}
			}
		} while (cont);
		
		return obj;
	}
	
	/// Parse an array. An array is a comma-separated sequence of values delimited
	/// by square brackets. Values are parsed using [#parseValue(boolean)]. There is
	/// a little bit of a sleight of hand that comes from the problem of adequately
	/// parsing the empty array `[]`, compare to parsing an array containing a value
	/// `[ a ]`. To determine if the array is ending, we parse a token and compare
	/// it to `]`; but if it is not `]`, we would need to "put back" the token as
	/// it must be part of a value, to be parsed with [#parseValue(boolean)]. Since
	/// we cannot do that, we instead _always_ us `parseValue(true)`, which will
	/// return a [EndArray] marker to signify that we have reached the end of the
	/// array.
	/// 
	/// @return the array parsed
	/// @throws IOException possibly thrown by the lexer when accessing the resource
	/// @throws JsonParseException when encountering an invalid token
	private JsonArray parseArray() throws IOException, JsonParseException {
		JsonArray array = this.factory.createArray();
		
		boolean cont = true;
		Token tkn;
		
		do {
			Result<JsonValue> value = this.parseValue(true);

			if (value.isEndArray()) { // has reached end of array
				cont = false;
			} else {
				array.add(value.get());
				tkn = this.lexer.nextToken();
				
				if (tkn.getTokenType() == Token.Type.CLOSE_BRACKET) {
					cont = false;
				} else {
					if (tkn.getTokenType() != Token.Type.COMMA)
						this.throwUnexpected(tkn, Token.Type.COMMA);
				}
			}
		} while (cont);
		
		return array;
	}
	
	/// Check that the next token from the lexer is of the given type.
	/// This is typically used to check the presence of a token that is
	/// not semantically relevant, and which value does not matter (e.g.,
	/// commas, colons, and so on).
	/// 
	/// @param tokenType the token type to check the next token against
	/// @return the token that was consumed and checked
	/// @throws IOException possibly thrown by the lexer when accessing the resource
	/// @throws JsonParseException thrown if the types do not match
	private Token checkTokenIs(Token.Type tokenType) throws IOException, JsonParseException {
		Token result = this.lexer.nextToken();
		if (result.getTokenType() != tokenType)
			this.throwUnexpected(result, tokenType);
		return result;
	}
	
	/// Throws an "unexpected token" exception, with the coordinates found
	/// in the token and the source found in the lexer.
	/// 
	/// @param tkn found token
	/// @param expected expected token
	/// @throws JsonParseException the exception to be thrown
	private void throwUnexpected(Token tkn, Token.Type expected) throws JsonParseException {
		throw new JsonParseException(this.lexer.getSource(), tkn.getTokenLine(), tkn.getTokenColumn(), String.format(
				"token of type %s while token of type %s was expected"
				, tkn.getTokenType().name(), expected.name()));
	}
}
