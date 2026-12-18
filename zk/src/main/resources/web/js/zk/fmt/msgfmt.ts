/* msgfmt.ts

	Purpose:
		
	Description:
		
	History:
		Sat Jan 17 12:35:34     2009, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * @class zk.fmt.Text
 * Utilities to format texts and messages.
 */
export var Text = {
	/**
	 * Formats a message by substituting `{n}` with the n-th argument. A backslash
	 * keeps the next character from starting a substitution and stays in the result;
	 * an `n`, `t` or `r` after it becomes a line feed, a tab or a carriage return, so
	 * `format('a\\nb')` returns `a`, `\`, a line feed, `b`. An unterminated `{` is
	 * kept as is. The message is returned unchanged if it has no substitution or escape.
	 *
	 * @example
	 * Substituting arguments
	 * ```ts
	 * zk.fmt.Text.format("{0} of {1}", 3, 10); //"3 of 10"
	 * ```
	 * @param msg - the message pattern, e.g. `"{0} of {1}"`
	 * @param rest - the arguments; `{0}` is the first one. An index with no
	 * matching argument is replaced by `"undefined"`
	 * @returns the formatted message
	 */
	format(msg: string, ...rest: (string|number)[]): string {
		var i = 0, sb = '';
		for (var j = 0, len = msg.length, cc, k: number; j < len; ++j) {
			cc = msg.charAt(j);
			if (cc == '\\') {
				if (++j >= len) break;
				sb += msg.substring(i, j);
				cc = msg.charAt(j);
				switch (cc) {
				case 'n': cc = '\n'; break;
				case 't': cc = '\t'; break;
				case 'r': cc = '\r'; break;
				}
				sb += cc;
				i = j + 1;
			} else if (cc == '{') {
				k = msg.indexOf('}', j + 1);
				if (k < 0) break;
				sb += msg.substring(i, j)
					+ arguments[zk.parseInt(msg.substring(j + 1, k)) + 1];
				i = j = k + 1;
			}
		}
		if (sb) sb += msg.substring(i);
		return sb || msg;
	},
	/**
	 * Formats a file size with the largest unit, up to TB, that keeps the value below
	 * 1024 (a TB value is not reduced further):
	 * `≥ 1024 GB` gives TB, `≥ 1024 MB` gives GB, `≥ 1024 KB` gives MB,
	 * `≥ 1024 B` gives KB, and anything smaller is shown in bytes.
	 * A value in KB or larger has one decimal digit, such as `1.0 MB`, and uses
	 * the localized unit labels (`msgzk.KBYTES` etc.); the decimal point is always
	 * `.`. A size below 1024 is the number followed directly by `msgzk.BYTES`.
	 * @param bytes - the size in bytes
	 * @returns the formatted size with its unit
	 */
	formatFileSize(bytes: number): string {
		var divider = 1024;

		if (Math.abs(bytes) < divider) {
			return bytes + msgzk.BYTES;
		}

		var units = [msgzk.KBYTES, msgzk.MBYTES, msgzk.GBYTES, msgzk.TBYTES],
			unit = -1;

		do {
			bytes /= divider;
			++unit;
		} while (Math.abs(bytes) >= divider && unit < units.length - 1);

		return bytes.toFixed(1) + ' ' + units[unit];
	}
};
zk.fmt.Text = Text;