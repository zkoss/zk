/* dateImpl.ts

	Purpose:
		date with timezone information
	Description:
		Methods defined in DateImpl object is pretty similar to js Date object.
		The difference is there is timezone information in DateImpl object,
		but isn't in js Date object.
	History:
		Tue Dec 5 12:35:34     2017, Created by bobpeng

Copyright (C) 2017 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
export namespace dateImpl_global {
	/**
	 * The factory of {@link DateImpl}, also available as the global `Dates`.
	 */
	export const Dates = {
		/**
		 * Creates a {@link DateImpl}, a date that carries its time zone.
		 *
		 * The argument `param` selects the date:
		 * - omitted: the current time;
		 * - a number: the milliseconds since the epoch (like `new Date(ms)`);
		 * - a {@link DateImpl}: a copy that has the same time zone as the original
		 * (`tz` is ignored);
		 * - an array `[year, month, date, hours, minutes, seconds, milliseconds]`
		 * (the arguments of `Date.UTC`; the month is 0-based): the wall-clock
		 * fields in the time zone `tz`.
		 *
		 * Note: an `undefined` `param` together with a `tz` is not supported.
		 * @param param - the date, as described above
		 * @param tz - the time zone ID, such as `Asia/Taipei`.
		 * If omitted, the time zone of the browser (`zk.mm.tz.guess()`) is used.
		 * A `GMT+hh:mm` ID whose offset is not a whole hour is not fully supported: the
		 * array fields are taken as UTC (see {@link DateImpl.getTimeZone}).
		 * @returns the new date
		 */
		newInstance(param?: number | DateImpl | Parameters<DateConstructor['UTC']>, tz?: string): DateImpl {
			let m: Moment;
			if (!tz)
				tz = zk.mm.tz.guess();
			if (arguments.length == 0) {
				m = zk.mm();
			} else if (typeof param == 'number') {
				m = zk.mm(param);
			} else if (param instanceof DateImpl) {
				m = zk.mm(param._moment);
				tz = param._timezone;
			} else if (param instanceof Array) { // [y, m, d, hr, min, sec, millisec]
				var d = new Date(Date.UTC(...param));
				if (param[0] < 100) d.setUTCFullYear(param[0]); //ZK-4292: incorrect year when the year is less than 100
				m = zk.mm.tz([d.getUTCFullYear(), d.getUTCMonth(), d.getUTCDate(),
					d.getUTCHours(), d.getUTCMinutes(), d.getUTCSeconds(), d.getUTCMilliseconds()], parseTzId(tz));
			}
			// Each possible type of `m` are covered by the `if-else` sequence of.
			return new DateImpl(m!, tz);
		}
	};

	/**
	 * A date with a time zone. Its methods are similar to those of the JavaScript
	 * `Date`, except that the fields (such as {@link getHours}) are read and written in
	 * the time zone of this object rather than that of the browser. Create it with
	 * {@link Dates.newInstance}.
	 *
	 * The setters modify this object and, like `Date`, return the new time in
	 * milliseconds. `toString()` and `valueOf()` are implemented; `toDateString()`,
	 * `toTimeString()`, `toLocaleDateString()`, `toLocaleTimeString()`,
	 * `toUTCString()`, `toISOString()` and `toJSON()` are not (they return an empty
	 * string).
	 */
	export class DateImpl {
		/** @internal */
		_moment: Moment;
		/** @internal */
		_timezone: string;
		/**
		 * @param m - the moment that holds the time
		 * @param tz - the time zone ID. A `GMT+hh:mm`/`GMT-hh:mm` ID whose offset is not
		 * a whole hour is stored as `UTC`, and the offset is applied to `m` only if the
		 * UTC offset of `m` is 0; such an ID is not fully supported (see
		 * {@link getTimeZone}).
		 */
		constructor(m: Moment, tz: string) {
			this._moment = m;
			this._timezone = parseTzId(tz);
			this._offsetIfNonWholeHour(tz, false);
		}
		/**
		 * Sets the time zone of this date. The same instant is then read in the new
		 * time zone. A non-whole-hour `GMT+hh:mm` ID is not fully supported: the fields
		 * are read in UTC, and the instant may be shifted (see {@link getTimeZone}).
		 * @param v - the time zone ID, such as `Asia/Taipei`. Ignored if omitted or
		 * empty.
		 * @returns this object
		 */
		tz(v?: string): this {
			if (v) {
				this._timezone = parseTzId(v);
				this._offsetIfNonWholeHour(v, true);
			}
			return this;
		}
		/** @internal */
		_getTzMoment(): Moment {
			return this._moment.tz(this._timezone);
		}
		/** @internal */
		_getUTCMoment(): Moment {
			return this._moment.tz('UTC');
		}
		/** @internal */
		_toLocalDate(): Date {
			// ZK-6214: avoid moment's toDate(); it reads the date in the browser's time zone, not this one
			return new Date(new Date(0).setFullYear(this.getFullYear(), this.getMonth(), this.getDate()));
		}
		/**
		 * @returns the time zone ID of this date, `UTC` for a `GMT+hh:mm`/`GMT-hh:mm`
		 * ID whose offset is not a whole hour. Such an ID is not fully supported: the
		 * offset may be lost when the fields are read.
		 */
		getTimeZone(): string {
			return this._timezone;
		}
		/**
		 * @returns the day of the month (1-31) in the time zone of this date.
		 */
		getDate(): number {
			return this._getTzMoment().date();
		}
		/**
		 * @returns the day of the week (0-6, 0 is Sunday) in the time zone of this date.
		 */
		getDay(): number {
			return this._getTzMoment().day();
		}
		/**
		 * @returns the four-digit year in the time zone of this date.
		 */
		getFullYear(): number {
			return this._getTzMoment().year();
		}
		/**
		 * @returns the hours (0-23) in the time zone of this date.
		 */
		getHours(): number {
			return this._getTzMoment().hour();
		}
		/**
		 * @returns the milliseconds (0-999) in the time zone of this date.
		 */
		getMilliseconds(): number {
			return this._getTzMoment().millisecond();
		}
		/**
		 * @returns the minutes (0-59) in the time zone of this date.
		 */
		getMinutes(): number {
			return this._getTzMoment().minute();
		}
		/**
		 * @returns the month (0-11, 0 is January) in the time zone of this date.
		 */
		getMonth(): number {
			return this._getTzMoment().month();
		}
		/**
		 * @returns the seconds (0-59) in the time zone of this date.
		 */
		getSeconds(): number {
			return this._getTzMoment().second();
		}
		/**
		 * @returns the number of milliseconds since the epoch (UTC).
		 */
		getTime(): number {
			return this._moment.valueOf();
		}
		/**
		 * @returns the difference, in minutes, between UTC and the time zone of this date
		 * (positive if the time zone is behind UTC), as `Date.getTimezoneOffset()`.
		 */
		getTimezoneOffset(): number {
			return -this._getTzMoment().utcOffset();
		}
		/**
		 * @returns the day of the month (1-31) in UTC.
		 */
		getUTCDate(): number {
			return this._getUTCMoment().date();
		}
		/**
		 * @returns the day of the week (0-6, 0 is Sunday) in UTC.
		 */
		getUTCDay(): number {
			return this._getUTCMoment().day();
		}
		/**
		 * @returns the four-digit year in UTC.
		 */
		getUTCFullYear(): number {
			return this._getUTCMoment().year();
		}
		/**
		 * @returns the hours (0-23) in UTC.
		 */
		getUTCHours(): number {
			return this._getUTCMoment().hour();
		}
		/**
		 * @returns the milliseconds (0-999) in UTC.
		 */
		getUTCMilliseconds(): number {
			return this._getUTCMoment().millisecond();
		}
		/**
		 * @returns the minutes (0-59) in UTC.
		 */
		getUTCMinutes(): number {
			return this._getUTCMoment().minute();
		}
		/**
		 * @returns the month (0-11, 0 is January) in UTC.
		 */
		getUTCMonth(): number {
			return this._getUTCMoment().month();
		}
		/**
		 * @returns the seconds (0-59) in UTC.
		 */
		getUTCSeconds(): number {
			return this._getUTCMoment().second();
		}
		/**
		 * @returns the year minus 1900, in the time zone of this date.
		 */
		getYear(): number {
			return this._getTzMoment().year() - 1900;
		}
		/**
		 * Sets the day of the month in the time zone of this date.
		 * @param date - the day of the month (1-31)
		 * @returns the new time, in milliseconds since the epoch
		 */
		// eslint-disable-next-line zk/javaStyleSetterSignature
		setDate(date: number): number {
			return this._getTzMoment().date(date).valueOf();
		}
		/**
		 * Sets the year, and optionally the month and the day of the month, in the time
		 * zone of this date.
		 * @param y - the four-digit year
		 * @param m - the month (0-11). Unchanged if omitted.
		 * @param d - the day of the month (1-31). Unchanged if omitted; used only if `m`
		 * is given.
		 * @returns the new time, in milliseconds since the epoch
		 */
		// eslint-disable-next-line zk/javaStyleSetterSignature
		setFullYear(y: number, m?: number, d?: number): number {
			var mt = this._getTzMoment();
			mt.year(y);
			if (m != null) {
				mt.month(m);
				if (d != null) mt.date(d);
			}
			return mt.valueOf();
		}
		/**
		 * Sets the hours, and optionally the minutes, seconds and milliseconds, in the
		 * time zone of this date.
		 * @param hr - the hours (0-23)
		 * @param min - the minutes (0-59). Unchanged if omitted.
		 * @param sec - the seconds (0-59). Unchanged if omitted; used only if `min` is
		 * given.
		 * @param msec - the milliseconds (0-999). Unchanged if omitted; used only if
		 * `sec` is given.
		 * @returns the new time, in milliseconds since the epoch
		 */
		// eslint-disable-next-line zk/javaStyleSetterSignature
		setHours(hr: number, min?: number, sec?: number, msec?: number): number {
			var mt = this._getTzMoment();
			mt.hour(hr);
			if (min != null) {
				mt.minute(min);
				if (sec != null) {
					mt.second(sec);
					if (msec != null) mt.millisecond(msec);
				}
			}
			return mt.valueOf();
		}
		/**
		 * Sets the milliseconds in the time zone of this date.
		 * @param milliseconds - the milliseconds (0-999)
		 * @returns the new time, in milliseconds since the epoch
		 */
		// eslint-disable-next-line zk/javaStyleSetterSignature
		setMilliseconds(milliseconds: number): number {
			return this._getTzMoment().millisecond(milliseconds).valueOf();
		}
		/**
		 * Sets the minutes in the time zone of this date.
		 * @param minutes - the minutes (0-59)
		 * @returns the new time, in milliseconds since the epoch
		 */
		// eslint-disable-next-line zk/javaStyleSetterSignature
		setMinutes(minutes: number): number {
			return this._getTzMoment().minute(minutes).valueOf();
		}
		/**
		 * Sets the month in the time zone of this date.
		 * @param month - the month (0-11, 0 is January)
		 * @returns the new time, in milliseconds since the epoch
		 */
		// eslint-disable-next-line zk/javaStyleSetterSignature
		setMonth(month: number): number {
			return this._getTzMoment().month(month).valueOf();
		}
		/**
		 * Sets the seconds in the time zone of this date.
		 * @param seconds - the seconds (0-59)
		 * @returns the new time, in milliseconds since the epoch
		 */
		// eslint-disable-next-line zk/javaStyleSetterSignature
		setSeconds(seconds: number): number {
			return this._getTzMoment().second(seconds).valueOf();
		}
		/**
		 * Sets the time of this date.
		 * @param time - the number of milliseconds since the epoch (UTC)
		 * @returns the new time, in milliseconds since the epoch
		 */
		// eslint-disable-next-line zk/javaStyleSetterSignature
		setTime(time: number): number {
			this._moment = zk.mm(time);
			return this._moment.valueOf();
		}
		/**
		 * Sets the day of the month in UTC.
		 * @param uTCDate - the day of the month (1-31)
		 * @returns the new time, in milliseconds since the epoch
		 */
		// eslint-disable-next-line zk/javaStyleSetterSignature
		setUTCDate(uTCDate: number): number {
			return this._getUTCMoment().date(uTCDate).valueOf();
		}
		/**
		 * Sets the year in UTC.
		 * @param uTCFullYear - the four-digit year
		 * @returns the new time, in milliseconds since the epoch
		 */
		// eslint-disable-next-line zk/javaStyleSetterSignature
		setUTCFullYear(uTCFullYear: number): number {
			return this._getUTCMoment().year(uTCFullYear).valueOf();
		}
		/**
		 * Sets the hours in UTC.
		 * @param uTCHours - the hours (0-23)
		 * @returns the new time, in milliseconds since the epoch
		 */
		// eslint-disable-next-line zk/javaStyleSetterSignature
		setUTCHours(uTCHours: number): number {
			return this._getUTCMoment().hour(uTCHours).valueOf();
		}
		/**
		 * Sets the milliseconds in UTC.
		 * @param uTCMilliseconds - the milliseconds (0-999)
		 * @returns the new time, in milliseconds since the epoch
		 */
		// eslint-disable-next-line zk/javaStyleSetterSignature
		setUTCMilliseconds(uTCMilliseconds: number): number {
			return this._getUTCMoment().millisecond(uTCMilliseconds).valueOf();
		}
		/**
		 * Sets the minutes in UTC.
		 * @param uTCMinutes - the minutes (0-59)
		 * @returns the new time, in milliseconds since the epoch
		 */
		// eslint-disable-next-line zk/javaStyleSetterSignature
		setUTCMinutes(uTCMinutes: number): number {
			return this._getUTCMoment().minute(uTCMinutes).valueOf();
		}
		/**
		 * Sets the month in UTC.
		 * @param uTCMonth - the month (0-11, 0 is January)
		 * @returns the new time, in milliseconds since the epoch
		 */
		// eslint-disable-next-line zk/javaStyleSetterSignature
		setUTCMonth(uTCMonth: number): number {
			return this._getUTCMoment().month(uTCMonth).valueOf();
		}
		/**
		 * Sets the seconds in UTC.
		 * @param uTCSeconds - the seconds (0-59)
		 * @returns the new time, in milliseconds since the epoch
		 */
		// eslint-disable-next-line zk/javaStyleSetterSignature
		setUTCSeconds(uTCSeconds: number): number {
			return this._getUTCMoment().second(uTCSeconds).valueOf();
		}
		/**
		 * Sets the year in the time zone of this date. Unlike `Date.setYear()`, the value
		 * is used as is (not as an offset from 1900).
		 * @param year - the year
		 * @returns the new time, in milliseconds since the epoch
		 */
		// eslint-disable-next-line zk/javaStyleSetterSignature
		setYear(year: number): number {
			return this._getTzMoment().year(year).valueOf();
		}
		/**
		 * @returns the date as a string in the format of moment's `toString()`, in the
		 * time zone of this date
		 */
		toString(): string {
			return String(this._getTzMoment());
		}
		/**
		 * @returns the number of milliseconds since the epoch (UTC), the same as
		 * {@link getTime}
		 */
		valueOf(): number {
			return this._moment.valueOf();
		}
		/**
		 * Not implemented.
		 * @returns always an empty string
		 */
		toDateString(): string {
			return '';
		}
		/**
		 * Not implemented.
		 * @returns always an empty string
		 */
		toTimeString(): string {
			return '';
		}
		/**
		 * Not implemented.
		 * @returns always an empty string
		 */
		toLocaleDateString(): string {
			return '';
		}
		/**
		 * Not implemented.
		 * @returns always an empty string
		 */
		toLocaleTimeString(): string {
			return '';
		}
		/**
		 * Not implemented.
		 * @returns always an empty string
		 */
		toUTCString(): string {
			return '';
		}
		/**
		 * Not implemented.
		 * @returns always an empty string
		 */
		toISOString(): string {
			return '';
		}
		/**
		 * Not implemented.
		 * @param key - unused
		 * @returns always an empty string
		 */
		toJSON(key: never): string {
			return '';
		}
		/** @internal */
		_offsetIfNonWholeHour(id: string, keepLocalTime: boolean): void {
			if (gmtNonWholeHour.test(id)) {
				const sign = id.charAt(3) === '+' ? '-' : '+',
					offset = sign + id.substring(4),
					minutes = parseInt(sign + id.substring(4, 6)) * 60 + parseInt(sign + id.substring(7));
				if (this._moment.utcOffset() === 0) // offset only if the utcOffset() is NOT set
					// moment rejects an offset string beyond -12:00/+14:00 but reads a number under 16 as hours
					this._moment.utcOffset(Math.abs(minutes) < 16 ? offset : minutes, keepLocalTime);
			}
		}
	}
}

/**
 * Regex to check if the timezone is GMT with whole hour offset.
 */
const gmtNonWholeHour = /^GMT([+-])(\d{2}):(?!00$)(\d{2})$/i;

function parseTzId(id: string): string {
	// non-whole-hour GMT case, return UTC and set utcOffset() later
	return gmtNonWholeHour.test(id) ? 'UTC' : id;
}

zk.copy(window, dateImpl_global);