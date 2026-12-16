/* LabelImageElement.java

	Purpose:

	Description:

	History:
		Tue Jul 12 12:09:00     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.impl;

import java.awt.image.RenderedImage;
import java.util.HashMap;

import org.zkoss.image.Image;
import org.zkoss.image.Images;
import org.zkoss.lang.Objects;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.ext.render.DynamicMedia;
import org.zkoss.zk.ui.sys.ObjectPropertyAccess;
import org.zkoss.zk.ui.sys.PropertyAccess;
import org.zkoss.zk.ui.sys.StringPropertyAccess;

/**
 * A skeletal implementation of a component that shows a label ({@link #getLabel}),
 * an image ({@link #getImage}), a hover image ({@link #getHoverImage}) and
 * font icons ({@link #getIconSclass}), such as {@link org.zkoss.zul.Button}.
 *
 * <p>Since 6.0.0, the image can be preloaded: set the custom attribute
 * {@code org.zkoss.zul.image.preload} to true on the component, or on an
 * ancestor to cover all its descendants:
 *
 * <pre>{@code
 * <window>
 *     <custom-attributes org.zkoss.zul.image.preload="true"/>
 *     <button image="/img/add.png"/>
 * </window>
 * }</pre>
 *
 * <p>Since 6.5.2, it can also be turned on for the whole application with a
 * library property in {@code zk.xml}:
 *
 * <pre>{@code
 * <library-property>
 *     <name>org.zkoss.zul.image.preload</name>
 *     <value>true</value>
 * </library-property>
 * }</pre>
 *
 * @author tomyeh
 */
public abstract class LabelImageElement extends LabelElement {
	private AuxInfo _auxinf;

	/**
	 * Constructs a component with no label and no image.
	 */
	protected LabelImageElement() {
	}

	/** Constructs a component with the given label and image.
	 * @param label the label; see {@link #setLabel}
	 * @param image the URI of the image; see {@link #setImage}
	 * @since 5.0.0
	 */
	protected LabelImageElement(String label, String image) {
		setLabel(label);
		setImage(image);
	}

	/** Constructs a component with the given label.
	 * @param label the label; see {@link #setLabel}
	 * @since 5.0.0
	 */
	protected LabelImageElement(String label) {
		setLabel(label);
	}

	/**
	 * Sets the CSS class of the font icon shown with the label.
	 * @param iconSclass the CSS class of the icon, such as {@code z-icon-home};
	 * "" is converted to null
	 * @since 7.0.0
	 * @see #getIconSclass
	 */
	public void setIconSclass(String iconSclass) {
		if (iconSclass != null && iconSclass.isEmpty())
			iconSclass = null;
		if (!Objects.equals(_auxinf != null ? _auxinf.iconSclass : null, iconSclass)) {
			initAuxInfo().iconSclass = iconSclass;
			smartUpdate("iconSclass", iconSclass);
		}
	}

	/**
	 * Sets the CSS classes of several font icons shown with the label.
	 * @param iconSclasses the CSS class of each icon
	 * @since 10.0.0
	 * @see #getIconSclasses
	 */
	public void setIconSclasses(String[] iconSclasses) {
		if (!Objects.equals(_auxinf != null ? _auxinf.iconSclasses : null, iconSclasses)) {
			initAuxInfo().iconSclasses = iconSclasses;
			smartUpdate("iconSclasses", iconSclasses);
		}
	}

	/**
	 * Returns the CSS class of the font icon shown with the label.
	 * {@link #getIconSclasses}, if set, takes precedence over it.
	 * <p>Default: null.
	 * @return the CSS class, or null if none
	 * @since 7.0.0
	 * @see #setIconSclass
	 */
	public String getIconSclass() {
		return _auxinf != null && _auxinf.iconSclass instanceof String ? _auxinf.iconSclass : null;
	}

