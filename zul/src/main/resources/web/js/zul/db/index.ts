/* index.ts

		Purpose:
				
		Description:
				
		History:
				Thu Jun 16 15:17:57 CST 2022, Created by learningstud

Copyright (C) 2022 Potix Corporation. All Rights Reserved.
*/
export default {};
import './datefmt'; // Side-effect-only import to register zk.fmt members
import './Timebox'; // Side-effect-only import to register zul.inp members
export { Timebox } from './Timebox'; // Expose Timebox via zul.db
export * from './Calendar';
export * from './Datebox';

// Unformater is used by zul.db.Timebox and zul.db.Datebox. Its signature is found at
// https://blog.zkoss.org/2011/11/06/zk-6-0-new-feature-highlight-part-3-dateboxtimebox-input-shortcut/
/** The signature of the custom unformater function that parses a string typed in a
 * datebox or timebox (a shortcut) into a date; see `setUnformater` of
 * {@link zul.db.Datebox} and {@link zul.db.Timebox}.
 * @param val - the string to parse.
 * @returns the parsed date; `undefined` if the string is not a shortcut it handles, and
 * then the format is used.
 */
export type Unformater = (val?: string) => DateImpl | undefined;