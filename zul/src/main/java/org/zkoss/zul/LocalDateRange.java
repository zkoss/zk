/* LocalDateRange.java

        Purpose:

        Description:

        History:
                Fri May 08 15:16:18 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zul;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import java.util.OptionalLong;

/**
 * An immutable {@link LocalDate}-based range, the {@code java.time} counterpart
 * to {@link DateRange}. See {@link DateRange} for full semantics — same null
 * handling, same non-swapping policy, same comparison contract. Unlike
 * {@link DateRange}, {@link #getDays()} counts calendar days.
 *
 * @author peaker
 * @since 11.0.0
 */
public final class LocalDateRange implements Serializable, Comparable<LocalDateRange> {

	private static final long serialVersionUID = 9165410618134924839L;

	private final LocalDate _begin;
	private final LocalDate _end;

	/**
	 * Constructs a new range. Either end may be {@code null}.
	 *
	 * @param begin the begin date (inclusive), or {@code null}
	 * @param end the end date (inclusive), or {@code null}
	 */
	public LocalDateRange(LocalDate begin, LocalDate end) {
		this._begin = begin;
		this._end = end;
	}

	/**
	 * Static factory equivalent to {@link #LocalDateRange(LocalDate, LocalDate)}.
	 *
	 * @param begin the begin date, or {@code null}
	 * @param end the end date, or {@code null}
	 * @return a new {@code LocalDateRange}
	 */
	public static LocalDateRange of(LocalDate begin, LocalDate end) {
		return new LocalDateRange(begin, end);
	}

	/**
	 * Returns the begin date, or {@code null} if the range has an open start.
	 *
	 * @return the begin date, or {@code null}
	 */
	public LocalDate getBegin() {
		return _begin;
	}

	/**
	 * Returns the end date, or {@code null} if the range has an open end.
	 *
	 * @return the end date, or {@code null}
	 */
	public LocalDate getEnd() {
		return _end;
	}

	/**
	 * Returns whether both ends are null.
	 *
	 * @return {@code true} if both ends are {@code null}
	 */
	public boolean isEmpty() {
		return _begin == null && _end == null;
	}

	/**
	 * Returns whether only the end is set.
	 *
	 * @return {@code true} if {@code begin} is {@code null} but {@code end} is not
	 */
	public boolean isOpenStart() {
		return _begin == null && _end != null;
	}

	/**
	 * Returns whether only the begin is set.
	 *
	 * @return {@code true} if {@code end} is {@code null} but {@code begin} is not
	 */
	public boolean isOpenEnd() {
		return _begin != null && _end == null;
	}

	/**
	 * Returns whether both ends are set.
	 *
	 * @return {@code true} if both ends are non-{@code null}
	 */
	public boolean isClosed() {
		return _begin != null && _end != null;
	}

	/**
	 * Tests whether the supplied date falls within this range, both ends
	 * included. A {@code null} end is unbounded; an empty range contains nothing.
	 *
	 * @param value the date to test, may be {@code null}
	 * @return {@code true} if {@code value} is in the range; {@code false} if
	 * {@code value} is {@code null} or the range is empty
	 */
	public boolean contains(LocalDate value) {
		if (value == null || isEmpty())
			return false;
		if (_begin != null && value.isBefore(_begin))
			return false;
		if (_end != null && value.isAfter(_end))
			return false;
		return true;
	}

	/**
	 * Returns the inclusive calendar-day count wrapped in an {@link OptionalLong}.
	 * A same-day closed range returns {@code OptionalLong.of(1)}; an inverted
	 * closed range returns a negative value, such as {@code -2} for an end
	 * one day before the begin (this class does not auto-swap). Returns
	 * {@link OptionalLong#empty()} for a range that is not closed.
	 *
	 * @return the inclusive day count for closed ranges, or
	 *         {@link OptionalLong#empty()} when either endpoint is null
	 */
	public OptionalLong getDays() {
		if (!isClosed())
			return OptionalLong.empty();
		long diff = ChronoUnit.DAYS.between(_begin, _end);
		return OptionalLong.of(diff >= 0 ? diff + 1 : diff - 1);
	}

	/**
	 * Tests whether this range overlaps the supplied range, ends included.
	 * {@code null} ends are treated as unbounded. An empty range never overlaps.
	 *
	 * @param other the other range, may be {@code null} (never overlaps)
	 * @return {@code true} if the two share at least one day
	 */
	public boolean overlaps(LocalDateRange other) {
		if (other == null || this.isEmpty() || other.isEmpty())
			return false;
		if (this._begin != null && other._end != null && this._begin.isAfter(other._end))
			return false;
		if (other._begin != null && this._end != null && other._begin.isAfter(this._end))
			return false;
		return true;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		LocalDateRange other = (LocalDateRange) o;
		return Objects.equals(_begin, other._begin) && Objects.equals(_end, other._end);
	}

	@Override
	public int hashCode() {
		return Objects.hash(_begin, _end);
	}

	@Override
	public String toString() {
		String b = (_begin == null) ? "" : _begin.toString();
		String e = (_end == null) ? "" : _end.toString();
		return b + " ~ " + e;
	}

	/**
	 * Compares the begin values, then the end values; a {@code null}
	 * begin or end is smaller than any non-null one.
	 *
	 * @throws NullPointerException if {@code o} is {@code null}
	 */
	@Override
	public int compareTo(LocalDateRange o) {
		Objects.requireNonNull(o, "other");
		int c = compareNullable(this._begin, o._begin);
		if (c != 0)
			return c;
		return compareNullable(this._end, o._end);
	}

	private static int compareNullable(LocalDate a, LocalDate b) {
		if (a == b)
			return 0;
		if (a == null)
			return -1;
		if (b == null)
			return 1;
		return a.compareTo(b);
	}
}
