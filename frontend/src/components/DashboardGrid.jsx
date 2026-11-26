import { useMemo } from 'react';
import { Responsive, WidthProvider } from 'react-grid-layout';
import ChartWidget from './ChartWidget';
import { FiPlus } from 'react-icons/fi';
import './DashboardGrid.css';

const ResponsiveGridLayout = WidthProvider(Responsive);

const DashboardGrid = ({ widgets, metricData, onLayoutChange, onAddWidget, onDeleteWidget }) => {
  const layouts = useMemo(() => {
    return widgets.map((widget, index) => ({
      i: String(widget.id),
      x: widget.positionX ?? widget.posX ?? (index % 3) * 4,
      y: widget.positionY ?? widget.posY ?? Math.floor(index / 3) * 4,
      w: widget.width ?? 4,
      h: widget.height ?? 3,
      minW: 2,
      minH: 2,
    }));
  }, [widgets]);

  const handleLayoutChange = (layout) => {
    if (onLayoutChange) {
      onLayoutChange(layout);
    }
  };

  return (
    <div className="dashboard-grid">
      <ResponsiveGridLayout
        className="layout"
        layouts={{ lg: layouts }}
        breakpoints={{ lg: 1200, md: 996, sm: 768, xs: 480 }}
        cols={{ lg: 12, md: 9, sm: 6, xs: 3 }}
        rowHeight={100}
        onLayoutChange={handleLayoutChange}
        isDraggable={true}
        isResizable={true}
        draggableCancel=".widget-delete-btn, .no-drag, button"
        compactType="vertical"
        margin={[16, 16]}
      >
        {widgets.map((widget) => (
          <div key={String(widget.id)} className="grid-item">
            <button
              className="widget-delete-btn no-drag"
              onMouseDown={(e) => e.stopPropagation()}
              onTouchStart={(e) => e.stopPropagation()}
              onClick={(e) => {
                e.stopPropagation();
                e.preventDefault();
                if (onDeleteWidget) onDeleteWidget(widget.id);
              }}
              title="Delete widget"
            >
              &times;
            </button>
            <ChartWidget
              widget={widget}
              metricData={metricData.get(widget.id) || null}
            />
          </div>
        ))}
      </ResponsiveGridLayout>

      <button className="add-widget-btn" onClick={onAddWidget}>
        <FiPlus className="add-widget-icon" />
        <span>Add Widget</span>
      </button>
    </div>
  );
};

export default DashboardGrid;