	/**
	 * Returns the CSS classes of the font icons shown with the label.
	 * If set, they take precedence over {@link #getIconSclass}.
	 * <p>When the component shows its icons, a single class is rendered as one {@code <i>}
	 * element, as {@link #getIconSclass} is. Two or more are rendered as one {@code <i>}
	 * element per non-empty class, in array order, inside a single
	 * {@code <span class="z-icon-stack">}.
	 * <p>Default: null.
	 * @return the CSS classes, or null if none
	 * @since 10.0.0
	 * @see #setIconSclasses
	 */
	public String[] getIconSclasses() {
		return _auxinf != null && _auxinf.iconSclasses instanceof String[] ? _auxinf.iconSclasses : null;
	}

	/**
	 * Sets the tooltip (the {@code title}) of the font icon.
	 * @param iconTooltip the tooltip; "" is converted to null
	 * @since 10.0.0
	 * @see #getIconTooltip
	 */
	public void setIconTooltip(String iconTooltip) {
		if (iconTooltip != null && iconTooltip.isEmpty())
			iconTooltip = null;
		if (!Objects.equals(_auxinf != null ? _auxinf.iconTooltips : null, iconTooltip)) {
			initAuxInfo().iconTooltip = iconTooltip;
			smartUpdate("iconTooltip", iconTooltip);
		}
	}

	/**
	 * Sets the tooltips of the font icons; the tooltip at an index belongs to the icon
	 * at the same index of {@link #getIconSclasses}.
	 * @param iconTooltips the tooltip of each icon
	 * @since 10.0.0
	 * @see #getIconTooltips
	 */
	public void setIconTooltips(String[] iconTooltips) {
		if (!Objects.equals(_auxinf != null ? _auxinf.iconTooltips : null, iconTooltips)) {
			initAuxInfo().iconTooltips = iconTooltips;
			smartUpdate("iconTooltips", iconTooltips);
		}
	}

	/**
	 * Returns the tooltip (the {@code title}) of the font icon.
	 * {@link #getIconTooltips}, if set, takes precedence over it.
	 * <p>Default: null.
	 * @return the tooltip, or null if none
	 * @since 10.0.0
	 * @see #setIconTooltip
	 */
	public String getIconTooltip() {
		return _auxinf != null && _auxinf.iconTooltip instanceof String ? _auxinf.iconTooltip : null;
	}

	/**
	 * Returns the tooltips of the font icons, one for each icon of {@link #getIconSclasses}.
	 * If set, they take precedence over {@link #getIconTooltip}.
	 * <p>Default: null.
	 * @return the tooltips, or null if none
	 * @since 10.0.0
	 * @see #setIconTooltips
	 */
	public String[] getIconTooltips() {
		return _auxinf != null && _auxinf.iconTooltips instanceof String[] ? _auxinf.iconTooltips : null;
	}

	/** Returns the URI of the image, or null if there is none or the image is
	 * given by {@link #setImageContent(Image)}.
	 * <p>Default: null.
	 * @return the URI, or null if none or the image content is set
	 * @see #setImage
	 */
	public String getImage() {
		return _auxinf != null && _auxinf.image instanceof String ? (String) _auxinf.image : null;
	}

	/** Sets the URI of the image.
	 * <p>It replaces the content set by {@link #setImageContent}, if any:
	 * whichever of the two is called last wins.
	 * @param src the URI of the image; null or "" hides the image
	 * @see #getImage
	 * @see #setImageContent(Image)
	 * @see #setImageContent(RenderedImage)
	 */
	public void setImage(String src) {
		if (src != null && src.length() == 0)
			src = null;
		if (!Objects.equals(_auxinf != null ? _auxinf.image : null, src)) {
			initAuxInfo().image = src;
			smartUpdate("image", new EncodedImageURL());
		}
	}

	/** Sets the content of the image directly.
	 *
	 * <p>It replaces the URI set by {@link #setImage}, if any:
	 * whichever of the two is called last wins. Setting new content makes the
	 * browser reload the image.
	 * @param image the image to display, or null to hide it
	 * @see #getImageContent
	 * @see #setImage
	 */
	public void setImageContent(Image image) {
		if ((_auxinf != null ? _auxinf.image : null) != image) {
			initAuxInfo().image = image;
			if (image != null)
				_auxinf.imgver++; //enforce browser to reload image
			smartUpdate("image", new EncodedImageURL());
		}
	}

