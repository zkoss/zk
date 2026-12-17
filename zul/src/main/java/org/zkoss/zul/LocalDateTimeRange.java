/* LocalDateTimeRange.java

        Purpose:

        Description:

        History:
                Fri May 08 15:16:27 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zul;

import java.io.Serializable;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * An immutable {@link LocalDateTime}-based range, the {@code java.time}
 * counterpart to {@link DateRange} for date-with-time scenarios. See
 * {@link DateRange} for general semantics; the only difference here is that
 * {@link #getDuration()} returns a {@link Duration} (or {@code null} when not
 * closed) instead of a day count.
 *
 * @author peaker
 * @since 11.0.0
 */
public final class LocalDateTimeRange implements Serializable, Comparable<LocalDateTimeRange> {

	private static final long serialVersionUID = 3676279883778943234L;

	private final LocalDateTime _begin;
	private final LocalDateTime _end;

	/**
	 * Constructs a new range. Either end may be {@code null}.
	 *
	 * @param begin the begin date-time (inclusive), or {@code null}
	 * @param end the end date-time (inclusive), or {@code null}
	 */
	public LocalDateTimeRange(LocalDateTime begin, LocalDateTime end) {
		this._begin = begin;
		this._end = end;
	}

	/**
	 * Static factory equivalent to {@link #LocalDateTimeRange(LocalDateTime, LocalDateTime)}.
	 *
	 * @param begin the begin date-time, or {@code null}
	 * @param end the end date-time, or {@code null}
	 * @return a new {@code LocalDateTimeRange}
	 */
	public static LocalDateTimeRange of(LocalDateTime begin, LocalDateTime end) {
		return new LocalDateTimeRange(begin, end);
	}

	/**
	 * Returns the begin date-time, or {@code null} if the range has an open start.
	 *
	 * @return the begin date-time, or {@code null}
	 */
	public LocalDateTime getBegin() {
		return _begin;
	}

	/**
	 * Returns the end date-time, or {@code null} if the range has an open end.
	 *
	 * @return the end date-time, or {@code null}
	 */
	public LocalDateTime getEnd() {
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
	 * Tests whether the supplied date-time falls within this range, both ends
	 * included. A {@code null} end is unbounded; an empty range contains nothing.
	 *
	 * @param value the date-time to test, may be {@code null} (never contained)
	 * @return {@code true} if {@code value} is in the range
	 */
	public boolean contains(LocalDateTime value) {
		if (value == null || isEmpty())
			return false;
		if (_begin != null && value.isBefore(_begin))
			return false;
		if (_end != null && value.isAfter(_end))
			return false;
		return true;
	}

	/**
	 * Returns the {@link Duration} between {@code begin} and {@code end} for a
	 * closed range, or {@code null} otherwise. The duration is signed: it is
	 * negative if {@code end} is before {@code begin}, since the class does
	 * not auto-swap.
	 *
	 * @return the duration, or {@code null} for non-closed ranges
	 */
	public Duration getDuration() {
		if (!isClosed())
			return null;
		return Duration.between(_begin, _end);
	}

	/**
	 * Tests whether this range overlaps the supplied range, ends included.
	 * {@code null} ends are treated as unbounded. An empty range never overlaps.
	 *
	 * @param other the other range, may be {@code null} (never overlaps)
	 * @return {@code true} if the two share at least one date-time
	 */
	public boolean overlaps(LocalDateTimeRange other) {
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
		LocalDateTimeRange other = (LocalDateTimeRange) o;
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
	public int compareTo(LocalDateTimeRange o) {
		Objects.requireNonNull(o, "other");
		int c = compareNullable(this._begin, o._begin);
		if (c != 0)
			return c;
		return compareNullable(this._end, o._end);
	}

	private static int compareNullable(LocalDateTime a, LocalDateTime b) {
		if (a == b)
			return 0;
		if (a == null)
			return -1;
		if (b == null)
			return 1;
		return a.compareTo(b);
	}
}
