import { useEffect, useRef } from 'react';
import Gantt from 'frappe-gantt';

export default function GanttChart({ tasks, onTaskUpdate }) {
  const ganttContainerRef = useRef(null);
  const ganttInstanceRef = useRef(null);

  useEffect(() => {
    if (!ganttContainerRef.current || tasks.length === 0) return;

    // Transform tasks to Gantt format
    const ganttTasks = tasks.map((task) => ({
      id: task.id.toString(),
      name: task.taskName,
      start: task.startDate,
      end: task.endDate,
      progress: task.progressRate || 0,
      dependencies: task.dependencies?.map((d) => d.toString()).join(',') || '',
      custom_class: task.isMilestone ? 'milestone' : '',
    }));

    // Clear existing gantt
    if (ganttInstanceRef.current) {
      ganttContainerRef.current.innerHTML = '';
    }

    // Create new gantt chart
    try {
      ganttInstanceRef.current = new Gantt(ganttContainerRef.current, ganttTasks, {
        view_mode: 'Day',
        on_click: (task) => {
          console.log('Task clicked:', task);
        },
        on_date_change: (task, start, end) => {
          console.log('Task dates changed:', task, start, end);
          if (onTaskUpdate) {
            onTaskUpdate();
          }
        },
        on_progress_change: (task, progress) => {
          console.log('Task progress changed:', task, progress);
          if (onTaskUpdate) {
            onTaskUpdate();
          }
        },
        language: 'ja',
        header_height: 50,
        column_width: 30,
        step: 24,
        bar_height: 20,
        bar_corner_radius: 3,
        arrow_curve: 5,
        padding: 18,
        view_modes: ['Day', 'Week', 'Month'],
        popup_trigger: 'click',
      });
    } catch (error) {
      console.error('Error creating Gantt chart:', error);
    }

    return () => {
      if (ganttContainerRef.current) {
        ganttContainerRef.current.innerHTML = '';
      }
    };
  }, [tasks, onTaskUpdate]);

  const changeViewMode = (mode) => {
    if (ganttInstanceRef.current) {
      ganttInstanceRef.current.change_view_mode(mode);
    }
  };

  return (
    <div className="gantt-wrapper">
      <div className="mb-4 flex space-x-2">
        <button
          onClick={() => changeViewMode('Day')}
          className="px-3 py-1 bg-blue-500 text-white rounded hover:bg-blue-600 text-sm"
        >
          日
        </button>
        <button
          onClick={() => changeViewMode('Week')}
          className="px-3 py-1 bg-blue-500 text-white rounded hover:bg-blue-600 text-sm"
        >
          週
        </button>
        <button
          onClick={() => changeViewMode('Month')}
          className="px-3 py-1 bg-blue-500 text-white rounded hover:bg-blue-600 text-sm"
        >
          月
        </button>
      </div>
      <div
        ref={ganttContainerRef}
        className="gantt-container border border-gray-300 rounded overflow-auto"
        style={{ minHeight: '400px' }}
      />
      <style>{`
        .gantt-container {
          overflow: auto;
          background: white;
        }
        .gantt .grid-background {
          fill: none;
        }
        .gantt .grid-header {
          fill: #f9fafb;
          stroke: #e5e7eb;
          stroke-width: 1.4;
        }
        .gantt .grid-row {
          fill: #ffffff;
        }
        .gantt .grid-row:nth-child(even) {
          fill: #f9fafb;
        }
        .gantt .row-line {
          stroke: #e5e7eb;
        }
        .gantt .tick {
          stroke: #e5e7eb;
          stroke-width: 0.2;
        }
        .gantt .tick.thick {
          stroke-width: 0.4;
        }
        .gantt .today-highlight {
          fill: #fef3c7;
          opacity: 0.5;
        }
        .gantt .bar-wrapper {
          cursor: pointer;
        }
        .gantt .bar {
          fill: #3b82f6;
          stroke: #2563eb;
          stroke-width: 0;
          transition: fill 0.3s ease;
        }
        .gantt .bar-progress {
          fill: #1e40af;
        }
        .gantt .bar-wrapper:hover .bar {
          fill: #2563eb;
        }
        .gantt .bar-wrapper.milestone .bar {
          fill: #9c27b0;
          stroke: #7c1d9c;
        }
        .gantt .bar-label {
          fill: #374151;
          font-size: 12px;
          font-weight: 500;
        }
        .gantt .bar-label.big {
          fill: #ffffff;
          text-anchor: middle;
        }
        .gantt .handle {
          fill: #cbd5e1;
          cursor: ew-resize;
          opacity: 0;
          visibility: hidden;
        }
        .gantt .bar-wrapper:hover .handle {
          visibility: visible;
          opacity: 1;
        }
        .gantt .arrow {
          fill: none;
          stroke: #9ca3af;
          stroke-width: 1.4;
        }
        .gantt .popup-wrapper {
          background: white;
          border: 1px solid #e5e7eb;
          border-radius: 4px;
          box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
          padding: 8px;
          font-size: 12px;
        }
      `}</style>
    </div>
  );
}
