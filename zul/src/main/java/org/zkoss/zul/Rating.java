/* Rating.java

	Purpose:

	Description:

	History:
		Thu Jul 12 10:24:21 CST 2018, Created by wenninghsu

Copyright (C) 2018 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zul;

import java.util.HashMap;
import java.util.Map;

import org.zkoss.lang.Objects;
import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.HtmlBasedComponent;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.ext.Disable;
import org.zkoss.zk.ui.ext.Readonly;
import org.zkoss.zk.ui.sys.BooleanPropertyAccess;
import org.zkoss.zk.ui.sys.IntegerPropertyAccess;
import org.zkoss.zk.ui.sys.PropertyAccess;
import org.zkoss.zk.ui.sys.StringPropertyAccess;

/**
 * An input that lets the user rate by clicking one of a row of icons, stars by
 * default. The rating ({@link #getRating}) is the number of highlighted icons,
 * from 0 to {@link #getMax}.
 *
 * <pre>{@code
 * <rating max="10" rating="7" cancelable="false"/>
 * }</pre>
 *
 * <p>Events: onChange, sent when the user changes the rating; {@link #getRating}
 * holds the new rating when the event is processed. While the rating is disabled
 * or read-only, the user cannot change it.
 *
 * <p>Default {@link #getZclass}: null, in which case the browser uses "z-rating".
 *
 * @author wenninghsu
 * @since 8.6.0
 */
public class Rating extends HtmlBasedComponent implements Disable, Readonly {

	static {
		addClientEvent(Rating.class, Events.ON_CHANGE, CE_IMPORTANT | CE_REPEAT_IGNORE);
	}

	private String _orient = "horizontal";

	private int _rating = 0;

	private boolean _cancelable = true;

	private int _max = 5;

	private boolean _disabled = false;

	private boolean _readonly = false;

	private String _iconSclass = "z-icon-star";

	/**
	 * Returns the CSS class of the icons, such as "z-icon-heart" for another icon
	 * of the icon font.
	 *
	 * <p>Default: "z-icon-star".
	 * @return the CSS class of the icons
	 */
	public String getIconSclass() {
		return _iconSclass;
	}

	/**
	 * Sets the CSS class of the icons.
	 * @param iconSclass the CSS class of the icons; null shows the default star
	 * icon
	 * @see #getIconSclass
	 */
	public void setIconSclass(String iconSclass) {
		if (!Objects.equals(_iconSclass, iconSclass)) {
			_iconSclass = iconSclass;
			smartUpdate("iconSclass", _iconSclass);
		}
	}

	/**
	 * Returns how the icons are arranged: "horizontal", in a row filled from the
	 * left, or "vertical", in a column filled from the bottom.
	 *
	 * <p>Default: "horizontal".
	 * @return the orientation of the icons
	 */
	public String getOrient() {
		return _orient;
	}

	/**
	 * Sets how the icons are arranged. The value is not checked: any value other
	 * than "horizontal", null included, is stored as given but rendered as
	 * "vertical". A change redraws the whole component.
	 * @param orient "horizontal" or "vertical"
	 * @see #getOrient
	 */
	public void setOrient(String orient) {
		if (!Objects.equals(_orient, orient)) {
			_orient = orient;
			invalidate();
		}
	}

	/**
	 * Returns the rating: the number of highlighted icons, from 0 (no rating) to
	 * {@link #getMax}.
	 *
	 * <p>Default: 0.
	 * @return the rating, from 0 to the maximal rating
	 */
	public int getRating() {
		return _rating;
	}

	/**
	 * Sets the rating. No onChange event is sent. Until the component is first
	 * rendered, the value is not checked here, so the order of the rating and
	 * max attributes does not matter; rendering then throws {@link UiException}
	 * if it is greater than {@link #getMax}.
	 * @param rating the rating, from 0 to {@link #getMax}
	 * @throws UiException if the component has been rendered and rating is
	 * negative or greater than {@link #getMax}
	 * @see #getRating
	 */
	public void setRating(int rating) {
		if (isInitialized() && (rating > _max || rating < 0)) {
			throw new UiException("Out of bound: " + rating + " while max is " + _max);
		}
		if (_rating != rating) {
			_rating = rating;
			smartUpdate("rating", _rating);
		}
	}

	/**
	 * Returns whether the user can clear the rating by clicking the icon of the
	 * current rating again, which sets the rating to 0.
	 *
	 * <p>Default: true.
	 * @return whether clicking the current rating clears it
	 */
	public boolean isCancelable() {
		return _cancelable;
	}

