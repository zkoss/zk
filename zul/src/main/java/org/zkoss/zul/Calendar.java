/* Calendar.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Mon Apr 24 17:12:27     2006, Created by tomyeh
}}IS_NOTE

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;

import org.zkoss.json.JavaScriptValue;
import org.zkoss.lang.Objects;
import org.zkoss.mesg.Messages;
import org.zkoss.util.Locales;
import org.zkoss.util.TimeZones;
import org.zkoss.zk.au.AuRequests;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.InputEvent;
import org.zkoss.zul.ext.Constrainted;
import org.zkoss.zul.impl.XulElement;
import org.zkoss.zul.mesg.MZul;

/**
 * A month calendar that lets the user pick a date. Picking a date sets the
 * value and fires {@code onChange} (an {@link InputEvent}). Unlike
 * {@link Datebox}, the value is never null.
 *
 * <p>Default {@link #getZclass}: z-calendar. (since 3.5.0)
 *
 * <p>With ZK EE, {@link #setWeekOfYear} shows the week number of each week,
 * and clicking one fires {@code onWeekClick} with the week number as the event
 * data (since 6.5.0). For example,
 * <pre>{@code
 * <calendar weekOfYear="true" constraint="no past"
 *     onChange="@command('pick')" onWeekClick="@command('pickWeek')"/>
 * }</pre>
 *
 * @author tomyeh
 */
public class Calendar extends XulElement implements Constrainted {
	private ZonedDateTime _value;
	private TimeZone _defaultTzone = TimeZones.getCurrent();
	private boolean _weekOfYear;
	private boolean _showTodayLink = false;
	private String _todayLinkLabel = Messages.get(MZul.CALENDAR_TODAY);
	private SimpleDateConstraint _constraint;

	private String _name;

	static {
		addClientEvent(Calendar.class, Events.ON_CHANGE, CE_IMPORTANT | CE_REPEAT_IGNORE);
		addClientEvent(Calendar.class, Events.ON_WEEK_CLICK, CE_REPEAT_IGNORE);
	}

	/** Constructs a calendar whose value is the start of today in the default
	 * time zone of the JVM.
	 */
	public Calendar() {
		this((ZonedDateTime) null);
	}

	/** Constructs a calendar with the given value, in the default time zone
	 * of the JVM.
	 * @param value the date to assign, or null for the start of today in the
	 * default time zone of the JVM
	 */
	public Calendar(Date value) {
		this(value == null ? null : ZonedDateTime.ofInstant(value.toInstant(), ZoneId.systemDefault()));
	}

	/** Constructs a calendar with the given value. Its zone is kept for the
	 * values set later.
	 * @param value the date to assign, or null for the start of today in the
	 * default time zone of the JVM
	 */
	public Calendar(ZonedDateTime value) {
		_value = value != null ? value : ZonedDateTime.now().truncatedTo(ChronoUnit.DAYS);
	}

	/** Constructs a calendar with the given value, in the default time zone
	 * of the JVM.
	 * @param value the date to assign, or null for the start of today in the
	 * default time zone of the JVM
	 */
	public Calendar(LocalDateTime value) {
		this(value == null ? null : value.atZone(ZoneId.systemDefault()));
	}

	/** Constructs a calendar with the start of the given date, in the default
	 * time zone of the JVM.
	 * @param value the date to assign, or null for the start of today in the
	 * default time zone of the JVM
	 */
	public Calendar(LocalDate value) {
		this(value == null ? null : value.atStartOfDay(ZoneId.systemDefault()));
	}

	/**
	 * Sets whether to show the week number of each week within the year.
	 * @param weekOfYear whether to show the week numbers
	 * @see #isWeekOfYear
	 * @since 6.5.0
	 */
	public void setWeekOfYear(boolean weekOfYear) {
		if (_weekOfYear != weekOfYear) {
			_weekOfYear = weekOfYear;
			smartUpdate("weekOfYear", _weekOfYear);
		}
	}

	/**
	 * Returns whether to show the week number of each week within the year.
	 * The week numbers are rendered by ZK EE only; in ZK CE this setting has
	 * no visible effect.
	 * <p>Default: false
	 * @return whether the week numbers are shown
	 * @since 6.5.0
	 */
	public boolean isWeekOfYear() {
		return _weekOfYear;
	}

	/** Returns the value that is assigned to this component, never null.
	 * <p>Default: the start of today in the default time zone of the JVM.
	 * @return the assigned date, never null
	 */
	public Date getValue() {
		return Date.from(_value.toInstant());
	}

