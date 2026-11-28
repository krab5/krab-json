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

/// This package provides an implementation to the interfaces of package
/// [org.krab.json]. The implementation is "reasonable" in term of complexity,
/// but for specific needs feel free to provide your own implementation.
/// 
/// As specified by the interfaces, the classes of this package are not 
/// accessible, save for the factory. The factory is the one to handle the
/// creation of elements, and your could should **not** rely on a specific
/// implementation to work.
/// 
/// Despite that, I provide a full documentation of the package, for 
/// maintenance purposes and for the curious minds.
/// 
/// @author krab5
/// @version 1.0
package org.krab.json.impl;

