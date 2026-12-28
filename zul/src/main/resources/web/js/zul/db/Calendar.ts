/* Calendar.js

{{IS_NOTE
	Purpose:

	Description:

	History:
		Fri Jan 23 10:32:34 TST 2009, Created by Flyworld
}}IS_NOTE

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
/** The date related widgets, such as datebox and calendar.
 */

/** The options of marking (re-painting) the selected date of a calendar. */
export interface MarkCalOptions {
	/** Whether the date is in the same month as the currently shown one. */
	sameMonth?: boolean;
	/** Whether to skip focusing the anchor of the calendar after marking. */
	silent?: boolean;
	/** If truthy, Firefox defers the focus of the anchor to the next task. */
	timeout?: number;
}
interface TimeZoneWidget extends zk.Widget {
	getTimeZone?: () => string;
}
declare global {
	interface HTMLTableCellElement {
		/** @internal */
		_monofs?: number;
	}
}

// The five range-highlight CSS classes a caller may have painted on the day
// cells; listed here because only this widget knows when it rebuilt the grid.
const RANGE_HIGHLIGHT_CLASSES = ['z-cell-range-begin', 'z-cell-range-end',
	'z-cell-range-mid', 'z-cell-range-preview-mid', 'z-cell-range-preview-end'];

function _newDate(year, month, day, bFix, tz?: string): DateImpl {
	var v = Dates.newInstance([year, month, day], tz);
	return bFix && v.getMonth() != month && v.getDate() != day ? //Bug ZK-1213: also need to check date
		Dates.newInstance([year, month + 1, 0], tz)/*last day of month*/ : v;
}

function _getTimeZone(wgt: zul.db.Calendar): string | undefined {
	var parent: TimeZoneWidget | undefined = wgt.parent,
		tz = parent?.getTimeZone?.();
	return tz ? tz : wgt._defaultTzone;
}

/**
 * The renderer used to render a calendar.
 * It is designed to be overridden: replace a function of `zul.db.Renderer` to
 * customize the look of every calendar (and of the calendar of a datebox).
 */