	/** Assigns a value to this component, keeping the zone of the current value.
	 * A value different from the current one is sent to the client.
	 * The constraint is not checked.
	 * @param value the date to assign, or null for the start of today in the
	 * default time zone of the JVM
	 * @see #getValue
	 */
	public void setValue(Date value) {
		setValueInZonedDateTime(value == null ? null : ZonedDateTime.ofInstant(value.toInstant(), _value.getZone()));
	}

	/**
	 * Returns the value (in ZonedDateTime) that is assigned to this component, never null.
	 * @return the assigned date and time with its zone, never null
	 * @since 9.0.0
	 */
	public ZonedDateTime getValueInZonedDateTime() {
		return _value;
	}

	/**
	 * Assigns a value (in ZonedDateTime) to this component; its zone is used
	 * for the values set later. A value different from the current one is sent
	 * to the client. The constraint is not checked.
	 * @param value the date to assign, or null for the start of today in the
	 * default time zone of the JVM
	 * @see #getValueInZonedDateTime
	 * @since 9.0.0
	 */
	public void setValueInZonedDateTime(ZonedDateTime value) {
		if (value == null)
			value = ZonedDateTime.now().truncatedTo(ChronoUnit.DAYS);
		if (!value.equals(_value)) {
			_value = value;
			smartUpdate("value", getValue());
		}
	}

	/**
	 * Returns the value (in LocalDateTime) that is assigned to this component, never null.
	 * @return the assigned date and time in the zone of the value, never null
	 * @since 9.0.0
	 */
	public LocalDateTime getValueInLocalDateTime() {
		return getValueInZonedDateTime().toLocalDateTime();
	}

	/**
	 * Assigns a value (in LocalDateTime) to this component, in the zone of the
	 * current value.
	 * @param value the date to assign, or null for the start of today in the
	 * default time zone of the JVM
	 * @see #getValueInLocalDateTime
	 * @since 9.0.0
	 */
	public void setValueInLocalDateTime(LocalDateTime value) {
		setValueInZonedDateTime(value == null ? null : value.atZone(_value.getZone()));
	}

	/**
	 * Returns the value (in LocalDate) that is assigned to this component, never null.
	 * @return the date part of the value, in its zone, never null
	 * @since 9.0.0
	 */
	public LocalDate getValueInLocalDate() {
		return getValueInZonedDateTime().toLocalDate();
	}

	/**
	 * Assigns the start of a date to this component, in the zone of the
	 * current value.
	 * @param value the date to assign, or null for the start of today in the
	 * default time zone of the JVM
	 * @see #getValueInLocalDate
	 * @since 9.0.0
	 */
	public void setValueInLocalDate(LocalDate value) {
		setValueInZonedDateTime(value == null ? null : value.atStartOfDay(_value.getZone()));
	}

	/**
	 * Returns the value (in LocalTime) that is assigned to this component, never null.
	 * @return the time part of the value, in its zone, never null
	 * @since 9.0.0
	 */
	public LocalTime getValueInLocalTime() {
		return getValueInZonedDateTime().toLocalTime();
	}

	/**
	 * Not supported: a time alone has no date to show.
	 * @param value ignored, since the method always throws
	 * @exception UnsupportedOperationException always
	 * @since 9.0.0
	 */
	public void setValueInLocalTime(LocalTime value) throws WrongValueException {
		throw new UnsupportedOperationException("need date");
	}

	private DateFormat getDateFormat() {
		final DateFormat df = new SimpleDateFormat("yyyy/MM/dd", Locales.getCurrent());
		df.setTimeZone(TimeZones.getCurrent());
		return df;
	}

	/** Returns the name of this component.
	 * <p>Default: null.
	 * <p>The name is used only to work with "legacy" Web application that
	 * handles user's request by servlets.
	 * It works only with HTTP/HTML-based browsers. It doesn't work
	 * with other kind of clients.
	 * <p>Don't use this method if your application is purely based
	 * on ZK's event-driven model.
	 * @return the name, or null if not set
	 * @since 3.0.0
	 */
	public String getName() {
		return _name;
	}

	/** Sets the name of this component.
	 * <p>The name is used only to work with "legacy" Web application that
	 * handles user's request by servlets.
	 * It works only with HTTP/HTML-based browsers. It doesn't work
	 * with other kind of clients.
	 * <p>Don't use this method if your application is purely based
	 * on ZK's event-driven model.
	 *
	 * @param name the name of this component.
	 * @since 3.0.0
	 */
	public void setName(String name) {
		if (name != null && name.length() == 0)
			name = null;
		if (!Objects.equals(_name, name)) {
			_name = name;
			smartUpdate("name", _name);
		}
	}

