/* krab-json - Krab's lightweight JSON library
 * Copyright (C) 2026  Krab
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

/// This package contains everything necessary to handle path-based querying
/// of JSON values. This path system is loosely inspired by XPath, although
/// of course it is much much simpler, considering the difference between
/// XML and JSON. Nonetheless, the principle is the same: given a value
/// and a path, retrieve the elements pointed by the path.
/// 
/// 
/// ### General principle
/// 
/// One of the core concept in paths is the notion of _matcher_. There
/// exists a number of matchers that represent sets of values (strings,
/// numbers, etc.). The idea is to use these matchers to visit objects
/// or to filter on the values of leafs.
/// 
/// Concretely, a matcher is any class implementing [ValueMatcher]. This
/// package contains string matchers (including glob and regex), number
/// value matchers (interval-based), boolean value matchers, and the
/// special "any value matcher" that matches any value.
/// 
/// A path is made of _fragments_ of three types: object fragments, array
/// fragments and value fragments.
/// 
/// Object fragments consist in a string matcher, that captures the values
/// tied to a set of possible keys (if such values exist), either using a 
/// _glob_ (string of characters containing asterisks matching any sequence)
/// or a _regular expression_, or a joker, matching any key.
/// 
/// Array fragments consist in a set of indices expressed as a list of
/// integer ranges (possibly singular, like `[1-1]`) that captures the values
/// tied to these indices (if they exist).
/// 
/// Value fragments consist in a matcher that filter values, either a string matcher
/// (glob or regex), a number matcher (exact value or range), a boolean
/// matcher, the null matcher (matching the null object) or the "any" matcher,
/// matching everything. In addition, the matcher may specify a type, especially
/// useful for any matcher, which may be `string`, `number` or `boolean`.
/// 
/// A query works as expected: the base value is considered, and values are
/// extracted based on the first fragment. The resulting values are considered
/// and filtered using the next fragment, and so on and so on.
/// 
/// 
/// ### Concrete syntax
/// 
/// To ease their creation, paths are associated with a concrete syntax, mirroring
/// what was discussed above.
/// 
/// String matchers are either regex in between `!`, or globs in between single or
/// double quotes. For keys specifically, delimiters are optional. A glob is a
/// sequence of letters containing un-escaped stars `*`, each of which matches
/// any sequence of letters.
/// 
/// Number matchers consist in either one single number, or a possibly unbounded
/// range, written as `[<lower>,<upper>]`. The range is unbounded because you can
/// omit one of the bounds, in which case the bound is "like infinity" (i.e., as
/// big or as small as possible).
/// 
/// Boolean and null matchers consists in a single keyword (`false`, `true` or
/// `null`). The "any value matcher" is symbolized by an asterisk `*`.
/// 
/// A path consists in fragments, each of which starts with a `/`. Object fragments
/// consist in their key directly (as a string matcher), array fragments consists
/// in a comma-separated list of ranges in between square brackets (`[l1-u1,l2-u2,...]`),
/// and value fragments start with a `=` followed by a value matcher, followed by,
/// optionally, a type matcher identified by `::<type>`, where `<type>` is either
/// `number`, `string`, `boolean`, `null` or `*`, the latter matching any type.
/// 
/// @author krab5
/// @version 1.0
package org.krab.json.path;