export var Renderer = {
	/**
	 * Returns the HTML fragment representing a day cell.
	 * By overriding this method, you could customize the look of a day cell.
	 * @param cal - the calendar
	 * @param y - the year
	 * @param m - the month (between 0 to 11)
	 * @param day - the day (between 1 to 31)
	 * @param monthofs - the month offset: `0` if the day is in the shown month, `-1`
	 * for the previous month and `1` for the next month
	 * @returns the HTML fragment
	 * @defaultValue the day of the month, as a string
	 * @since 5.0.3
	 */
	cellHTML(cal: zul.db.Calendar, y: number, m: number, day: number, monthofs: number): string {
		return String(day);
	},
	/**
	 * Returns the label of a date cell.
	 * By overriding this method, you could customize the aria-label of a day cell.
	 * @param cal - the calendar
	 * @param y - the year
	 * @param m - the month (between 0 to 11)
	 * @param day - the day (between 1 to 31)
	 * @param monthofs - the month offset: `0` if the day is in the shown month, `-1`
	 * for the previous month and `1` for the next month
	 * @param dayofweek - the day of the week (between 0 to 6)
	 * @returns the label
	 * @defaultValue the day, the full month name and the year, such as `5 January, 2024`
	 * @since 9.5.0
	 */
	cellAriaLabel(cal: zul.db.Calendar, y: number, m: number, day: number, monthofs: number, dayofweek: number): string {
		var localizedSymbols = cal.getLocalizedSymbols();
		return day + ' ' + localizedSymbols.FMON![m] + ', ' + y;
	},
	/**
	 * Called before {@link zul.db.Calendar.redraw} is invoked. The default does nothing.
	 * @param cal - the calendar
	 * @since 5.0.3
	 */
	beforeRedraw(cal: zul.db.Calendar): void {
		// empty on purpose
	},
	/**
	 * Tests if the specified date is disabled. The default checks the disabled dates,
	 * the constraint (`no past`, `no future`, `no today`) and the begin and end dates of
	 * the calendar.
	 * @param cal - the calendar
	 * @param y - the year
	 * @param m - the month (between 0 to 11)
	 * @param v - the day (between 1 to 31)
	 * @param today - today
	 * @returns `true` if the date is disabled
	 * @since 5.0.3
	 */
	disabled(cal: zul.db.Calendar, y: number, m: number, v: number, today: DateImpl): boolean {
		var d = Dates.newInstance([y, m, v, 0, 0, 0, 0], _getTimeZone(cal)),
			constraint;
		if (cal._disabledDates) {
			let disabled = false;
			cal._disabledDates.some(each => {
				if (each.getTime() === d.getTime()) {
					return disabled = true;
				}
				return false;
			});
			if (disabled) {
				return disabled;
			}
		}
		if ((constraint = cal._constraint) && typeof constraint == 'string') {

			// Bug ID: 3106676
			if ((constraint.includes('no past') && (+d - +today) / 86400000 < 0)
				|| (constraint.includes('no future') && (+today - +d) / 86400000 < 0)
				|| (constraint.includes('no today') && +today - +d == 0))
					return true;
		}

		var result = false;
		if (cal._beg && (result = (+d - +cal._beg) / 86400000 < 0))
			return result;
		if (cal._end && (result = (+cal._end - +d) / 86400000 < 0))
			return result;
		return result;
	},
	/**
	 * Returns the label of the week of year.
	 * @param wgt - the calendar widget
	 * @param val - number of the week of the value
	 * @returns the label
	 * @defaultValue the number as a string
	 * @since 6.5.0
	 */
	labelOfWeekOfYear(wgt: zul.db.Calendar, val: number): string {
		return String(val);
	},
	/**
	 * Returns the title of the week of year column.
	 * @param wgt - the calendar widget
	 * @returns the title
	 * @defaultValue `'Wk'`
	 * @since 6.5.0
	 */
	titleOfWeekOfYear(wgt: zul.db.Calendar): string {
		return 'Wk';
	},
	/**
	 * Generates the title of the content HTML, according to the current view.
	 * @param wgt - the calendar widget
	 * @param out - an array to output HTML fragments.
	 * @param localizedSymbols - the symbols for localization
	 * @since 6.5.3
	 */
	titleHTML(wgt: zul.db.Calendar, out: string[], localizedSymbols: zk.LocalizedSymbols): void {
		var uuidHTML = /*safe*/ wgt.uuid,
			view = wgt._view,
			val = wgt.getTime(),
			m = val.getMonth(),
			y = val.getFullYear(),
			date = val._toLocalDate(),
			localeDateTimeFormat = new Intl.DateTimeFormat(localizedSymbols.LAN_TAG, {year: 'numeric'}),
			displayYear = this._getDisplayYear(date, localizedSymbols, localeDateTimeFormat),
			yofs = y - (y % 10 + 1),
			ydec = zk.parseInt(y / 100),
			textHTML = wgt.$s('text'),
			minyear = wgt._minyear,
			maxyear = wgt._maxyear,
			endYearLength = this._getPadYearLength(wgt, localizedSymbols, localeDateTimeFormat);


		switch (view) {
		case 'day':
			out.push('<span id="', uuidHTML, '-tm" class="', textHTML, '">',
				/*safe*/ localizedSymbols.SMON![m], '</span> <span id="', uuidHTML,
					'-ty" class="', textHTML, '">', /*safe*/ displayYear, '</span>');
			break;
		case 'month':
			out.push('<span id="', uuidHTML,
					'-ty" class="', textHTML, '">', /*safe*/ displayYear, '</span>');
			break;
		case 'year':
			var yearGap = 11,
				startYear = yofs < minyear ? minyear : yofs,
				startDate = new Date(startYear, m),
				displayStartYear = this._getDisplayYear(startDate, localizedSymbols, localeDateTimeFormat, endYearLength),
				expectedEndYear = yofs + yearGap;
				endYear = expectedEndYear > maxyear ? maxyear : expectedEndYear,
				endDate = new Date(endYear, m),
				displayEndYear = this._getDisplayYear(endDate, localizedSymbols, localeDateTimeFormat, endYearLength);
			out.push('<span id="', uuidHTML, '-tyd" class="', textHTML, '">',
				/*safe*/ displayStartYear, ' - ', /*safe*/ displayEndYear, '</span>');
			break;
		case 'decade':
			// each start year of cell is ten more than previous one,
			// so the end year of last cell equals the start year of first cell add 10 * 11 + 9.
			var yearGap = 10 * 11 + 9,
				expectedStartYear = ydec * 100 - 10,
				startYear = expectedStartYear < minyear ? minyear : expectedStartYear,
				startDate = new Date(startYear, m),
				displayStartYear = this._getDisplayYear(startDate, localizedSymbols, localeDateTimeFormat, endYearLength),
				expectedEndYear = expectedStartYear + yearGap,
				endYear = expectedEndYear > maxyear ? maxyear : expectedEndYear,
				endDate = new Date(endYear, m),
				displayEndYear = this._getDisplayYear(endDate, localizedSymbols, localeDateTimeFormat, endYearLength);
			out.push('<span id="', uuidHTML, '-tyd" class="', textHTML, '">',
				/*safe*/ displayStartYear, ' - ', /*safe*/ displayEndYear, '</span>');
			break;
		}
	},
	/**
	 * Renders the day view (the grid of the days of a month) for this calendar.
	 * @param wgt - the calendar widget
	 * @param out - an array to output HTML fragments.
	 * @param localizedSymbols - the symbols for localization
	 * @since 6.5.0
	 */
	dayView(wgt: zul.db.Calendar, out: string[], localizedSymbols: zk.LocalizedSymbols): void {
		var uuidHTML = /*safe*/ wgt.uuid,
			sun = (7 - localizedSymbols.DOW_1ST!) % 7, sat = (6 + sun) % 7,
			wkend = wgt.$s('weekend'),
			wkday = wgt.$s('weekday'),
			cell = wgt.$s('cell');

		out.push('<table role="grid" class="', wgt.$s('body'), '" id="', uuidHTML, '-mid"',
				/*safe*/ zUtl.cellps0, '>', '<thead><tr>');
		for (var j = 0; j < 7; ++j)
			out.push('<th class="', (j == sun || j == sat) ? /*safe*/ wkend : /*safe*/ wkday,
					'" aria-label="', /*safe*/ localizedSymbols.FDOW![j], '">', /*safe*/ localizedSymbols.S2DOW![j], '</th>');
		out.push('</tr></thead><tbody>');
		for (var j = 0; j < 6; ++j) {
			out.push('<tr id="', uuidHTML, '-w', j as unknown as string, '">');
			for (var k = 0; k < 7; ++k)
				out.push('<td id="', uuidHTML, '-w', j as unknown as string, '-p', k as unknown as string, '" class="', /*safe*/ cell, ' ', (k == sun || k == sat) ? /*safe*/ wkend : /*safe*/ wkday,
						'"></td>');
			out.push('</tr>');
		}
		out.push('</tbody></table>');
	},
	/**
	 * Renders the month view (the grid of the twelve months) for this calendar.
	 * @param wgt - the calendar widget
	 * @param out - an array to output HTML fragments.
	 * @param localizedSymbols - the symbols for localization
	 * @since 6.5.0
	 */
	monthView(wgt: zul.db.Calendar, out: string[], localizedSymbols: zk.LocalizedSymbols): void {
		var uuid = wgt.uuid,
			cell = wgt.$s('cell');
		out.push('<table role="grid" class="', wgt.$s('body'), ' ', wgt.$s('month'),
				'" id="', /*safe*/ uuid, '-mid"', /*safe*/ zUtl.cellps0, '><tbody>');
		for (var j = 0; j < 12; ++j) {
			if (!(j % 4)) out.push('<tr>');
			out.push('<td class="', /*safe*/ cell, '" id="', /*safe*/ uuid, '-m',
				j as unknown as string, '" data-value="', j as unknown as string,
				'" aria-label="', /*safe*/ localizedSymbols.FMON![j], '">',
				/*safe*/ localizedSymbols.SMON![j], '</td>');
			if (!((j + 1) % 4)) out.push('</tr>');
		}
		out.push('</tbody></table>');
	},
	/**
	 * Renders the year view (the grid of a decade of years) for this calendar.
	 * @param wgt - the calendar widget
	 * @param out - an array to output HTML fragments.
	 * @param localizedSymbols - the symbols for localization
	 * @since 6.5.0
	 */
	yearView(wgt: zul.db.Calendar, out: string[], localizedSymbols: zk.LocalizedSymbols): void {
		var uuid = wgt.uuid,
			cell = wgt.$s('cell'),
			disd = wgt.$s('disabled'),
			val = wgt.getTime(),
			y = val.getFullYear(),
			yofs = y - (y % 10 + 1),
			minyear = wgt._minyear,
			maxyear = wgt._maxyear,
			localeDateTimeFormat = new Intl.DateTimeFormat(localizedSymbols.LAN_TAG, {year: 'numeric'}),
			endYearLength = this._getPadYearLength(wgt, localizedSymbols, localeDateTimeFormat);
		out.push('<table role="grid" class="', wgt.$s('body'), ' ', wgt.$s('year'), '" id="', /*safe*/ uuid, '-mid"',
				/*safe*/ zUtl.cellps0, '><tbody>');

		for (var j = 0; j < 12; ++j) {
			if (!(j % 4)) out.push('<tr>');
			if (yofs < minyear || yofs > maxyear) {
				out.push('<td class="', /*safe*/ disd, '">&nbsp;</td>');
				if (j + 1 == 12)
					out.push('</tr>');
				yofs++;
				continue;
			}
			var date = new Date(yofs, 0);
			out.push('<td class="', /*safe*/ cell, '" data-value="', yofs as unknown as string, '" id="', /*safe*/ uuid, '-y', j as unknown as string, '" >',
				/*safe*/ this._getDisplayYear(date, localizedSymbols, localeDateTimeFormat, endYearLength), '</td>');
			if (!((j + 1) % 4)) out.push('</tr>');
			yofs++;
		}
		out.push('</tbody></table>');
	},
	/**
	 * Renders the decade view (the grid of a century of decades) for this calendar.
	 * @param wgt - the calendar widget
	 * @param out - an array to output HTML fragments.
	 * @param localizedSymbols - the symbols for localization
	 * @since 6.5.0
	 */
	decadeView(wgt: zul.db.Calendar, out: string[], localizedSymbols: zk.LocalizedSymbols): void {
		var uuid = wgt.uuid,
			cell = wgt.$s('cell'),
			disd = wgt.$s('disabled'),
			val = wgt.getTime(),
			y = val.getFullYear(),
			ydec = zk.parseInt(y / 100),
			minyear = wgt._minyear,
			maxyear = wgt._maxyear,
			mindec = zk.parseInt(minyear / 10) * 10,
			maxdec = zk.parseInt(maxyear / 10) * 10,
			localeDateTimeFormat = new Intl.DateTimeFormat(localizedSymbols.LAN_TAG, {year: 'numeric'}),
			endYearLength = this._getPadYearLength(wgt, localizedSymbols, localeDateTimeFormat);


		out.push('<table role="grid" class="', wgt.$s('body'), ' ', wgt.$s('decade'),
				'" id="', /*safe*/ uuid, '-mid"',
			/*safe*/ zUtl.cellps0, '><tbody>');
		var temp = ydec * 100 - 10,
			selected = wgt.$s('selected');
		for (var j = 0; j < 12; ++j, temp += 10) {
			if (!(j % 4)) out.push('<tr>');
			if (temp < mindec || temp > maxdec) {
				out.push('<td class="', /*safe*/ disd, '">&nbsp;</td>');
				if (j + 1 == 12)
					out.push('</tr>');
				continue;
			}

			var startDate = new Date(temp < minyear ? minyear : temp, 0),
				endDate = new Date(temp + 9 > maxyear ? maxyear : temp + 9, 11);
			out.push('<td data-value="', temp as unknown as string, '" id="', /*safe*/ uuid, '-de', j as unknown as string, '" class="',
				/*safe*/ cell, (y >= temp && y <= (temp + 9)) ? ' ' + /*safe*/ selected : '', '" >',
				/*safe*/ this._getDisplayYear(startDate, localizedSymbols, localeDateTimeFormat, endYearLength) + ' -<br aria-hidden="true" />'
							+ /*safe*/ this._getDisplayYear(endDate, localizedSymbols, localeDateTimeFormat, endYearLength) + '</td>');
			if (!((j + 1) % 4)) out.push('</tr>');
		}
		out.push('</tbody></table>');
	},
	/**
	 * Renders the text of the today link for this calendar; the default is the label
	 * of {@link zul.db.Calendar.getTodayLinkLabel}, or today formatted with the format of
	 * the calendar.
	 * @param wgt - the calendar widget
	 * @param out - an array to output HTML fragments.
	 * @param localizedSymbols - the symbols for localization
	 * @since 8.0.0
	 */
	todayView(wgt: zul.db.Calendar, out: string[], localizedSymbols: zk.LocalizedSymbols): void {
		var val = wgt.getTodayLinkLabel();
		if (!val) {
			var tz = _getTimeZone(wgt);
			val = new zk.fmt.Calendar().formatDate(zUtl.today(!!wgt.parent, tz), wgt.getFormat(), localizedSymbols);
		}
		out.push(zUtl.encodeXML(val));
	},
	/** @internal */
	_getDisplayYear(date: Date, localizedSymbols: zk.LocalizedSymbols, localeDateTimeFormat: Intl.DateTimeFormat, padLength?: number): string { // override
		return date.getFullYear() + localizedSymbols.YDELTA! + '';
	},
	/** @internal */
	_getPadYearLength(wgt: zul.db.Calendar, localizedSymbols: zk.LocalizedSymbols, localeDateTimeFormat: Intl.DateTimeFormat): number {
		var y = wgt.getTime().getFullYear(),
			yearGap = 10 * 11 + 9,
			maxyear = wgt._maxyear,
			ydec = zk.parseInt(y / 100),
			expectedStartYear = ydec * 100 - 10,
			expectedEndYear = expectedStartYear + yearGap,
			endYear = expectedEndYear > maxyear ? maxyear : expectedEndYear,
			endYearLength = this._getDisplayYear(new Date(endYear, 0), localizedSymbols, localeDateTimeFormat).replace(/^\D+/g, '').length;
		return endYearLength;
	}
};
zul.db.Renderer = Renderer;

