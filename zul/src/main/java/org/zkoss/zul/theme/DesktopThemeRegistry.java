/* DesktopThemeRegistry.java

	Purpose:
		
	Description:
		
	History:
		Mar 14, 2013 05:25:00 PM, Created by neillee

Copyright (C) 2013 Potix Corporation. All Rights Reserved.

*/
package org.zkoss.zul.theme;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import org.zkoss.web.theme.StandardTheme;
import org.zkoss.web.theme.Theme;
import org.zkoss.web.theme.ThemeRegistry;

/**
 * A standard implementation of ThemeRegistry, used in ZK CE/PE
 * Used to keep track of a list of available desktop themes to apply
 * 
 * @author neillee
 * @since 6.5.2
 */
public class DesktopThemeRegistry implements ThemeRegistry {

	private Map<String, Theme> _registry = new HashMap<String, Theme>();

	/**
	 * Initializes the registry with the default theme (Marble).
	 * 
	 * @since 6.5.2
	 */
	public DesktopThemeRegistry() {
		register(new StandardTheme());
	}

	/**
	 * Registers a desktop theme. A theme registered with the same name is replaced.
	 * 
	 * @param theme an instance of StandardTheme
	 * @return always true
	 */
	public boolean register(Theme theme) {
		_registry.put(theme.getName(), theme);
		return true;
	}

	/**
	 * Removes the theme of the same name from the available desktop themes
	 * @param theme the theme to be removed
	 * @return true if the theme is removed; false if no theme has that name
	 */
	public boolean deregister(Theme theme) {
		return (_registry.remove(theme.getName()) != null);
	}

	/**
	 * Returns the currently registered desktop themes, in no particular order
	 * @return a new array of the currently registered desktop themes
	 */
	public Theme[] getThemes() {
		Collection<Theme> themes = _registry.values();
		return themes.toArray(new Theme[themes.size()]);
	}

	/**
	 * Checks if a desktop theme with the given name is available to use
	 * @param themeName theme name
	 * @return true if theme is found; false otherwise
	 */
	public boolean hasTheme(String themeName) {
		return _registry.containsKey(themeName);
	}

	/**
	 * Returns the desktop theme with the given name
	 * @param themeName theme name
	 * @return an instance of Theme with the given name 
	 * or null if the registry does not have a theme that goes by that name
	 */
	public Theme getTheme(String themeName) {
		return _registry.get(themeName);
	}

}
