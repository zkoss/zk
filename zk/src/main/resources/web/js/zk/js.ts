/* js.ts

	Purpose:
		Enhancement to JavaScript
	Description:

	History:
		Thu Dec 10 12:24:26 TST 2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

*/
Object.assign(String.prototype, {
	// Derived from String#camelize of Prototype 1.5.0, (c) 2005-2007 Sam Stephenson, MIT license
	/**
	 * Converts a hyphenated name to camel case, e.g., `'font-size'` to
	 * `'fontSize'`. A leading hyphen capitalizes the first word too, e.g.,
	 * `'-moz-box'` to `'MozBox'`.
	 * @returns the camel-cased string; the string itself if it has no hyphen
	 */
	$camel(this: string): string {
		var parts = this.split('-'), len = parts.length;
		if (len == 1) return parts[0];

		var camelized = this.charAt(0) == '-' ?
			parts[0].charAt(0).toUpperCase() + parts[0].substring(1) : parts[0];

		for (var i = 1; i < len; i++)
			camelized += parts[i].charAt(0).toUpperCase() + parts[i].substring(1);
		return camelized;
	},
	/**
	 * Returns the character whose code is that of the first character plus `diff`.
	 * @param diff - the offset to add to the code of the first character
	 * @returns a one-character string
	 */
	$inc(this: string, diff: number): string {
		return String.fromCharCode(this.charCodeAt(0) + diff);
	},
	/**
	 * Returns the difference between the code of the first character of this
	 * string and that of `cc`. It is the reverse of `$inc`.
	 * @param cc - a string whose first character is the one to subtract
	 * @returns the difference of the two character codes
	 */
	$sub(this: string, cc: string): number {
		return this.charCodeAt(0) - cc.charCodeAt(0);
	}
});

Object.assign(Array.prototype, {
	/**
	 * Returns the index of the first element that is strictly equal to `o`.
	 * @param o - the object to look for
	 * @returns the index, or `-1` if not found
	 */
	$indexOf(this: Array<unknown>, o): number {
		return this.indexOf(o);
	},
	/**
	 * Tests whether this array contains `o` (compared as `Array.includes` does).
	 * @param o - the object to look for
	 * @returns whether `o` is found
	 */
	$contains(this: Array<unknown>, o): boolean {
		return this.includes(o);
	},
	/**
	 * Tests whether `o` is an array of the same length whose elements equal those
	 * of this array one by one. Elements are compared with `==`, and nested arrays
	 * are compared recursively.
	 * @param o - the object to compare with
	 * @returns whether they are equal; `false` if `o` is not an array
	 */
	$equals(this: Array<unknown>, o): boolean {
		if (Array.isArray(o) && o.length == this.length) {
			for (var j = this.length; j--;) {
				var e = this[j];
				if (e != o[j] && (!Array.isArray(e) || !e.$equals(o[j])))
					return false;
			}
			return true;
		}
		return false;
	},
	/**
	 * Removes the first element that equals `o`. An array `o` matches an element
	 * that is an array and `$equals` it; anything else is compared with `==`.
	 * @param o - the object to remove
	 * @returns whether an element was removed
	 */
	$remove(this: Array<unknown>, o): boolean {
		for (var ary = Array.isArray(o), j = 0, tl = this.length; j < tl; ++j) {
			if (o == this[j] || (ary && (o as []).$equals(this[j]))) {
				this.splice(j, 1);
				return true;
			}
		}
		return false;
	},
	/**
	 * Appends all elements of `o` to the end of this array.
	 * @param o - the array whose elements are appended
	 * @returns the new length of this array
	 */
	$addAll(this: Array<unknown>, o: unknown[]): number {
		return this.push(...o);
	},
	/**
	 * Returns a shallow copy of this array.
	 * @returns the new array
	 */
	$clone(this: Array<unknown>): Array<never> {
		return [].concat(this as []);
	}
});

//ZK-2825: Looping javascript array should not include zk defined function
Object.defineProperties(Array.prototype, {
	'$indexOf': {enumerable: false},
	'$contains': {enumerable: false},
	'$equals': {enumerable: false},
	'$remove': {enumerable: false},
	'$addAll': {enumerable: false},
	'$clone': {enumerable: false}
});