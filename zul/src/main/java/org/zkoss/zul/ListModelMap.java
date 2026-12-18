/* ListModelMap.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Fri Dec 01 11:15:23     2006, Created by Henri Chen
}}IS_NOTE

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.event.ListDataEvent;
import org.zkoss.zul.ext.Sortable;

/**
 * A {@link ListModel} that is also a {@link Map}; its elements are the
 * entries ({@link Map.Entry}) of the map. Putting or removing entries through
 * this model, or through its {@link #keySet} and {@link #entrySet} views or
 * the iterator of its {@link #values} view (see there for its limits), fires
 * {@link ListDataEvent}s, so the components that
 * use it, such as {@link Listbox} and {@link Grid}, update themselves. The
 * index of an entry is its position in the iteration order of the inner map,
 * so {@link #getElementAt} and {@link #indexOf} take linear time.
 * <pre>{@code
 * ListModelMap<String, Integer> model = new ListModelMap<>();
 * model.put("apple", 3);
 * listbox.setModel(model);
 * listbox.setItemRenderer((Listitem item, Map.Entry<String, Integer> entry,
 *         int index) ->
 *     item.setLabel(entry.getKey() + ": " + entry.getValue()));
 * }</pre>
 *
 * <p>The constructors that copy create a {@link LinkedHashMap}, which keeps
 * the insertion order. With an inner map of another kind, given with
 * {@code live} true, the events are coarser: a {@link SortedMap} gets the
 * same events at the entry's sorted position, except for {@link #putAll},
 * which fires a {@link ListDataEvent#CONTENTS_CHANGED} event with both
 * indexes -1, while any other map fires that event for each addition or
 * removal, except {@link #clear}, which fires a
 * {@link ListDataEvent#INTERVAL_REMOVED} event for all entries, so the
 * components render all entries again. Replacing the value of an existing key
 * fires a {@link ListDataEvent#CONTENTS_CHANGED} event at its index for any
 * map.
 *
 * <p>It keeps the selection of entries
 * ({@link org.zkoss.zul.ext.Selectable}). Changing the map returned by
 * {@link #getInnerMap} fires no event.
 *
 * @author Henri Chen
 * @see ListModel
 * @see ListModelList
 * @see ListModelSet
 */