	/** Sets the content of the image directly with a rendered image.
	 * It encodes the rendered image as a PNG image
	 * ({@link org.zkoss.image.Image}) with {@link Images#encode},
	 * and then calls {@link #setImageContent(org.zkoss.image.Image)}.
	 *
	 * <p>For more control, such as another format, the quality or the name,
	 * use {@link Images} directly.
	 *
	 * @param image the image to display
	 * @throws UiException if the image cannot be encoded
	 * @since 3.0.7
	 */
	public void setImageContent(RenderedImage image) {
		try {
			setImageContent(Images.encode("a.png", image));
		} catch (java.io.IOException ex) {
			throw new UiException(ex);
		}
	}

	/** Returns the content of the image
	 * set by {@link #setImageContent(Image)}
	 * or {@link #setImageContent(RenderedImage)}.
	 *
	 * <p>Note: it does not load the image given by {@link #setImage};
	 * it returns null if {@link #setImage} was called last.
	 * <p>Default: null.
	 * @return the image, or null if none or the URI is set
	 * @see #setImageContent(Image)
	 */
	public Image getImageContent() {
		return _auxinf != null && _auxinf.image instanceof Image ? (Image) _auxinf.image : null;
	}

	/** Returns the URI of the hover image, which is shown while the mouse is over
	 * this component, or null if there is none or it is given by
	 * {@link #setHoverImageContent(Image)}.
	 * <p>Default: null.
	 * @return the URI, or null if none or the image content is set
	 * @since 3.5.0
	 * @see #setHoverImage
	 */
	public String getHoverImage() {
		return _auxinf != null && _auxinf.hoverimg instanceof String ? (String) _auxinf.hoverimg : null;
	}

	/** Sets the URI of the hover image, which is shown while the mouse is over this component.
	 * <p>It replaces the content set by {@link #setHoverImageContent}, if any:
	 * whichever of the two is called last wins.
	 * @param src the URI of the hover image; "" is converted to null
	 * @since 3.5.0
	 * @see #getHoverImage
	 */
	public void setHoverImage(String src) {
		if (src != null && src.length() == 0)
			src = null;
		if (!Objects.equals(_auxinf != null ? _auxinf.hoverimg : null, src)) {
			initAuxInfo().hoverimg = src;
			smartUpdate("hoverImage", new EncodedHoverURL());
		}
	}

	/** Returns the content of the hover image
	 * set by {@link #setHoverImageContent(Image)}
	 * or {@link #setHoverImageContent(RenderedImage)}.
	 *
	 * <p>Note: it does not load the image given by {@link #setHoverImage};
	 * it returns null if {@link #setHoverImage} was called last.
	 * <p>Default: null.
	 * @return the image, or null if none or the URI is set
	 * @since 5.0.8
	 * @see #setHoverImageContent(Image)
	 */
	public Image getHoverImageContent() {
		return _auxinf != null && _auxinf.hoverimg instanceof Image ? (Image) _auxinf.hoverimg : null;
	}

	/** Sets the content of the hover image directly.
	 * The hover image is shown while the mouse is over this component.
	 *
	 * <p>It replaces the URI set by {@link #setHoverImage}, if any:
	 * whichever of the two is called last wins. Setting new content makes the
	 * browser reload the image.
	 * @param image the image to display, or null for none
	 * @since 3.5.0
	 * @see #getHoverImageContent
	 */
	public void setHoverImageContent(Image image) {
		if ((_auxinf != null ? _auxinf.hoverimg : null) != image) {
			initAuxInfo().hoverimg = image;
			if (image != null)
				_auxinf.hoverimgver++; //enforce browser to reload image
			smartUpdate("hoverImage", new EncodedHoverURL());
		}
	}