	/**
	 * Returns whether to show a link that jumps to today in the day view.
	 * <p>Default: false
	 * @since 8.0.0
	 * @return boolean
	 */
	public boolean getShowTodayLink() {
		return _showTodayLink;
	}

	/**
	 * Sets whether to show a link that jumps to today in the day view.
	 * @param showTodayLink whether to show the link
	 * @see #getShowTodayLink
	 * @since 8.0.0
	 */
	public void setShowTodayLink(boolean showTodayLink) {
		if (_showTodayLink != showTodayLink) {
			_showTodayLink = showTodayLink;
			smartUpdate("showTodayLink", _showTodayLink);
		}
	}

	/**
	 * Returns the label of the link that jumps to today in the day view.
	 * <p>Default: "Today", localized for the current locale when this calendar
	 * is created
	 * @since 8.0.4
	 * @return String
	 */
	public String getTodayLinkLabel() {
		return _todayLinkLabel;
	}

	/**
	 * Sets the label of the link that jumps to today in the day view.
	 * @param todayLinkLabel today link label
	 * @see #getTodayLinkLabel
	 * @since 8.0.4
	 */
	public void setTodayLinkLabel(String todayLinkLabel) {
		if (!Objects.equals(_todayLinkLabel, todayLinkLabel)) {
			_todayLinkLabel = todayLinkLabel;
			smartUpdate("todayLinkLabel", todayLinkLabel);
		}
	}
	
	/**
	 * Sets the constraint from a constraint string by creating a
	 * {@link SimpleDateConstraint}, such as {@code "between 20071012 and 20071223"},
	 * {@code "before 20080103"} or {@code "no past"}.
	 * The client uses it to stop the user from picking a date out of the
	 * range; the server does not validate the value with it.
	 * @param constr a list of constraints separated by comma; null is ignored
	 * and keeps the current constraint
	 * @exception org.zkoss.zk.ui.UiException if a bound after {@code before},
	 * {@code after}, {@code between} or {@code and} is a number not of eight digits
	 */
	public void setConstraint(String constr) {
		if (constr != null) {
			setConstraint(new SimpleDateConstraint(constr));
		}
	}
	
	/**
	 * Sets the constraint and sends its client constraint to the client.
	 * For a constraint created from a string, the client uses that string to stop
	 * the user from picking a date out of the range; a constraint built from flags
	 * or {@code Date} bounds has no effect: the client applies only a string
	 * constraint, and the server never validates the value.
	 * <p>Passing null while a constraint is set currently throws
	 * NullPointerException, so a set constraint cannot be removed on the client
	 * with this method.
	 * @param constr the constraint, which must be a {@link SimpleDateConstraint}
	 * @exception ClassCastException if {@code constr} is not a
	 * {@link SimpleDateConstraint}
	 */
	public void setConstraint(Constraint constr) {
		if (!Objects.equals(_constraint, constr)) {
			_constraint = (SimpleDateConstraint) constr;
			smartUpdate("constraint", new JavaScriptValue(_constraint.getClientConstraint()));
		}
	}
	
	public Constraint getConstraint() {
		return _constraint;
	}

	public String getZclass() {
		return _zclass == null ? "z-calendar" : _zclass;
	}

	/** Processes an AU request.
	 *
	 * <p>Default: in addition to what are handled by {@link XulElement#service},
	 * it also handles onChange: it updates the value and posts an
	 * {@link InputEvent} whose value is the new date formatted as
	 * {@code yyyy/MM/dd}, unless the date did not change.
	 * @since 5.0.0
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_CHANGE)) {
			final Map<String, Object> data = request.getData();
			final Date value = (Date) data.get("value");
			final ZonedDateTime zonedValue = ZonedDateTime.ofInstant(value.toInstant(), _value.getZone());
			if (Objects.equals(_value, zonedValue))
				return;

			_value = zonedValue;
			final InputEvent evt = new InputEvent(cmd, this, getDateFormat().format(value), value,
					AuRequests.getBoolean(data, "bySelectBack"), AuRequests.getInt(data, "start", 0));
			Events.postEvent(evt);
		} else {
			super.service(request, everError);
		}
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		if (_name != null)
			render(renderer, "name", _name);
		render(renderer, "defaultTzone", _defaultTzone.getID());
		render(renderer, "weekOfYear", _weekOfYear);
		render(renderer, "value", getValue());
		render(renderer, "showTodayLink", _showTodayLink);
		render(renderer, "todayLinkLabel", _todayLinkLabel);
		if (_constraint != null) {
			render(renderer, "constraint", new JavaScriptValue(_constraint.getClientConstraint()));
		}
	}
}