public class ListModelMap<K, V> extends AbstractListModel<Map.Entry<K, V>>
		implements Sortable<Map.Entry<K, V>>, Map<K, V>, java.io.Serializable {
	private static final long serialVersionUID = 20120206122736L;

	/** The map that holds the entries; see {@link #getInnerMap}. */
	protected Map<K, V> _map;

	private Comparator<Map.Entry<K, V>> _sorting;

	private boolean _sortDir;

	/**
	 * Creates a model on top of the given map, or of a copy of it.
	 *
	 * @param map the entries
	 * @param live true to use {@code map} directly, so changes through this
	 * model change it; false to copy it into a {@link LinkedHashMap}. With
	 * {@code live} true, change the entries through this model only:
	 * changing {@code map} directly fires no event, so the components that
	 * use the model are not updated.
	 * @throws NullPointerException if {@code live} is false and {@code map}
	 * is null
	 * @since 2.4.0
	 */
	public ListModelMap(Map<K, V> map, boolean live) {
		_map = live ? map : new LinkedHashMap<K, V>(map);
	}

	/**
	 * Creates an empty model backed by a {@link LinkedHashMap}.
	 */
	public ListModelMap() {
		_map = new LinkedHashMap<K, V>();
	}

	/**
	 * Creates a model with a copy of the given map, in its iteration order.
	 * To use a map without copying it, use
	 * {@link #ListModelMap(Map, boolean)} with {@code live} true.
	 * @param map the entries
	 * @throws NullPointerException if {@code map} is null
	 */
	public ListModelMap(Map<? extends K, ? extends V> map) {
		_map = new LinkedHashMap<K, V>(map);
	}

	/**
	 * Creates an empty model backed by a {@link LinkedHashMap} of the given
	 * initial capacity.
	 * @param initialCapacity the initial capacity of the inner map
	 * @throws IllegalArgumentException if {@code initialCapacity} is negative
	 */
	public ListModelMap(int initialCapacity) {
		_map = new LinkedHashMap<K, V>(initialCapacity);
	}

	/**
	 * Creates an empty model backed by a {@link LinkedHashMap} of the given
	 * initial capacity and load factor.
	 * @param initialCapacity the initial capacity of the inner map
	 * @param loadFactor the load factor of the inner map
	 * @throws IllegalArgumentException if {@code initialCapacity} is negative
	 * or {@code loadFactor} is not positive
	 */
	public ListModelMap(int initialCapacity, float loadFactor) {
		_map = new LinkedHashMap<K, V>(initialCapacity, loadFactor);
	}

	/**
	 * Returns the map that holds the entries: the map given with
	 * {@code live} true, or the one this model created. Changing it directly
	 * fires no event, so the components that use this model are not updated.
	 * @return the map that holds the entries
	 */
	public Map<K, V> getInnerMap() {
		return _map;
	}

	public int getSize() {
		return _map.size();
	}

	/**
	 * Returns the entry at the given position in the iteration order of the
	 * inner map. Each call returns a new {@link Map.Entry} that reads the
	 * inner map's entry and equals any entry with the same key and value; its
	 * {@code setValue} writes to the map without firing an event. It walks
	 * the map, so it takes linear time.
	 * @param j the index of the entry
	 * @throws IndexOutOfBoundsException if {@code j} is out of range
	 */
	@SuppressWarnings("unchecked")
	public Map.Entry<K, V> getElementAt(int j) {
		if (j < 0 || j >= _map.size())
			throw new IndexOutOfBoundsException("" + j);

		for (Iterator<Map.Entry<K, V>> it = _map.entrySet().iterator();;) {
			final Map.Entry<K, V> o = it.next();
			if (--j < 0)
				return new Entry0(o);
		}
	}

	private static class Entry0<K, V> implements Map.Entry<K, V>, Serializable {
		private K _key;
		private V _value;
		private transient Map.Entry<K, V> _entry;

		Entry0(Map.Entry<K, V> entry) {
			_entry = entry;
		}

		public K getKey() {
			return _entry != null ? _entry.getKey() : _key;
		}

		public V getValue() {
			return _entry != null ? _entry.getValue() : _value;
		}

		public V setValue(V value) {
			V oldValue = _value;
			if (_entry != null) {
				oldValue = _entry.getValue();
				_entry.setValue(value);
			} else
				_value = value;
			return oldValue;
		}

		public final boolean equals(Object o) {
			if (_entry != null)
				return _entry.equals(o);

			if (!(o instanceof Map.Entry))
				return false;

			Map.Entry e = (Map.Entry) o;
			Object k1 = getKey();
			Object k2 = e.getKey();
			if (k1 == k2 || (k1 != null && k1.equals(k2))) {
				Object v1 = getValue();
				Object v2 = e.getValue();
				if (v1 == v2 || (v1 != null && v1.equals(v2)))
					return true;
			}
			return false;
		}

		public final int hashCode() {
			if (_entry != null)
				return _entry.hashCode();
			return (_key == null ? 0 : _key.hashCode()) ^ (_value == null ? 0 : _value.hashCode());
		}

		public final String toString() {
			if (_entry != null)
				return _entry.toString();
			return getKey() + "=" + getValue();
		}

		private void writeObject(java.io.ObjectOutputStream s) throws IOException {
			s.defaultWriteObject();
			if (_entry != null) {
				s.writeObject(_entry.getKey());
				s.writeObject(_entry.getValue());
			} else {
				s.writeObject(_key);
				s.writeObject(_value);
			}
		}

		@SuppressWarnings("unchecked")
		private void readObject(java.io.ObjectInputStream s) throws IOException, ClassNotFoundException {
			s.defaultReadObject();
			_key = (K) s.readObject();
			_value = (V) s.readObject();
		}
	}

	/** Removes all entries, clears the selection and fires
	 * {@link ListDataEvent#INTERVAL_REMOVED}; nothing happens if the model is
	 * already empty.
	 */
	public void clear() {
		int i2 = _map.size() - 1;
		if (i2 < 0) {
			return;
		}
		clearSelection();
		_map.clear();
		fireEvent(ListDataEvent.INTERVAL_REMOVED, 0, i2);
	}

	public boolean containsKey(Object key) {
		return _map.containsKey(key);
	}

	public boolean containsValue(Object value) {
		return _map.containsValue(value);
	}

	/** {@inheritDoc}
	 * <p>Removing through the returned set, or its iterator, removes the
	 * entries from the selection and fires events as {@link #remove} does.
	 * For a {@link LinkedHashMap} or {@link SortedMap} inner map, its
	 * {@code retainAll} stops once it has kept as many entries as its argument
	 * holds, so later entries that are not in the argument can remain.
	 * Adding to it throws {@link UnsupportedOperationException}.
	 */
	public Set<Map.Entry<K, V>> entrySet() {
		return new Entries(_map.entrySet());
	}

	/** Returns whether the inner map equals the given map, or the inner map
	 * of the given {@code ListModelMap}, as {@link Map#equals} defines it. The
	 * selection is not compared.
	 */
	public boolean equals(Object o) {
		if (this == o)
			return true;
		return _map.equals(o instanceof ListModelMap ? ((ListModelMap<?, ?>) o)._map : o);
	}

	public String toString() {
		return _map.toString();
	}

	public V get(Object key) {
		return _map.get(key);
	}

	public int hashCode() {
		return _map.hashCode();
	}

	public boolean isEmpty() {
		return _map.isEmpty();
	}

	/** {@inheritDoc}
	 * <p>Removing through the returned set, or its iterator, fires events as
	 * {@link #remove} does. For a {@link LinkedHashMap} or {@link SortedMap}
	 * inner map, its {@code removeAll} and {@code retainAll} also remove the
	 * entries from the selection, and {@code retainAll} stops once it has kept
	 * as many keys as its argument holds, so later keys that are not in the
	 * argument can remain. Its {@code remove} and its iterator's {@code remove}
	 * leave the entries selected. Adding to it throws
	 * {@link UnsupportedOperationException}.
	 */
	public Set<K> keySet() {
		return new Keys(_map.keySet());
	}

	/** Associates the value with the key. For a new key it fires
	 * {@link ListDataEvent#INTERVAL_ADDED} at the last index for a
	 * {@link LinkedHashMap}, at the key's index for a {@link SortedMap},
	 * otherwise {@link ListDataEvent#CONTENTS_CHANGED} with both indexes -1.
	 * For an existing key it fires {@link ListDataEvent#CONTENTS_CHANGED} at
	 * the key's index, or nothing if the value equals the current one.
	 * @param key the key
	 * @param o the value
	 * @return the previous value, or null if the key was not in the map; if
	 * the value equals the current one, {@code o}
	 */
	public V put(K key, V o) {
		final V ret;
		if (_map.containsKey(key)) {
			if (Objects.equals(o, _map.get(key))) {
				return o;
			}
			int index = indexOfKey(key);
			ret = _map.put(key, o);
			fireEvent(ListDataEvent.CONTENTS_CHANGED, index, index);
		} else {
			ret = _map.put(key, o);

			//After put, the position can change if not LinkedHashMap
			//bug #1819318 Problem while using SortedSet with Databinding
			//bug #1839634 Problem while using HashSet with Databinding
			if (_map instanceof LinkedHashMap) {
				//bug 1869614 Problem when switching from ListModelList to ListModelMap, 
				//java.lang.IndexOutOfBoundsException: 1, interval added index should be _map.size() - 1
				final int i1 = _map.size() - 1;
				fireEvent(ListDataEvent.INTERVAL_ADDED, i1, i1);
			} else if (_map instanceof SortedMap) {
				final int i1 = indexOfKey(key);
				fireEvent(ListDataEvent.INTERVAL_ADDED, i1, i1);
			} else { //bug #1839634, HashMap, not sure the iteration sequence 
					//of the HashMap, must resync
				fireEvent(ListDataEvent.CONTENTS_CHANGED, -1, -1);
			}
		}
		return ret;
	}

	/** Returns the index of the entry with the given key, or -1 if there is
	 * none. It takes linear time.
	 *
	 * @param o the key to look for; may be null
	 * @return the index of the entry, or -1 if there is none
	 */
	public int indexOfKey(Object o) {
		int j = 0;
		for (Iterator<K> it = _map.keySet().iterator(); it.hasNext(); ++j) {
			if (Objects.equals(o, it.next()))
				return j;
		}
		return -1;
	}

	/** Returns the index of the entry equal to the given one, that is with
	 * the same key and value, or -1 if there is none. It takes linear time.
	 *
	 * @param o the {@link Map.Entry} to look for; any other object gives -1
	 * @return the index of the entry, or -1 if there is none
	 */
	public int indexOf(Object o) {
		int j = 0;
		for (Iterator<?> it = _map.entrySet().iterator(); it.hasNext(); ++j) {
			if (Objects.equals(o, it.next()))
				return j;
		}
		return -1;
	}

	/** Puts all entries of the given map. For a {@link LinkedHashMap}, each
	 * existing key is put as {@link #put} does, and the new keys are added
	 * with one {@link ListDataEvent#INTERVAL_ADDED} event whose first index is
	 * the size of {@code c}, not the old size of this model. For any other map
	 * it fires one {@link ListDataEvent#CONTENTS_CHANGED} event with both
	 * indexes -1. Nothing happens if {@code c} is the inner map.
	 * @param c the entries to put
	 * @throws NullPointerException if {@code c} is null
	 */
	public void putAll(Map<? extends K, ? extends V> c) {
		if (c == _map)
			return;

		if (_map instanceof LinkedHashMap) {
			int sz = c.size();
			if (sz <= 0) {
				return;
			}

			List<Map.Entry<? extends K, ? extends V>> added = new ArrayList<Map.Entry<? extends K, ? extends V>>(
					c.size());
			for (Map.Entry<? extends K, ? extends V> me : c.entrySet()) {
				K key = me.getKey();
				if (_map.containsKey(key)) {
					put(key, me.getValue());
				} else {
					added.add(me);
				}
			}

			for (Map.Entry<? extends K, ? extends V> me : added) {
				_map.put(me.getKey(), me.getValue());
			}

			int len = added.size();
			if (len > 0) {
				fireEvent(ListDataEvent.INTERVAL_ADDED, sz, sz + len - 1);
			}
		} else { //bug #1819318  Problem while using SortedSet with Databinding
					//bug #1839634 Problem while using HashSet with Databinding
			_map.putAll(c);
			fireEvent(ListDataEvent.CONTENTS_CHANGED, -1, -1);
		}
	}

	/** Removes the entry with the given key and its selection, and fires
	 * {@link ListDataEvent#INTERVAL_REMOVED} for a {@link LinkedHashMap} or
	 * {@link SortedMap}, otherwise {@link ListDataEvent#CONTENTS_CHANGED} with
	 * both indexes -1. Nothing is fired if the key is not in the map.
	 * @param key the key of the entry to remove
	 * @return the removed value, or null if the key was not in the map
	 */
	public V remove(Object key) {
		if (_map.containsKey(key)) {
			//bug #1819318 Problem while using SortedSet with Databinding
			V ret = null;
			removeSelectionByKey(key);
			if (_map instanceof LinkedHashMap || _map instanceof SortedMap) {
				int index = indexOfKey(key);
				ret = _map.remove(key);
				fireEvent(ListDataEvent.INTERVAL_REMOVED, index, index);
			} else { //bug #1839634 Problem while using HashSet with Databinding
				ret = _map.remove(key);
				fireEvent(ListDataEvent.CONTENTS_CHANGED, -1, -1);
			}
			return ret;
		}
		return null;
	}

	private void removeSelectionByKey(Object key) {
		for (Map.Entry<K, V> entry : getSelection()) {
			if (Objects.equals(key, entry.getKey())) {
				removeFromSelection(entry);
				return;
			}
		}
	}

	private void removeSelectionByValue(Object value) {
		for (Map.Entry<K, V> entry : getSelection()) {
			if (Objects.equals(value, entry.getValue())) {
				removeFromSelection(entry);
				return;
			}
		}
	}

	public int size() {
		return _map.size();
	}

	/** {@inheritDoc}
	 * <p>Removing through the returned collection's iterator fires events
	 * as {@link #remove} does, but leaves the removed entries in the
	 * selection. Its {@code clear}, {@code remove} and {@code removeAll} throw
	 * {@link NullPointerException}, and so does its {@code retainAll}, except
	 * with this collection, which returns false. Adding to it throws
	 * {@link UnsupportedOperationException}.
	 */
	public Collection<V> values() {
		return new Values(_map.values());
	}

	/** Sorts the entries with the given comparator, by clearing the inner
	 * map and putting them back in sorted order, and fires a
	 * {@link ListDataEvent#STRUCTURE_CHANGED} event. The resulting order is
	 * the sorted one only if the inner map keeps the insertion order, as a
	 * {@link LinkedHashMap} does; a {@link SortedMap} keeps its own order.
	 *
	 * @param cmpr the comparator of {@link Map.Entry}s, such as a
	 * {@link FieldComparator} on {@code key} or {@code value}
	 * @param ascending kept for {@link #getSortDirection}; the order comes
	 * from {@code cmpr}
	 * @throws UiException if {@code cmpr} throws {@link ClassCastException}
	 */
	public void sort(Comparator<Map.Entry<K, V>> cmpr, final boolean ascending) {
		final List<Map.Entry<K, V>> copy = new ArrayList<Map.Entry<K, V>>(_map.entrySet());
		_sorting = cmpr;
		_sortDir = ascending;
		try {
			Collections.sort(copy, cmpr);
		} catch (ClassCastException e) {
			throw new UiException("Unable to sort, maybe you should use FieldComparator, sort=\"auto(key)\" or sort=\"auto(value)\"", e);
		}
		_map.clear();
		for (Map.Entry<K, V> me : copy) {
			_map.put(me.getKey(), me.getValue());
		}
		fireEvent(ListDataEvent.STRUCTURE_CHANGED, -1, -1);
	}

	/** Sorts again with the comparator and direction of the last
	 * {@link #sort(Comparator, boolean)}.
	 * @throws UiException if no comparator is set, that is,
	 * {@link #sort(Comparator, boolean)} was never called or was last called
	 * with null
	 */
	public void sort() {
		if (_sorting == null)
			throw new UiException("The sorting comparator is not assigned, please use sort(Comparator cmpr, final boolean ascending)");
		sort(_sorting, _sortDir);
	}

	/** Returns "ascending" or "descending" if {@code cmpr} equals the
	 * comparator of the last {@link #sort(Comparator, boolean)}, according to
	 * its {@code ascending} argument; otherwise "natural".
	 */
	public String getSortDirection(Comparator<Map.Entry<K, V>> cmpr) {
		if (Objects.equals(_sorting, cmpr))
			return _sortDir ? "ascending" : "descending";
		return "natural";
	}

	@SuppressWarnings("unchecked")
	private boolean removePartial(Collection<?> master, Collection<?> c, boolean isRemove, boolean byKey,
			boolean byValue) {
		int sz = c.size();
		int removed = 0;
		int retained = 0;
		int index = 0;
		int begin = -1;
		// B60-ZK-1126.zul
		// Remember the selections to be cleared
		List selected = new ArrayList();
		for (final Iterator<?> it = master.iterator(); it.hasNext() && (!isRemove || removed < sz)
				&& (isRemove || retained < sz); ++index) {
			Object item = it.next();
			if (c.contains(item) == isRemove) {
				if (begin < 0) {
					begin = index;
				}
				++removed;
				it.remove();
				// B60-ZK-1126.zul
				// Clear the selection later
				selected.add(item);
			} else {
				++retained;
				if (begin >= 0) {
					fireEvent(ListDataEvent.INTERVAL_REMOVED, begin, index - 1);
					index = begin; //this range removed, the index is reset to begin
					begin = -1;
				}
			}
		}
		// B60-ZK-1126.zul
		// Clear the selected items that were removed
		if (!selected.isEmpty()) {
			if (byKey) {
				for (Object item : selected) {
					removeSelectionByKey(item);
				}
			} else if (byValue) {
				for (Object item : selected) {
					removeSelectionByValue(item);
				}
			} else {
				for (Object item : selected) {
					removeFromSelection(item);
				}
			}
		}
		if (begin >= 0) {
			fireEvent(ListDataEvent.INTERVAL_REMOVED, begin, index - 1);
		}
		return removed > 0;
	}

	private class MyIterator<E> implements Iterator<E> {
		private Iterator<E> _it;
		private E _current;
		private int _nextIndex;

		public MyIterator(Iterator<E> inner) {
			_it = inner;
		}

		public boolean hasNext() {
			return _it.hasNext();
		}

		public E next() {
			_current = _it.next();
			++_nextIndex;
			return _current;
		}

		public void remove() {
			_it.remove();
			//bug #1819318 Problem while using SortedSet with Databinding
			removeFromSelection(_current);
			--_nextIndex;
			if (_map instanceof LinkedHashMap || _map instanceof SortedMap) {
				fireEvent(ListDataEvent.INTERVAL_REMOVED, _nextIndex, _nextIndex);
			} else {
				//bug #1839634 Problem while using HashSet with Databinding
				fireEvent(ListDataEvent.CONTENTS_CHANGED, -1, -1);
			}
		}
	}

	private abstract class MySet<E> implements Set<E> {
		private final Set<E> _set;
		private final boolean _keyset;

		public MySet(Set<E> inner, boolean keyset) {
			_set = inner;
			_keyset = keyset;
		}

		public void clear() {
			int i2 = _set.size() - 1;
			if (i2 < 0) {
				return;
			}
			clearSelection();
			_set.clear();
			fireEvent(ListDataEvent.INTERVAL_REMOVED, 0, i2);
		}

		public boolean remove(Object o) {
			boolean ret = false;
			if (_set.contains(o)) {
				//bug #1819318 Problem while using SortedSet with Databinding
				removeFromSelection(o);
				if (_map instanceof LinkedHashMap || _map instanceof SortedMap) {
					final int index = indexOf(o);
					ret = _set.remove(o);
					fireEvent(ListDataEvent.INTERVAL_REMOVED, index, index);
				} else { //bug #1839634 Problem while using HashSet with Databinding
					ret = _set.remove(o);
					fireEvent(ListDataEvent.CONTENTS_CHANGED, -1, -1);
				}
			}
			return ret;
		}

		protected abstract int indexOf(Object o);

		public boolean removeAll(Collection<?> c) {
			if (_set == c || this == c) {
				clear();
				return true;
			}

			//bug #1819318 Problem while using SortedSet with Databinding
			if (_map instanceof LinkedHashMap || _map instanceof SortedMap) {
				return removePartial(_set, c, true, _keyset, false);
			} else { //bug #1839634 Problem while using HashSet with Databinding
				removeAllSelection(c);
				final boolean ret = _set.removeAll(c);
				if (ret) {
					fireEvent(ListDataEvent.CONTENTS_CHANGED, -1, -1);
				}
				return ret;
			}
		}

		public boolean retainAll(Collection<?> c) {
			if (_set == c || this == c) {
				return false;
			}
			//bug #1819318 Problem while using SortedSet with Databinding
			if (_map instanceof LinkedHashMap || _map instanceof SortedMap) {
				return removePartial(_set, c, false, _keyset, false);
			} else { //bug #1839634 Problem while using HashSet with Databinding
				retainAllSelection(c);
				final boolean ret = _set.retainAll(c);
				if (ret) {
					fireEvent(ListDataEvent.CONTENTS_CHANGED, -1, -1);
				}
				return ret;
			}
		}

		public Iterator<E> iterator() {
			return new MyIterator<E>(_set.iterator());
		}

		public boolean add(E o) {
			throw new UnsupportedOperationException("add()");
		}

		public boolean addAll(Collection<? extends E> col) {
			throw new UnsupportedOperationException("addAll()");
		}

		public boolean contains(Object o) {
			return _set == null ? false : _set.contains(o);
		}

		public boolean containsAll(Collection<?> c) {
			return _set == null ? false : _set.containsAll(c);
		}

		@SuppressWarnings("unchecked")
		public boolean equals(Object o) {
			if (this == o)
				return true;
			if (o instanceof MySet) {
				return Objects.equals(((MySet<?>) o)._set, _set);
			} else {
				return Objects.equals(_set, o);
			}
		}

		public int hashCode() {
			return Objects.hashCode(_set);
		}

		public boolean isEmpty() {
			return _set == null || _set.isEmpty();
		}

		public int size() {
			return _set == null ? 0 : _set.size();
		}

		public Object[] toArray() {
			return _set == null ? new Object[0] : _set.toArray();
		}

		public <T> T[] toArray(T[] a) {
			return _set == null ? a : _set.toArray(a);
		}
	}

	private class Keys extends MySet<K> {
		public Keys(Set<K> inner) {
			super(inner, true);
		}

		protected int indexOf(Object o) {
			return indexOfKey(o);
		}
	}

	private class Entries extends MySet<Map.Entry<K, V>> {
		private Entries(Set<Map.Entry<K, V>> inner) {
			super(inner, false);
		}

		protected int indexOf(Object o) {
			return ListModelMap.this.indexOf(o);
		}
	}

	private abstract class MyCol<E> implements Collection<E> {
		protected Collection<E> _col;

		public MyCol(Collection<E> col) {
			_col = col;
		}

		public Iterator<E> iterator() {
			return new MyIterator<E>(_col.iterator());
		}

		public boolean add(E o) {
			throw new UnsupportedOperationException("add()");
		}

		public boolean addAll(Collection<? extends E> col) {
			throw new UnsupportedOperationException("addAll()");
		}

		public boolean contains(Object o) {
			return _col == null ? false : _col.contains(o);
		}

		public boolean containsAll(Collection<?> c) {
			return _col == null ? false : _col.containsAll(c);
		}

		public int hashCode() {
			return _col == null ? 0 : _col.hashCode();
		}

		@SuppressWarnings("unchecked")
		public boolean equals(Object o) {
			if (this == o) {
				return true;
			}
			if (o instanceof MyCol) {
				return Objects.equals(((MyCol<?>) o)._col, _col);
			} else {
				return Objects.equals(_col, o);
			}
		}

		public boolean isEmpty() {
			return _col == null ? true : _col.isEmpty();
		}

		public int size() {
			return _col == null ? 0 : _col.size();
		}

		public Object[] toArray() {
			return _col == null ? new Object[0] : _col.toArray();
		}

		public <T> T[] toArray(T[] a) {
			return _col == null ? a : _col.toArray(a);
		}
	}

	private class Values extends MyCol<V> {
		private Collection<V> _col;

		public Values(Collection<V> col) {
			super(col);
		}

		public void clear() {
			int i2 = _col.size() - 1;
			if (i2 < 0) {
				return;
			}
			clearSelection();
			_col.clear();
			fireEvent(ListDataEvent.INTERVAL_REMOVED, 0, i2);
		}

		private int indexOfAndRemove(Object o) {
			int j = 0;
			for (Iterator<?> it = _col.iterator(); it.hasNext(); ++j) {
				final Object val = it.next();
				if (Objects.equals(val, o)) {
					removeFromSelection(o);
					it.remove();
					return j;
				}
			}
			return -1;
		}

		public boolean remove(Object o) {
			//bug #1819318 Problem while using SortedSet with Databinding
			if (_map instanceof LinkedHashMap || _map instanceof SortedMap) {
				int index = indexOfAndRemove(o);
				if (index < 0) {
					return false;
				}
				fireEvent(ListDataEvent.INTERVAL_REMOVED, index, index);
				return true;
			} else {
				removeFromSelection(o);
				final boolean ret = _col.remove(o);
				if (ret) {
					fireEvent(ListDataEvent.CONTENTS_CHANGED, -1, -1);
				}
				return ret;
			}
		}

		public boolean removeAll(Collection<?> c) {
			if (_col == c || this == c) {
				clearSelection();
				clear();
				return true;
			}
			//bug #1819318 Problem while using SortedSet with Databinding
			if (_map instanceof LinkedHashMap || _map instanceof SortedMap) {
				return removePartial(_col, c, true, false, true);
			} else { //bug #1839634 Problem while using HashSet with Databinding
				removeAllSelection(c);
				final boolean ret = _col.removeAll(c);
				if (ret) {
					fireEvent(ListDataEvent.CONTENTS_CHANGED, -1, -1);
				}
				return ret;
			}
		}

		public boolean retainAll(Collection<?> c) {
			if (_col == c || this == c) {
				return false;
			}
			//bug #1819318 Problem while using SortedSet with Databinding
			if (_map instanceof LinkedHashMap || _map instanceof SortedMap) {
				return removePartial(_col, c, false, false, true);
			} else { //bug #1839634 Problem while using HashSet with Databinding
				retainAllSelection(c);
				final boolean ret = _col.retainAll(c);
				if (ret) {
					fireEvent(ListDataEvent.CONTENTS_CHANGED, -1, -1);
				}
				return ret;
			}
		}
	}

	/** Returns a copy of this model, as {@link AbstractListModel#clone} does,
	 * with a copy of the entries in a new {@link LinkedHashMap}.
	 * This class does not implement {@link Cloneable}, so it throws
	 * {@link InternalError} unless a subclass implements it.
	 */
	@SuppressWarnings("unchecked")
	public Object clone() {
		ListModelMap<K, V> clone = (ListModelMap<K, V>) super.clone();
		if (_map != null)
			clone._map = new LinkedHashMap<K, V>(_map);
		return clone;
	}

	/** Fires the {@link ListDataEvent#SELECTION_CHANGED} event with the index
	 * of {@code e}, by {@link #indexOf}, as index0, or -1 if it is not in the
	 * map.
	 */
	protected void fireSelectionEvent(Entry<K, V> e) {
		fireEvent(ListDataEvent.SELECTION_CHANGED, indexOf(e), -1);
	}

	/** Writes the selection as the number of selected entries followed by
	 * their keys, so the selection is restored to the entries of the
	 * deserialized map.
	 */
	protected void writeSelection(java.io.ObjectOutputStream s) throws java.io.IOException {
		s.writeInt(_selection.size());
		for (final Map.Entry<K, V> sel : _selection)
			s.writeObject(sel.getKey());
	}

	/** Reads the keys written by {@link #writeSelection}; the selection is
	 * then mapped back to the entries with those keys.
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	protected void readSelection(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		_selection = newEmptySelection();
		int size = s.readInt();
		while (--size >= 0) {
			((Set) _selection).add(s.readObject());
		}
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();

		//the performance is bad, but no better algorithm
		@SuppressWarnings("rawtypes")
		Set selection = _selection;
		_selection = newEmptySelection();
		for (final Object key : selection) {
			if (_map.containsKey(key))
				for (Map.Entry<K, V> entry : _map.entrySet())
					if (Objects.equals(key, entry.getKey()))
						_selection.add(entry);
		}
	}
}