	/**
	 * Sets whether the user can clear the rating by clicking the icon of the
	 * current rating again.
	 * @param cancelable whether the rating can be cleared
	 * @see #isCancelable
	 */
	public void setCancelable(boolean cancelable) {
		if (_cancelable != cancelable) {
			_cancelable = cancelable;
			smartUpdate("_cancelable", _cancelable);
		}
	}

	/**
	 * Returns the maximal rating, which is also the number of icons.
	 *
	 * <p>Default: 5.
	 * @return the maximal rating
	 */
	public int getMax() {
		return _max;
	}

	/**
	 * Sets the maximal rating, which is also the number of icons. A change
	 * redraws the whole component.
	 * @param max the maximal rating, greater than 0
	 * @throws UiException if max is not positive, or if the component has been
	 * rendered and max is less than {@link #getRating}
	 * @see #getMax
	 */
	public void setMax(int max) {
		if (max <= 0)
			throw new UiException("max should be > 0");
		if (isInitialized() && max < _rating) {
			throw new UiException("max should be larger than rating");
		}
		if (_max != max) {
			_max = max;
			invalidate();
		}
	}

	/**
	 * Returns whether this component is disabled, so the user cannot change the
	 * rating.
	 *
	 * <p>Default: false.
	 */
	public boolean isDisabled() {
		return _disabled;
	}

	/**
	 * Sets whether this component is disabled, so the user cannot change the
	 * rating.
	 * @param disabled whether to disable the component
	 * @see #isDisabled
	 */
	public void setDisabled(boolean disabled) {
		if (_disabled != disabled) {
			_disabled = disabled;
			smartUpdate("disabled", _disabled);
		}
	}

	/**
	 * Returns whether this component is read-only, so the user cannot change the
	 * rating. Unlike {@link #isDisabled}, it is not shown as disabled.
	 *
	 * <p>Default: false.
	 */
	public boolean isReadonly() {
		return _readonly;
	}

	/**
	 * Sets whether this component is read-only, so the user cannot change the
	 * rating.
	 * @param readonly whether to make the component read-only
	 * @see #isReadonly
	 */
	public void setReadonly(boolean readonly) {
		if (_readonly != readonly) {
			_readonly = readonly;
			smartUpdate("readonly", _readonly);
		}
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer)
			throws java.io.IOException {
		super.renderProperties(renderer);

		if (_max <= 0)
			throw new UiException("max should be > 0");
		if (_rating > _max) {
			throw new UiException("Out of bound: " + _rating + " while max is" + _max);
		}
		if (_rating != 0) {
			render(renderer, "rating", _rating);
		}
		if (_max != 5) {
			render(renderer, "_max", _max);
		}
		if (_disabled) {
			renderer.render("disabled", true);
		}
		if (_readonly) {
			renderer.render("readonly", true);
		}
		if (!_cancelable) {
			renderer.render("_cancelable", false);
		}
		if (!"horizontal".equals(_orient)) {
			render(renderer, "_orient", "vertical");
		}
		if (!"z-icon-star".equals(_iconSclass)) {
			render(renderer, "iconSclass", _iconSclass);
		}

	}

	private static HashMap<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(3);

	static {
		_properties.put("_max", new IntegerPropertyAccess() {
			public void setValue(Component cmp, Integer max) {
				((Rating) cmp)._max = max;
			}

			public Integer getValue(Component cmp) {
				return ((Rating) cmp)._max;
			}
		});
		_properties.put("_cancelable", new BooleanPropertyAccess() {
			public void setValue(Component cmp, Boolean cancelable) {
				((Rating) cmp)._cancelable = cancelable;
			}

			public Boolean getValue(Component cmp) {
				return ((Rating) cmp)._cancelable;
			}
		});
		_properties.put("_orient", new StringPropertyAccess() {
			public void setValue(Component cmp, String orient) {
				((Rating) cmp)._orient = orient;
			}

			public String getValue(Component cmp) {
				return ((Rating) cmp)._orient;
			}
		});
	}

	public PropertyAccess getPropertyAccess(String prop) {
		PropertyAccess pa = _properties.get(prop);
		if (pa != null)
			return pa;
		return super.getPropertyAccess(prop);
	}

	/**
	 * Processes an AU request. In addition to what
	 * {@link HtmlBasedComponent#service} handles, it handles onChange: it updates
	 * {@link #getRating} from the request and posts the onChange event.
	 */
	public void service(AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		final Map data = request.getData();

		if (cmd.equals(Events.ON_CHANGE)) {
			disableClientUpdate(true);
			try {
				setRating((Integer) data.get("rating"));
			} finally {
				disableClientUpdate(false);
				Events.postEvent(Event.getEvent(request));
			}
		} else
			super.service(request, everError);
	}

}
