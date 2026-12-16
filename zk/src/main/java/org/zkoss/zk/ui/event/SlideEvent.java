/* SlideEvent.java

	Purpose:

	Description:

	History:
		Wed Apr 19 17:00:03     2016, Created by wenninghsu

Copyright (C) 2016 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import java.util.Map;

import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.au.AuRequests;
import org.zkoss.zk.ui.Component;

/**
 * Represents an event caused by the user sliding a collapsed component,
 * such as a layout region, out (down) or back in (up) at the client.
 *
 * <p>Note: with a layout region ({@link org.zkoss.zul.LayoutRegion}), when the user clicks
 * outside the slid-out region on an element that listens to onClick,
 * the order of the onClick and onSlide events is not guaranteed.
 *
 * @author wenninghsu
 * @since 8.0.2
 */
public class SlideEvent extends Event {

    private final boolean _slide;

    /** Converts an AU request to a slide event.
     * @param request the AU request sent from the client
     * @return the slide event converted from the request
     */
    public static final SlideEvent getSlideEvent(AuRequest request) {
        final Map<String, Object> data = request.getData();
        return new SlideEvent(request.getCommand(), request.getComponent(), AuRequests.getBoolean(data, "slide"));
    }

    /** Constructs a slide event.
     * @param name the event name, usually {@link Events#ON_SLIDE}
     * @param target the component that slides
     * @param slide whether the component is slid out
     */
    public SlideEvent(String name, Component target, boolean slide) {
        super(name, target);
        _slide = slide;
    }

    /** Returns whether the component is slid out (true) or slid back in (false).
     * @return true if the component is slid out, false if slid back in
     */
    public boolean isSlide() {
        return _slide;
    }

}