	/** Sets the content of the hover image directly with a rendered image.
	 * The hover image is shown while the mouse is over this component.
	 *
	 * <p>It encodes the rendered image as a PNG image
	 * ({@link org.zkoss.image.Image}) with {@link Images#encode},
	 * and then calls {@link #setHoverImageContent(org.zkoss.image.Image)}.
	 *
	 * <p>For more control, such as another format, the quality or the name,
	 * use {@link Images} directly.
	 * @param image the image to display
	 * @throws UiException if the image cannot be encoded
	 * @since 3.5.0
	 */
	public void setHoverImageContent(RenderedImage image) {
		try {
			setHoverImageContent(Images.encode("hover.png", image));
		} catch (java.io.IOException ex) {
			throw new UiException(ex);
		}
	}

	/** Returns whether an image is assigned, that is, whether {@link #setImage} or
	 * {@link #setImageContent(org.zkoss.image.Image)} was called last with a non-null value.
	 * @return true if an image is assigned
	 */
	public boolean isImageAssigned() {
		return _auxinf != null && _auxinf.image != null;
	}

	/** Returns the encoded URL for the image ({@link #getImage}
	 * or {@link #getImageContent}), or null if no image.
	 * <p>Used only for component development; not by application developers.
	 * <p>Note: this method can be invoked only if execution is not null.
	 */
	private String getEncodedImageURL() {
		if (_auxinf != null && _auxinf.image instanceof Image) {
			final Image image = (Image) _auxinf.image;
			return Utils.getDynamicMediaURI(this, //already encoded
					_auxinf.imgver, "c/" + image.getName(), image.getFormat());
		}

		final Desktop dt = getDesktop();
		return dt != null && _auxinf != null && _auxinf.image != null
				? dt.getExecution().encodeURL((String) _auxinf.image) : null;
	}

	/** Returns the encoded URL for the hover image or null if not
	 * available.
	 */
	private String getEncodedHoverURL() {
		if (_auxinf != null && _auxinf.hoverimg instanceof Image) {
			final Image image = (Image) _auxinf.hoverimg;
			return Utils.getDynamicMediaURI(this, _auxinf.hoverimgver, "h/" + image.getName(), image.getFormat());
		}

		final Desktop dt = getDesktop();
		return dt != null && _auxinf != null && _auxinf.hoverimg != null
				? dt.getExecution().encodeURL((String) _auxinf.hoverimg) : null;
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		//ZK-1638: preload image can also be defined in zk.xml by library property
		render(renderer, "_preloadImage", Utils.testAttribute(this, "org.zkoss.zul.image.preload", false, true));
		render(renderer, "image", getEncodedImageURL());
		render(renderer, "hoverImage", getEncodedHoverURL());
		render(renderer, "iconSclass", getIconSclass());
		render(renderer, "iconTooltip", getIconTooltip());
		render(renderer, "iconSclasses", getIconSclasses());
		render(renderer, "iconTooltips", getIconTooltips());
	}

	public Object getExtraCtrl() {
		return new ExtraCtrl();
	}

	/** A utility class to implement {@link #getExtraCtrl}.
	 * It is used only by component developers.
	 */
	protected class ExtraCtrl extends LabelElement.ExtraCtrl implements DynamicMedia {
		public Media getMedia(String pathInfo) {
			if (pathInfo != null) {
				int j = pathInfo.indexOf('/', 1);
				if (j >= 0) {
					int k = pathInfo.indexOf('/', ++j);
					if (k == j + 1 && pathInfo.charAt(j) == 'h')
						return getHoverImageContent();
				}
			}
			return getImageContent();
		}
	}

	private class EncodedImageURL implements org.zkoss.zk.au.DeferredValue {
		public Object getValue() {
			return getEncodedImageURL();
		}
	}

	private class EncodedHoverURL implements org.zkoss.zk.au.DeferredValue {
		public Object getValue() {
			return getEncodedHoverURL();
		}
	}

	private static HashMap<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(5);