/** The data of the `onChange` event of a calendar. */
export interface CalendarOnChangeData {
	/** The selected date. */
	value?: DateImpl;
	/** Whether the popup holding the calendar shall be closed. */
	shallClose: boolean;
	/** Whether the view was shifted (such as by the arrow buttons) rather than a date
	 * selected.
	 */
	shiftView: boolean;
}
/**
 * A calendar to select a date.
 *
 * The corresponding Java class is `org.zkoss.zul.Calendar`.
 * The default ZCSS class is `z-calendar`. It fires `onChange` when the user selects a
 * date, and the calendar of a {@link Datebox} is a popup of this class.
 */
@zk.WrapClass('zul.db.Calendar')
export class Calendar extends zul.Widget {
	/** @internal */
	_view = 'day';
	/** @internal */
	_minyear = 1900;
	/** @internal */
	_maxyear = 2099;
	/** @internal */
	_beg?: DateImpl;
	/** @internal */
	_end?: DateImpl;
	/** @internal */
	_disabledDates?: DateImpl[];
	/** @internal */
	_constraint?: string;
	/** @internal */
	_localizedSymbols?: zk.LocalizedSymbols;
	/** @internal */
	_selectedValue?: DateImpl;
	/** @internal */
	_value?: DateImpl;
	/** @internal */
	_defaultTzone?: string;
	/** @internal */
	_name?: string;
	/** @internal */
	_weekOfYear?: boolean;
	/** @internal */
	_showTodayLink?: boolean;
	/** The hidden input holding the formatted value, created when {@link setName} is
	 * used; `undefined` otherwise.
	 */
	efield?: HTMLInputElement;
	/** @internal */
	_fmt?: string;
	/** @internal */
	_todayLinkLabel?: string;

	/**
	 * Creates the calendar; it listens to its own `onChange` to update the hidden input.
	 */
	constructor() {
		super();
		this.listen({onChange: this}, -1000);
	}

