/* GanttModel.java

	Purpose:
		
	Description:
		
	History:
		Apr 30, 2008 2:01:47 PM, Created by henrichen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.event.ChartDataEvent;

/**
 * A data model for Gantt chart. A model holds the {@link GanttTask}s of each
 * series, in the order the series and the tasks were added. A
 * {@link org.zkoss.zul.event.ChartDataEvent} is fired when a task is added or
 * removed, or when a task of the model is changed.
 *
 * @author henrichen
 * @see GanttTask
 * @see Chart
 * @since 3.5.0
 */
public class GanttModel extends AbstractChartModel {
	private static final long serialVersionUID = 20091008183023L;
	private Map<Comparable<?>, List<GanttTask>> _taskMap = new LinkedHashMap<Comparable<?>, List<GanttTask>>(8); //(series, task list)

	/** Adds a task to the given series, which is created if absent.
	 * @param series the series to add the task to
	 * @param task the task to add; it can belong to one series only
	 * @throws UiException if the task already belongs to a series
	 */
	public void addValue(Comparable<?> series, GanttTask task) {
		List<GanttTask> tasks = _taskMap.get(series);
		if (tasks == null) {
			tasks = new ArrayList<GanttTask>(13);
			_taskMap.put(series, tasks);
		}
		if (task.getSeries() != null) {
			throw new UiException(
					"A GanttTask in a series cannot be added again: " + task.getSeries() + ":" + task.getDescription());
		}
		task.setSeries(series);
		task.setOwner(this);
		tasks.add(task);
		fireEvent(ChartDataEvent.ADDED, series, null, -1, -1, task);
	}

	/** Removes a task from the given series. It does nothing if the series
	 * has no tasks.
	 * @param series the series to remove the task from
	 * @param task the task to remove
	 */
	public void removeValue(Comparable<?> series, GanttTask task) {
		final List<GanttTask> tasks = _taskMap.get(series);
		if (tasks == null) {
			return;
		}
		tasks.remove(task);
		task.setSeries(null);
		task.setOwner(null);
		fireEvent(ChartDataEvent.REMOVED, series, null, -1, -1, task);
	}

	/** Return all series of this GanttModel.
	 * @return a copy of all series of this GanttModel, in the order they were added.
	 */
	public Comparable<?>[] getAllSeries() {
		final Set<Comparable<?>> allseries = _taskMap.keySet();
		return allseries.toArray(new Comparable[allseries.size()]);
	}

	/** Returns the tasks of the given series.
	 * @param series the series
	 * @return a copy of the tasks, or an empty array if there is no such series
	 */
	public GanttTask[] getTasks(Comparable<?> series) {
		final List<GanttTask> tasks = _taskMap.get(series);
		return tasks == null ? new GanttTask[0] : tasks.toArray(new GanttTask[tasks.size()]);
	}

	/**
	 * A Task in an operation series; a helper class used in {@link GanttModel}.
	 * @author henrichen
	 * @since 3.5.0
	 * @see GanttModel
	 */
	public static class GanttTask implements java.io.Serializable {
		private static final long serialVersionUID = 20091008183314L;
		private Comparable<?> _series;
		private Date _start;
		private Date _end;
		private String _description;
		private double _percent;
		private Collection<GanttTask> _subtasks;
		private GanttModel _owner;

		/** Constructs a task, which has no subtasks.
		 * @param description the description of the task
		 * @param start the start date
		 * @param end the end date
		 * @param percent the completion of the task (0 ~ 1)
		 */
		public GanttTask(String description, Date start, Date end, double percent) {
			_description = description;
			_start = start;
			_end = end;
			_percent = percent;
			_subtasks = new LinkedList<GanttTask>();
		}

		/** Returns the start date of this task.
		 * @return the start date
		 */
		public Date getStart() {
			return _start;
		}

		/** Sets the start date of this task.
		 * @param start the start date
		 * @see #getStart
		 */
		public void setStart(Date start) {
			if (!Objects.equals(start, _start)) {
				this._start = start;
				fireChartChange();
			}
		}

		/** Returns the end date of this task.
		 * @return the end date
		 */
		public Date getEnd() {
			return _end;
		}

		/** Sets the end date of this task.
		 * @param end the end date
		 * @see #getEnd
		 */
		public void setEnd(Date end) {
			if (!Objects.equals(end, _end)) {
				this._end = end;
				fireChartChange();
			}
		}

		/** Returns the description of this task.
		 * @return the description
		 */
		public String getDescription() {
			return _description;
		}

		/** Sets the description of this task.
		 * @param description the description
		 * @see #getDescription
		 */
		public void setDescription(String description) {
			if (!Objects.equals(description, _description)) {
				this._description = description;
				fireChartChange();
			}
		}

		/** Returns the completion of this task.
		 * @return the completion (0 ~ 1)
		 */
		public double getPercent() {
			return _percent;
		}

		/** Sets the completion of this task.
		 * @param percent the completion (0 ~ 1)
		 * @see #getPercent
		 */
		public void setPercent(double percent) {
			if (Double.compare(percent, _percent) != 0) {
				this._percent = percent;
				if (_owner != null)
					_owner.fireEvent(ChartDataEvent.CHANGED, _series, null, -1, -1, this);
			}
		}

		/** Adds a subtask to this task.
		 * @param task the subtask; it can belong to one series only
		 * @throws UiException if the subtask already belongs to a series
		 */
		public void addSubtask(GanttTask task) {
			if (task.getSeries() != null) {
				throw new UiException("A GanttTask in a series cannot be added again: " + task.getSeries() + ":"
						+ task.getDescription());
			}
			task.setSeries(_series);
			task.setOwner(_owner);
			_subtasks.add(task);
			if (_owner != null)
				_owner.fireEvent(ChartDataEvent.CHANGED, _series, null, -1, -1, this);
		}

		/** Removes a subtask from this task. It does nothing if the task is
		 * not a subtask of this task.
		 * @param task the subtask to remove
		 */
		public void removeSubtask(GanttTask task) {
			if (_subtasks.remove(task)) {
				task.setSeries(null);
				task.setOwner(null);
				if (_owner != null)
					_owner.fireEvent(ChartDataEvent.CHANGED, _series, null, -1, -1, this);
			}
		}

		/** Returns the subtasks of this task.
		 * @return a copy of the subtasks, empty if none
		 */
		public GanttTask[] getSubtasks() {
			return _subtasks.toArray(new GanttTask[_subtasks.size()]);
		}

		private Comparable<?> getSeries() {
			return _series;
		}

		private void setSeries(Comparable<?> series) {
			_series = series;
		}

		private void setOwner(GanttModel owner) {
			_owner = owner;
		}

		/** Fires a {@link org.zkoss.zul.event.ChartDataEvent} of type
		 * {@link org.zkoss.zul.event.ChartDataEvent#CHANGED} for this task, if it
		 * belongs to a model.
		 */
		protected void fireChartChange() {
			if (_owner != null)
				_owner.fireEvent(ChartDataEvent.CHANGED, _series, null, -1, -1, this);
		}
	}

	public Object clone() {
		GanttModel clone = (GanttModel) super.clone();
		if (_taskMap != null)
			clone._taskMap = new LinkedHashMap<Comparable<?>, List<GanttTask>>(_taskMap);
		return clone;
	}
}