	static {
		_properties.put("iconSclass", new StringPropertyAccess() {
			public void setValue(Component cmp, String iconSclass) {
				((LabelImageElement) cmp).setIconSclass(iconSclass);
			}

			public String getValue(Component cmp) {
				return ((LabelImageElement) cmp).getIconSclass();
			}
		});
		_properties.put("iconSclasses", new ObjectPropertyAccess() {
			public void setValue(Component cmp, Object iconSclasses) {
				((LabelImageElement) cmp).setIconSclasses((String[]) iconSclasses);
			}

			public Object getValue(Component cmp) {
				return ((LabelImageElement) cmp).getIconSclasses();
			}
		});
		_properties.put("iconTooltip", new StringPropertyAccess() {
			public void setValue(Component cmp, String iconTooltip) {
				((LabelImageElement) cmp).setIconTooltip(iconTooltip);
			}

			public String getValue(Component cmp) {
				return ((LabelImageElement) cmp).getIconTooltip();
			}
		});
		_properties.put("iconTooltips", new ObjectPropertyAccess() {
			public void setValue(Component cmp, Object iconTooltip) {
				((LabelImageElement) cmp).setIconTooltips((String[]) iconTooltip);
			}

			public Object getValue(Component cmp) {
				return ((LabelImageElement) cmp).getIconTooltips();
			}
		});
		_properties.put("image", new StringPropertyAccess() {
			public void setValue(Component cmp, String image) {
				((LabelImageElement) cmp).setImage(image);
			}

			public String getValue(Component cmp) {
				return ((LabelImageElement) cmp).getImage();
			}
		});
		_properties.put("imageContent", new ObjectPropertyAccess() {
			public void setValue(Component cmp, Object image) {
				if (image instanceof Image)
					((LabelImageElement) cmp).setImageContent((Image) image);
				else if (image instanceof RenderedImage)
					((LabelImageElement) cmp).setImageContent((RenderedImage) image);
			}

			public Class getType() {
				return Image.class;
			}

			public Image getValue(Component cmp) {
				return ((LabelImageElement) cmp).getImageContent();
			}
		});
		_properties.put("hoverImage", new StringPropertyAccess() {
			public void setValue(Component cmp, String hoverImage) {
				((LabelImageElement) cmp).setHoverImage(hoverImage);
			}

			public String getValue(Component cmp) {
				return ((LabelImageElement) cmp).getHoverImage();
			}
		});
		_properties.put("hoverImageContent", new ObjectPropertyAccess() {
			public void setValue(Component cmp, Object image) {
				if (image instanceof Image)
					((LabelImageElement) cmp).setHoverImageContent((Image) image);
				else if (image instanceof RenderedImage)
					((LabelImageElement) cmp).setHoverImageContent((RenderedImage) image);
			}

			public Class getType() {
				return Image.class;
			}

			public Image getValue(Component cmp) {
				return ((LabelImageElement) cmp).getHoverImageContent();
			}
		});
	}

	public PropertyAccess getPropertyAccess(String prop) {
		PropertyAccess pa = _properties.get(prop);
		if (pa != null)
			return pa;
		return super.getPropertyAccess(prop);
	}

	public Object clone() {
		final LabelImageElement clone = (LabelImageElement) super.clone();
		if (_auxinf != null)
			clone._auxinf = (AuxInfo) _auxinf.clone();
		return clone;
	}

	private AuxInfo initAuxInfo() {
		if (_auxinf == null)
			_auxinf = new AuxInfo();
		return _auxinf;
	}

	/** Merge multiple members to minimize the memory use.
	 * @since 5.0.8
	 */
	private static class AuxInfo implements java.io.Serializable, Cloneable {
		/** The image; either String or Image. */
		private Object image;
		/** The hover image; either String or Image. */
		private Object hoverimg;
		private byte imgver;
		private byte hoverimgver;

		private String iconSclass;

		private String[] iconSclasses;

		private String iconTooltip;

		private String[] iconTooltips;

		public Object clone() {
			try {
				return super.clone();
			} catch (CloneNotSupportedException e) {
				throw new InternalError();
			}
		}
	}
}