	/**
	 * Assigns a value to this component, and re-renders it if it is changed.
	 * @param value - the date to assign. The server never sends null (it substitutes
	 * today). On the client, null throws unless the parent supplies a time zone, as a
	 * datebox does.
	 * @param opts - `force` to re-render even if the value is unchanged.
	 * @see {@link getValue}
	 */
	setValue(value: DateImpl, opts?: Record<string, boolean>): this {
		const o = this._value;
		this._value = value;

		if (o !== value || opts?.force) {
			var parent: TimeZoneWidget | undefined = this.parent;
			if (!parent || !parent.getTimeZone) {
				this._value.tz(this._defaultTzone);
			}
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns the value that is assigned to this component.
	 * @returns the value; `undefined` if not assigned (see {@link getTime}).
	 * @defaultValue `undefined` until set; a server-side calendar always sends a value
	 * (today by default)
	 * @see {@link setValue}
	 */
	getValue(): DateImpl | undefined {
		return this._value;
	}

	/**
	 * Sets default time zone that this calendar belongs to.
	 * @param defaultTzone - the time zone's ID, such as "America/Los_Angeles".
	 * @see {@link getDefaultTzone}
	 */
	setDefaultTzone(defaultTzone: string): this {
		this._defaultTzone = defaultTzone;
		return this;
	}

	/**
	 * Returns default time zone that this calendar belongs to, such as
	 * "America/Los_Angeles". The time zone of the parent, such as a datebox, takes
	 * precedence.
	 * @returns the time zone's ID; `undefined` if not set.
	 * @see {@link setDefaultTzone}
	 */
	getDefaultTzone(): string | undefined {
		return this._defaultTzone;
	}

	/**
	 * Sets the date limit for this component with yyyyMMdd format,
	 * such as 20100101 is mean Jan 01 2010. The constraint may also be `no past`,
	 * `no future` or `no today`.
	 *
	 * The calendar is re-rendered if it is declared in a ZUL page (not as the popup of
	 * a datebox).
	 * @example
	 * The following constraints are accepted:
	 * ```ts
	 * cal.setConstraint('between 20091201 and 20091231');
	 * cal.setConstraint('before 20091201');
	 * cal.setConstraint('after 20091231');
	 * ```
	 * @param constraint - the constraint; `undefined` to remove it
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link getConstraint}
	 */
	setConstraint(constraint: string | undefined, opts?: Record<string, boolean>): this {
		const o = this._constraint;
		this._constraint = constraint;

		if (o !== constraint || opts?.force) {
			this._fixConstraint();
			// ZK-3619, this method could be called when datebox opening the calendar,
			// inServer means there is a calendar tag in zul file.
			if (this.desktop && this.inServer) {
				this.rerender();
			}
		}

		return this;
	}

	/**
	 * Returns the constraint of this component.
	 * @returns the constraint; `undefined` if none.
	 * @defaultValue `undefined` (the server's `null`)
	 * @see {@link setConstraint}
	 */
	getConstraint(): string | undefined {
		return this._constraint;
	}

	/**
	 * Sets the name of this component.
	 *
	 * The name is used only to work with "legacy" Web application that
	 * handles user's request by servlets.
	 * It works only with HTTP/HTML-based browsers. It doesn't work
	 * with other kind of clients.
	 *
	 * Don't use this method if your application is purely based
	 * on ZK's event-driven model.
	 *
	 * @param name - the name of this component.
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link getName}
	 */
	setName(name: string, opts?: Record<string, boolean>): this {
		const o = this._name;
		this._name = name;

		if (o !== name || opts?.force) {
			if (this.efield)
				this.efield.name = this._name;
		}

		return this;
	}

	/**
	 * Returns the name of this component.
	 *
	 * The name is used only to work with "legacy" Web application that
	 * handles user's request by servlets.
	 * It works only with HTTP/HTML-based browsers. It doesn't work
	 * with other kind of clients.
	 *
	 * Don't use this method if your application is purely based
	 * on ZK's event-driven model.
	 * @returns the name; `undefined` if not set.
	 * @defaultValue `undefined` (the server's `null`)
	 * @see {@link setName}
	 */
	getName(): string | undefined {
		return this._name;
	}

	/**
	 * Sets whether enable to show the week number within the current year or
	 * not. [ZK EE] The calendar is re-rendered only with the EE edition.
	 * @param weekOfYear - whether to show the week number
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link isWeekOfYear}
	 * @since 6.5.0
	 */
	setWeekOfYear(weekOfYear: boolean, opts?: Record<string, boolean>): this {
		const o = this._weekOfYear;
		this._weekOfYear = weekOfYear;

		if (o !== weekOfYear || opts?.force) {
			if (this.desktop && zk.feature.ee)
				this.rerender();
		}

		return this;
	}

	/**
	 * Returns whether enable to show the week number within the current year or not.
	 * @returns `true` if the week number is shown
	 * @defaultValue `false`
	 * @see {@link setWeekOfYear}
	 * @since 6.5.0
	 */
	isWeekOfYear(): boolean {
		return !!this._weekOfYear;
	}

	/**
	 * Sets whether enable to show the link that jump to today in day view
	 * @param showTodayLink - whether to show the link
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link isShowTodayLink}
	 * @since 8.0.0
	 */
	setShowTodayLink(showTodayLink: boolean, opts?: Record<string, boolean>): this {
		const o = this._showTodayLink;
		this._showTodayLink = showTodayLink;

		if (o !== showTodayLink || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns whether enable to show the link that jump to today in day view
	 * @returns `true` if the link is shown
	 * @defaultValue `false`
	 * @see {@link setShowTodayLink}
	 * @since 8.0.0
	 */
	isShowTodayLink(): boolean {
		return !!this._showTodayLink;
	}

	/**
	 * Sets the label of the link that jump to today in day view
	 * @param todayLinkLabel - the label; empty to use today formatted with the format
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link getTodayLinkLabel}
	 * @since 8.0.4
	 */
	setTodayLinkLabel(todayLinkLabel: string, opts?: Record<string, boolean>): this {
		const o = this._todayLinkLabel;
		this._todayLinkLabel = todayLinkLabel;

		if (o !== todayLinkLabel || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns the label of the link that jump to today in day view
	 * @returns the label; `undefined` if not set, in which case today formatted with
	 * the format of the calendar is shown.
	 * @defaultValue `undefined`
	 * @see {@link setTodayLinkLabel}
	 * @since 8.0.4
	 */
	getTodayLinkLabel(): string | undefined {
		return this._todayLinkLabel;
	}

	/**
	 * Returns the value; it is {@link getValue} under another name, for the symmetry
	 * with the Java component's `getValueInZonedDateTime`.
	 * @returns the value; `undefined` if not assigned
	 * @since 10.0.0
	 */
	getValueInZonedDateTime(): DateImpl | undefined {
		return this.getValue();
	}

	/**
	 * Sets the value; it is {@link setValue} under another name, for the symmetry with
	 * the Java component's `setValueInZonedDateTime`.
	 * @param valueInZonedDateTime - the date to assign
	 * @param opts - `force` to re-render even if the value is unchanged.
	 * @since 10.0.0
	 */
	setValueInZonedDateTime(valueInZonedDateTime: DateImpl, opts?: Record<string, boolean>): this {
		return this.setValue(valueInZonedDateTime, opts);
	}

	/**
	 * Returns the value; it is {@link getValue} under another name, for the symmetry
	 * with the Java component's `getValueInLocalDateTime`.
	 * @returns the value; `undefined` if not assigned
	 * @since 10.0.0
	 */
	getValueInLocalDateTime(): DateImpl | undefined {
		return this.getValue();
	}

	/**
	 * Sets the value; it is {@link setValue} under another name, for the symmetry with
	 * the Java component's `setValueInLocalDateTime`.
	 * @param valueInLocalDateTime - the date to assign
	 * @param opts - `force` to re-render even if the value is unchanged.
	 * @since 10.0.0
	 */
	setValueInLocalDateTime(valueInLocalDateTime: DateImpl, opts?: Record<string, boolean>): this {
		return this.setValue(valueInLocalDateTime, opts);
	}

	/**
	 * Returns the value; it is {@link getValue} under another name, for the symmetry
	 * with the Java component's `getValueInLocalDate`.
	 * @returns the value; `undefined` if not assigned
	 * @since 10.0.0
	 */
	getValueInLocalDate(): DateImpl | undefined {
		return this.getValue();
	}

	/**
	 * Sets the value; it is {@link setValue} under another name, for the symmetry with
	 * the Java component's `setValueInLocalDate`.
	 * @param valueInLocalDate - the date to assign
	 * @param opts - `force` to re-render even if the value is unchanged.
	 * @since 10.0.0
	 */
	setValueInLocalDate(valueInLocalDate: DateImpl, opts?: Record<string, boolean>): this {
		return this.setValue(valueInLocalDate, opts);
	}

	/**
	 * Returns the value; it is {@link getValue} under another name, for the symmetry
	 * with the Java component's `getValueInLocalTime`.
	 * @returns the value; `undefined` if not assigned
	 * @since 10.0.0
	 */
	getValueInLocalTime(): DateImpl | undefined {
		return this.getValue();
	}

	/**
	 * Sets the value; it is {@link setValue} under another name, for the symmetry with
	 * the Java component's `setValueInLocalTime`.
	 * @param valueInLocalTime - the date to assign
	 * @param opts - `force` to re-render even if the value is unchanged.
	 * @since 10.0.0
	 */
	setValueInLocalTime(valueInLocalTime: DateImpl, opts?: Record<string, boolean>): this {
		return this.setValue(valueInLocalTime, opts);
	}

	/**
	 * Renders the calendar, after calling {@link Renderer.beforeRedraw}.
	 * @param out - the array to push the HTML into
	 * @param skipper - the skipper
	 */
	override redraw(out: string[], skipper?: zk.Skipper): void {
		Renderer.beforeRedraw(this);
		super.redraw(out, skipper);
	}

	/**
	 * Updates the hidden input of {@link setName} when the user selects a date. It is the
	 * listener of the `onChange` event of this calendar.
	 * @param evt - the event, whose data holds the selected `value`
	 */
	onChange(evt: zk.Event): void {
		this._updFormData((evt.data as {value: DateImpl}).value);
	}

	/**
	 * Handles the keys: in the day view, the arrow keys move the selected date by a day
	 * or a week; in the other views they step months or years. Page Up and Page Down
	 * shift by a month (a year with Shift), and Space or Enter select the date.
	 * @param evt - the widget event
	 */
	override doKeyDown_(evt: zk.Event): void {

		const currentView = this._view;
		if (evt.key === 'PageUp') {
			this._setView(evt.shiftKey ? 'year' : 'month');
			this._shift(-1);
		} else if (evt.key === 'PageDown') {
			this._setView(evt.shiftKey ? 'year' : 'month');
			this._shift(1);
		}
		this._setView(currentView);

		var keyCode = evt.keyCode,
			ofs = keyCode == 37 ? -1 : keyCode == 39 ? 1 : keyCode == 38 ? -7 : keyCode == 40 ? 7 : 0;
		if (ofs) {
			this._shift(ofs);
			evt.stop(); // Bug ZK-2306: using the arrow keys in the calendar widget scrolls the browser window
		} else if (keyCode == 32 || keyCode == 13) {
			// pass a fake event
			this._clickDate({
				target: this,
				domTarget: jq(this.$n('mid')).find('.' + this.$s('selected'))[0],
				stop: zk.$void
			});
		}
	}

	/** @internal */
	setMinYear_(minYear: number): void {
		if (minYear) {
			var y = this.getTime().getFullYear();
			this._minyear = minYear > y ? y : (minYear > 100 ? minYear : 100);
		} else {
			this._minyear = 1900;
		}
	}

	/** @internal */
	setMaxYear_(maxYear: number): void {
		if (maxYear) {
			var y = this.getTime().getFullYear();
			this._maxyear = maxYear < y ? y : (maxYear > this._minyear ? maxYear : this._minyear);
		} else {
			this._maxyear = 2099;
		}
	}

	/** @internal */
	_shift(ofs: number, opts?: MarkCalOptions): void {
		var oldTime = this.getTime(),
			tz = _getTimeZone(this),
			shiftTime = Dates.newInstance(oldTime.getTime(), tz),
			minTime = Dates.newInstance([this._minyear, 0, 1, 0, 0, 0, 0], tz),
			maxTime = Dates.newInstance([this._maxyear, 11, 31, 23, 59, 59, 999], tz),
			today = zUtl.today(false, tz);

		switch (this._view) {
		case 'day':
			shiftTime.setDate(oldTime.getDate() + ofs);
			break;
		case 'month':
			if (ofs == 7)
				ofs = 4;
			else if (ofs == -7)
				ofs = -4;
			shiftTime.setMonth(oldTime.getMonth() + ofs);
			break;
		case 'year':
			if (ofs == 7)
				ofs = 4;
			else if (ofs == -7)
				ofs = -4;
			shiftTime.setYear(oldTime.getFullYear() + ofs);
			break;
		case 'decade':
			if (ofs == 7)
				ofs = 4;
			else if (ofs == -7)
				ofs = -4;
			ofs *= 10;
			shiftTime.setYear(oldTime.getFullYear() + ofs);
			break;
		}
		//Bug B65-ZK-1804: Constraint the shifted time should not be out of range between _minyear and _maxyear
		//Bug B96-ZK-4543: Calendar should respect the constraint while Month changing
		if (shiftTime.getTime() < minTime.getTime() || shiftTime.getTime() > maxTime.getTime() ||
			Renderer.disabled(this, shiftTime.getFullYear(), shiftTime.getMonth(), shiftTime.getDate(), today))
			return;

		this._shiftDate(this._view, ofs);

		var newTime = this.getTime();
		switch (this._view) {
		case 'day':
			if (oldTime.getYear() == newTime.getYear()
				&& oldTime.getMonth() == newTime.getMonth()) {
				opts = opts || {};
				opts.sameMonth = true; //optimize
				this._markCal(opts);
			} else {
				this.rerender(-1);
				this.focus();
			}
			break;
		case 'month':
			if (oldTime.getYear() == newTime.getYear())
				this._markCal(opts);
			else {
				this.rerender(-1);
				this.focus();
			}
			break;
		default:
			this.rerender(-1);
			this.focus();
		}
	}

	/** @internal */
	_fixConstraint(): void {
		var constraint = this._constraint || '';
		// ZK-4641: Datebox doesn't clean beginning and end at client when removing constraint
		this._beg = undefined;
		this._end = undefined;
		this._disabledDates = [];
		if (typeof constraint != 'string' || constraint == '') return;
		// B50-ZK-591: Datebox constraint combination yyyymmdd and
		// no empty cause javascript error in zksandbox
		var constraints = constraint.split(','),
			format = 'yyyyMMdd',
			len = format.length + 1,
			tz = _getTimeZone(this);
		// eslint-disable-next-line @typescript-eslint/prefer-for-of
		for (var i = 0; i < constraints.length; i++) {
			constraint = jq.trim(constraints[i]); //Bug ZK-1718: should trim whitespace
			if (constraint.startsWith('between')) {
				const dates = this._parseBetweenDates(constraint, format, len, tz);
				this._beg = dates[0];
				this._end = dates[1];
			} else if (constraint.startsWith('before_') || constraint.startsWith('after_')) {
				continue; //Constraint start with 'before_' and 'after_' means errorbox position, skip it
			} else if (constraint.startsWith('before')) {
				this._end = new zk.fmt.Calendar(undefined, this._localizedSymbols).parseDate(constraint.substring(6, 6 + len), format, undefined, undefined, undefined, tz);
				this._end!.setHours(0, 0, 0, 0);
			} else if (constraint.startsWith('after')) {
				this._beg = new zk.fmt.Calendar(undefined, this._localizedSymbols).parseDate(constraint.substring(5, 5 + len), format, undefined, undefined, undefined, tz);
				this._beg!.setHours(0, 0, 0, 0);
			} else if (constraint.startsWith('not')) {
				if (constraint.startsWith('not between')) {
					const dates = this._parseBetweenDates(constraint, format, len, tz);
					let disabled = dates[0];
					this._disabledDates.push(disabled);
					while (disabled.getTime() != dates[1].getTime()) {
						disabled = Dates.newInstance(disabled.getTime() + 86400 * 1000);
						this._disabledDates.push(disabled);
					}
				} else {
					const disabled = new zk.fmt.Calendar(undefined, this._localizedSymbols).parseDate(constraint.substring(3, 3 + len), format, undefined, undefined, undefined, tz);
					disabled!.setHours(0, 0, 0, 0);
					this._disabledDates.push(disabled!);
				}
			}
		}
	}
	
	/** @internal */
	_parseBetweenDates(constraint: string, format: string, len: number, tz: string | undefined): DateImpl[] {
		const j = constraint.indexOf('and', 7);
		if (j < 0 && zk.debugJS) {
			zk.error('Unknown constraint: ' + constraint);
		}
		let datesStrIndex = constraint.indexOf('between') + 7,
			beg = new zk.fmt.Calendar(undefined, this._localizedSymbols).parseDate(constraint.substring(datesStrIndex, j), format, undefined, undefined, undefined, tz),
			end = new zk.fmt.Calendar(undefined, this._localizedSymbols).parseDate(constraint.substring(j + 3, j + 3 + len), format, undefined, undefined, undefined, tz);
		if (beg!.getTime() > end!.getTime()) {
			const d = beg;
			beg = end;
			end = d;
		}
		beg!.setHours(0, 0, 0, 0);
		end!.setHours(0, 0, 0, 0);
		return [beg!, end!];
	}

	/**
	 * Returns the format of this component, which formats the hidden input of
	 * {@link setName} and the today link.
	 * @returns the format
	 * @defaultValue `"yyyy/MM/dd"`
	 */
	getFormat(): string {
		return this._fmt || 'yyyy/MM/dd';
	}

	/** @internal */
	_updFormData(formData: DateImpl): void {
		let val = new zk.fmt.Calendar().formatDate(formData, this.getFormat(), this._localizedSymbols);
		if (this._name) {
			val = val || '';
			if (!this.efield)
				this.efield = jq.newHidden(this._name, val, this.$n());
			else
				this.efield.value = val;
		}
	}

	/**
	 * Focuses the anchor of the calendar and marks the selected date.
	 * @param timeout - if truthy, Firefox defers the focus to the next task
	 * @returns `true`
	 */
	override focus_(timeout: number): boolean {
		if (this._view != 'decade')
			this._markCal({timeout: timeout});
		else {
			var anc: HTMLAnchorElement | undefined;
			if (anc = this.getAnchor_())
				this._doFocus(anc, true);
		}
		return true;
	}

	/**
	 * Binds the widget; it also listens to the clicks on the title, the days, the arrows
	 * and the today link, and to the mouse wheel.
	 * @see {@link zk.Widget.bind_}
	 */
	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		var node = this.$n(),
			title = this.$n('title'),
			mid = this.$n('mid'),
			left = this.$n('left'),
			right = this.$n('right'),
			today = this.$n('today');
		if (this._view != 'decade')
			this._markCal({silent: true});

		this.domListen_(title!, 'onClick', '_changeView')
			.domListen_(mid!, 'onClick', '_clickDate')
			.domListen_(left!, 'onClick', '_clickArrow')
			.domListen_(right!, 'onClick', '_clickArrow')
			.domListen_(today!, 'onClick', '_clickToday')
			.domListen_(node!, 'onMousewheel');

		this._updFormData(this.getTime());
	}

	/**
	 * Unbinds the widget; it also removes the listeners.
	 * @see {@link zk.Widget.unbind_}
	 */
	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		var node = this.$n(),
			title = this.$n('title'),
			mid = this.$n('mid'),
			left = this.$n('left'),
			right = this.$n('right'),
			today = this.$n('today');
		this.domUnlisten_(title!, 'onClick', '_changeView')
			.domUnlisten_(mid!, 'onClick', '_clickDate')
			.domUnlisten_(left!, 'onClick', '_clickArrow')
			.domUnlisten_(right!, 'onClick', '_clickArrow')
			.domUnlisten_(today!, 'onClick', '_clickToday')
			.domUnlisten_(node!, 'onMousewheel');
		super.unbind_(skipper, after, keepRod);
		this.efield = undefined;
	}

	/**
	 * Re-renders the calendar; it also restores the arrow states after the redraw.
	 * @param skipper - the skipper, or the delay in milliseconds
	 * @returns this calendar
	 */
	override rerender(skipper?: zk.Skipper | number): this {
		if (this.desktop) {
			var s = this.$n()!.style,
				w = s.width,
				h = s.height,
				result = super.rerender(skipper);
			s = this.$n()!.style;
			s.width = w;
			s.height = h;
			return result;
		}
		return this;
	}

	/** @internal */
	_clickArrow(evt: zk.Event): void {
		if (zk.animating()) return;
		var node = jq.nodeName(evt.domTarget, 'a') ? evt.domTarget
					: jq(evt.domTarget).parent('a')[0];
		if (jq(node).attr('disabled'))
			return;
		this._shiftView(jq(node).hasClass(this.$s('left')) ? -1 : 1);
		//ZK-2679: prevent default behavior of clicking anchor
		evt.stop();
	}

	/** @internal */
	_clickToday(): void {
		this.setValue(zUtl.today(!!this.parent, _getTimeZone(this)));
		this._setView('day');
	}

	/** @internal */
	_shiftView(ofs: number, disableAnima?: boolean): void {
		switch (this._view) {
		case 'day':
			this._shiftDate('month', ofs);
			break;
		case 'month':
			this._shiftDate('year', ofs);
			break;
		case 'year':
			this._shiftDate('year', ofs * 10);
			break;
		case 'decade':
			this._shiftDate('year', ofs * 100);
			break;
		}
		if (!disableAnima)
			this._setView(this._view, ofs);
		else {
			this.rerender(-1);
			this.focus();
		}
	}

	/** @internal */
	_doMousewheel(evt: zk.Event, intDelta: number): void {
		if (jq(this.$n(-intDelta > 0 ? 'right' : 'left')).attr('disabled'))
			return;
		this._shiftView(intDelta > 0 ? -1 : 1, true);
		evt.stop();
	}

	/**
	 * Returns the date that is assigned to this component.
	 * @returns the value, or today (in the time zone of the calendar) if the value is
	 * not assigned
	 */
	getTime(): DateImpl {
		return this._value || zUtl.today(this.getFormat(), _getTimeZone(this));
	}

	/** @internal */
	_setTime(y: number | undefined, m?: number, d?: number, fireOnChange?: boolean): this {
		var dateobj = this.getTime(),
			year = y != null ? y : dateobj.getFullYear(),
			month = m != null ? m : dateobj.getMonth(),
			day = d != null ? d : dateobj.getDate(),
			tz = _getTimeZone(this),
			val = new zk.fmt.Calendar().escapeDSTConflict(_newDate(year, month, day, d == null, tz), tz); // B70-ZK-2382

		this._value = val;
		this._selectedValue = val;
		if (fireOnChange)
			this.fire('onChange', {value: val});
		return this;
	}

	// calendar-ctrl.js will override this function
	/** @internal */
	_clickDate(evt: Pick<zk.Event, 'target' | 'domTarget' | 'stop'>): void {
		var target = evt.domTarget as HTMLTableCellElement | undefined,
			val: number;
		for (; target; target = target.parentNode as HTMLTableCellElement | undefined)
			try { //Note: data-dt is also used in mold/calendar.js
				if ((val = jq(target).data('value') as number) !== undefined) {
					val = zk.parseInt(val);
					break;
				}
			} catch (e) {
				continue;
			}
		this._chooseDate(target, val!);
		var anc: HTMLAnchorElement | undefined;
		if (anc = this.getAnchor_())
			this._doFocus(anc, true);

		evt.stop();
	}

	/** @internal */
	_chooseDate(target: HTMLTableCellElement | undefined, val: number): void {
		if (target && !jq(target).hasClass(this.$s('disabled'))) {
			var cell = target,
				dateobj = this.getTime();
			switch (this._view) {
			case 'day':
				var oldTime = this.getTime();
				this._setTime(undefined, cell._monofs != null && cell._monofs != 0 ?
						dateobj.getMonth() + cell._monofs : undefined, val, true /*fire onChange */);
				var newTime = this.getTime();
				if (oldTime.getYear() == newTime.getYear()
					&& oldTime.getMonth() == newTime.getMonth()) {
						this._markCal({sameMonth: true}); // optimize
				} else {
					this.rerender(-1);
					this.focus();
				}
				break;
			case 'month':
				this._setTime(undefined, val);
				this._setView('day');
				break;
			case 'year':
				this._setTime(val);
				this._setView('month');
				break;
			case 'decade':
				this._setTime(val);
				this._setView('year');
				break;
			}
		}
	}

	/** @internal */
	_shiftDate(opt: string, ofs: number, ignoreUpdate?: boolean): DateImpl {
		var dateobj = this.getTime(),
			year = dateobj.getFullYear(),
			month = dateobj.getMonth(),
			day = dateobj.getDate(),
			tz = _getTimeZone(this),
			nofix;
		switch (opt) {
		case 'day':
			day += ofs;
			nofix = true;
			break;
		case 'month':
			month += ofs;
			break;
		case 'year':
			year += ofs;
			break;
		case 'decade':
			year += ofs;
			break;
		}
		var newTime = _newDate(year, month, day, !nofix, tz);
		if (!ignoreUpdate) {
			this._value = newTime;
			if (!Renderer.disabled(this, year, month, day, zUtl.today(false, this._defaultTzone))) {
				this._selectedValue = newTime;
				this.fire('onChange', {value: this._selectedValue, shallClose: false, shiftView: true});
			}
		}
		return newTime;
	}

	/** @internal */
	_changeView(evt: zk.Event): void {
		var tm = this.$n('tm'),
			ty = this.$n('ty'),
			tyd = this.$n('tyd'),
			title = this.$n('title');
		if (evt.domTarget == tm)
			this._setView('month');
		else if (evt.domTarget == ty)
			this._setView('year');
		else if (evt.domTarget == tyd)
			this._setView('decade');
		else if (evt.domTarget == title) {
			if (tm == null && ty != null)
				this._setView('year');
			else if (ty == null)
				this._setView('decade');
			else
				this._setView('month');
		}
		evt.stop();
	}

	/** @internal */
	_setView(view: string, force?: number): this {
		/** @internal */
		function _updateArrow(wgt: zul.db.Calendar): void {
			if (wgt.isOutOfRange(true)) {
				jq(wgt.$n('left')).attr('disabled', 'disabled');
			} else {
				jq(wgt.$n('left')).removeAttr('disabled');
			}
			if (wgt.isOutOfRange()) {
				jq(wgt.$n('right')).attr('disabled', 'disabled');
			} else {
				jq(wgt.$n('right')).removeAttr('disabled');
			}
		}
		type ComputedView = (wgt: zul.db.Calendar, out: string[], localizedSymbols: zk.LocalizedSymbols) => void;

		if (this._view != view) {
			this._view = view;

			var out = new zk.Buffer(),
				localizedSymbols = this.getLocalizedSymbols();

			(Renderer[view + 'View'] as ComputedView)(this, out, localizedSymbols);

			jq(this.$n('mid')).after(out.join('')).remove();

			// The root element stays, so these listeners must go while $n() still resolves.
			this.unbindDoubleTap_();
			this.unbindTapHold_();
			var after = [];
			this.unbind_(undefined, after);
			this.bind_(this.desktop, undefined, after);
			// The dropped queue holds the touch binding of zk.Widget.bind_; only that is redone.
			if (zk.mobile || zk.touchEnabled) {
				this.bindSwipe_();
				this.bindDoubleTap_();
				this.bindTapHold_();
			}

			out = [];
			Renderer.titleHTML(this, out, localizedSymbols);
			// eslint-disable-next-line @microsoft/sdl/no-html-method
			jq(this.$n('title')).html(DOMPurify.sanitize(out.join('')));
			jq(this.$n('mid')).transition({scale: 0}, 0).transition({scale: 1}, this.animationSpeed_() as number);

			_updateArrow(this);

			var anc = this.getAnchor_();
			if (anc)
				this._doFocus(anc, true);

		} else if (force) {
			var out: string[] = [],
				localizedSymbols = this.getLocalizedSymbols(),
				oldMid = this.$n('mid')!,
				isLeft = force == -1,
				width = oldMid.offsetWidth,
				x = width * -1,
				self = this,
				animaCSSHTML = this.$s('anima'),
				todayBtn = this.isShowTodayLink() ? jq(this.$n('today')).parent() : undefined;

			if (todayBtn) todayBtn.is(':hidden') && todayBtn.css('display', 'none');

			(Renderer[view + 'View'] as ComputedView)(this, out, localizedSymbols);

			jq(oldMid).after(/*safe*/ '<div style="height:' + jq.px(oldMid.offsetHeight)
					+ ';width:' + jq.px(width) + '" class="' + animaCSSHTML
					+ '"><div class="' + animaCSSHTML + '-inner"></div');

			var animaInner = oldMid.nextSibling!.firstChild!;
			jq(animaInner).append(oldMid);
			oldMid = animaInner.firstChild as HTMLElement;
			if (isLeft) {
				jq(oldMid).before(out.join('')).remove();
			} else {
				jq(oldMid).after(out.join('')).remove();
			}

			// clear for _makrCal to get the latest reference
			this.clearCache();
			if (view != 'decade')
				this._markCal();

			var newMid: HTMLElement;
			if (isLeft) {
				jq(animaInner.firstChild!).after(oldMid);
				newMid = oldMid.previousSibling as HTMLElement;
				jq(animaInner).css({left: x});
				x = 0;
			} else {
				jq(animaInner.firstChild!).before(oldMid);
				newMid = oldMid.nextSibling as HTMLElement;
			}

			jq(animaInner).animate({left: x}, {
				duration: this.animationSpeed_(),
				always: function (/*callback*/) {
					self.domUnlisten_(oldMid, 'onClick', '_clickDate');
					jq(animaInner.parentNode!).after(newMid).remove();
					self.domListen_(newMid, 'onClick', '_clickDate');
					var out = [];
					Renderer.titleHTML(self, out, localizedSymbols);
					// eslint-disable-next-line @microsoft/sdl/no-html-method
					jq(self.$n('title')).html(DOMPurify.sanitize(out.join('')));
					self.clearCache();
					if (todayBtn) todayBtn.css('display', '');
				}
			});

			_updateArrow(this);
		}
		return this;
	}

	/**
	 * Returns the symbols used for the localization, such as the names of the months and
	 * the days of the week.
	 * @returns the symbols of this calendar if set, otherwise the ones of the browser
	 * locale
	 */
	getLocalizedSymbols(): zk.LocalizedSymbols {
		return this._localizedSymbols || {
			DOW_1ST: zk.DOW_1ST,
			MINDAYS: zk.MINDAYS,
				ERA: zk.ERA,
			 YDELTA: zk.YDELTA,
			LAN_TAG: zk.LAN_TAG,
			   SDOW: zk.SDOW,
			  S2DOW: zk.S2DOW,
			   FDOW: zk.FDOW,
			   SMON: zk.SMON,
			  S2MON: zk.S2MON,
			   FMON: zk.FMON,
				APM: zk.APM
		};
	}

	/**
	 * Check whether the date is out of range between 1900~2100 years
	 * @param left - it is used for the left arrow button
	 * @param date - the date object for the range if null, the current value
	 * of {@link getTime} is assumed.
	 * @returns if true it means the date is out of range.
	 * @since 6.5.3
	 */
	isOutOfRange(left?: boolean, date?: Date): boolean {
		var view = this._view,
			val = date || this.getTime(),
			y = val.getFullYear(),
			yofs = y - (y % 10 + 1),
			ydec = zk.parseInt(y / 100),
			minyear = this._minyear,
			maxyear = this._maxyear,
			mincen = zk.parseInt(minyear / 100) * 100,
			maxcen = zk.parseInt(maxyear / 100) * 100;

		if (view == 'decade') {
			var value = ydec * 100;
			return left ? value == mincen : value == maxcen;
		} else if (view == 'year') {
			var value = yofs;
			return left ? value < minyear : value + 10 >= maxyear;
		} else if (view == 'day') {
			var value = y,
				m = val.getMonth();
			return left ? value <= minyear && m == 0 : value >= maxyear && m == 11;
		} else {
			var value = y;
			return left ? value <= minyear : value >= maxyear;
		}

	}

	/** @internal */
	_markCal(opts?: MarkCalOptions): void {
		this._markCal0(opts);
		var anc: HTMLAnchorElement | undefined;
		if ((anc = this.getAnchor_()) && (!opts || !opts.silent))
			this._doFocus(anc, opts && opts.timeout);
	}

	// calendar-ctrl.js will override this function
	/** @internal */
	_markCal0(opts?: MarkCalOptions): void {
		var	seldate = this.getTime(),
			m = seldate.getMonth(),
			mid = this.$n('mid')!,
			$mid = jq(mid),
			seldClass = this.$s('selected'),
			y = seldate.getFullYear(),
			minyear = this._minyear,
			maxyear = this._maxyear;

		if (this._view == 'day') {
			//B70-ZK-2477, if zul declares the locale, don't use system's locale
			var DOW_1ST = zk.DOW_1ST;
			if (this._localizedSymbols && this._localizedSymbols.DOW_1ST != undefined) {
				DOW_1ST = this._localizedSymbols.DOW_1ST;
			}
			var d = seldate.getDate(),
				tz = seldate.getTimeZone(),
				v = Dates.newInstance([y, m, 1], 'UTC').getDay() - DOW_1ST,
				last = Dates.newInstance([y, m + 1, 0], 'UTC').getDate(), //last date of this month
				prev = Dates.newInstance([y, m, 0], 'UTC').getDate(), //last date of previous month
				today = zUtl.today(false, tz), //no time part
				outsideClass = this.$s('outside'),
				disdClass = this.$s('disabled');

			$mid.find('.' + seldClass).removeClass(seldClass);
			if (!opts || !opts.sameMonth) {
				$mid.find('.' + outsideClass).removeClass(outsideClass);
				$mid.find('.' + disdClass).removeClass(disdClass);
				// A cross-month redraw rebuilds each <td>'s day value and monofs
				// (see below), so a range highlight painted for the old month is
				// now on the wrong cells. Only this widget knows the grid was
				// rebuilt — the caller does not repaint after _markCal — so strip
				// it here. Not on sameMonth updates: those keep the same cells, so
				// a caller's highlight must survive them.
				$mid.find('td.' + this.$s('cell'))
					.removeClass(RANGE_HIGHLIGHT_CLASSES.join(' '));
			}

			if (v < 0) v += 7;
			for (var j = 0, cur = -v + 1; j < 6; ++j) {
				var week = this.$n<HTMLTableRowElement>('w' + j);
				if (week != null) {
					for (var k = 0; k < 7; ++k, ++cur) {
						v = cur <= 0 ? prev + cur : cur <= last ? cur : cur - last;
						if (k == 0 && cur > last)
							week.style.display = 'none';
						else {
							if (k == 0) week.style.display = '';
							var	monofs = cur <= 0 ? -1 : cur <= last ? 0 : 1,
								bSel = cur == d;

							// Bug B65-ZK-1804: check whether the date is out of range
							if (y >= maxyear && m == 11 && monofs == 1
									|| y <= minyear && m == 0 && monofs == -1) {
								// This trailing cell is skipped entirely (not re-rendered)
								// at the year extreme, so it keeps the day-key ('value')
								// from a PRIOR render. Clear it so nothing keyed off that
								// value — a range highlight, a click — can phantom-tag
								// this stale cell.
								jq(week.cells[k]).removeData('value');
								continue;
							}

							var $cell = jq(week.cells[k]),
								isSelectDisabled = Renderer.disabled(this, y, m + monofs, v, today);

							$cell[0]._monofs = monofs;
							if (bSel && !isSelectDisabled) {
								$cell.addClass(seldClass);
							}


							if (!opts || !opts.sameMonth) { // optimize
								if (monofs) {
									$cell.addClass(outsideClass);
								}
								if (isSelectDisabled) {
									$cell.addClass(disdClass);
								}
								// eslint-disable-next-line @microsoft/sdl/no-inner-html
								$cell[0].innerHTML = DOMPurify.sanitize(Renderer.cellHTML(this, y, m + monofs, v, monofs)) as unknown as string;
								$cell[0].setAttribute('aria-label', Renderer.cellAriaLabel(this, y, m + monofs, v, monofs, k));
								$cell.data('value', v);
							}
						}
					}
				}
			}
		} else {
			var isMon = this._view == 'month',
				field = isMon ? 'm' : 'y',
				index = isMon ? m : y % 10 + 1,
				node: HTMLElement | undefined;

			$mid.find('.' + seldClass).removeClass(seldClass);

			for (var j = 0; j < 12; ++j)
				if (index == j && (node = this.$n(field + j)))
					jq(node).addClass(seldClass);
		}
	}

	/**
	 * Returns the CSS class names; it also adds the one of the week-of-year column.
	 * @param no - the parts to exclude
	 * @returns the CSS class names
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		var cls = '';
		if (this._weekOfYear)
			cls += this.$s('wk') + ' ';
		return cls + super.domClass_(no);
	}

	/**
	 * Returns the speed of the animation of shifting the view.
	 * @returns `slow`, `fast` or the duration in milliseconds
	 * @protected
	 */
	animationSpeed_(): 'slow' | 'fast' | number {
		return zk(this).getAnimationSpeed();
	}

	/**
	 * Returns the anchor element of the calendar.
	 * @returns the anchor; `undefined` if the calendar is not rendered.
	 * @internal
	 */
	getAnchor_(): HTMLAnchorElement | undefined {
		return this.$n('a');
	}

	// Bug 2936994, fixed unnecessary setting scrollTop
	/** @internal */
	_doFocus(n: HTMLElement, timeout?: number | boolean): void {
		if (zk.gecko && timeout)
			setTimeout(() => zk(n).focus()); // FIXME: missing timeout argument?
		else
			zk(n).focus();
	}
}