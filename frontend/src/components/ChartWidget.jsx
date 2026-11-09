import {
  BarChart, Bar, LineChart, Line, PieChart, Pie, Cell,
  AreaChart, Area, XAxis, YAxis, CartesianGrid, Tooltip, Legend,
  ResponsiveContainer,
} from 'recharts';
import './ChartWidget.css';

const COLORS = ['#6366f1', '#8b5cf6', '#ec4899', '#f43f5e', '#f97316', '#eab308', '#22c55e', '#06b6d4'];

const ChartWidget = ({ widget, metricData }) => {
  if (!metricData) {
    return (
      <div className="chart-widget">
        <h3 className="chart-widget-title">{widget.title}</h3>
        <div className="chart-widget-loading">
          <div className="chart-loading-spinner"></div>
          <span>Loading data...</span>
        </div>
      </div>
    );
  }

  const data = metricData.data || metricData.results || [];
  const chartType = widget.chartType?.toUpperCase();

  const renderChart = () => {
    switch (chartType) {
      case 'BAR':
        return (
          <ResponsiveContainer width="100%" height={250}>
            <BarChart data={data} margin={{ top: 5, right: 20, left: 0, bottom: 5 }}>
              <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
              <XAxis dataKey={widget.groupByColumn || 'label'} tick={{ fontSize: 12 }} />
              <YAxis tick={{ fontSize: 12 }} />
              <Tooltip contentStyle={{ borderRadius: 8, border: 'none', boxShadow: '0 4px 12px rgba(0,0,0,0.1)' }} />
              <Legend />
              <Bar dataKey={widget.aggregateColumn || 'value'} fill="#6366f1" radius={[4, 4, 0, 0]}>
                {data.map((_, index) => (
                  <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                ))}
              </Bar>
            </BarChart>
          </ResponsiveContainer>
        );

      case 'LINE':
        return (
          <ResponsiveContainer width="100%" height={250}>
            <LineChart data={data} margin={{ top: 5, right: 20, left: 0, bottom: 5 }}>
              <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
              <XAxis dataKey={widget.groupByColumn || 'label'} tick={{ fontSize: 12 }} />
              <YAxis tick={{ fontSize: 12 }} />
              <Tooltip contentStyle={{ borderRadius: 8, border: 'none', boxShadow: '0 4px 12px rgba(0,0,0,0.1)' }} />
              <Legend />
              <Line
                type="monotone"
                dataKey={widget.aggregateColumn || 'value'}
                stroke="#6366f1"
                strokeWidth={2}
                dot={{ fill: '#6366f1', r: 4 }}
                activeDot={{ r: 6 }}
              />
            </LineChart>
          </ResponsiveContainer>
        );

      case 'PIE':
        return (
          <ResponsiveContainer width="100%" height={250}>
            <PieChart>
              <Pie
                data={data}
                cx="50%"
                cy="50%"
                outerRadius={90}
                dataKey={widget.aggregateColumn || 'value'}
                nameKey={widget.groupByColumn || 'label'}
                label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}
                labelLine={false}
              >
                {data.map((_, index) => (
                  <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                ))}
              </Pie>
              <Tooltip />
              <Legend />
            </PieChart>
          </ResponsiveContainer>
        );

      case 'DOUGHNUT':
        return (
          <ResponsiveContainer width="100%" height={250}>
            <PieChart>
              <Pie
                data={data}
                cx="50%"
                cy="50%"
                innerRadius={55}
                outerRadius={90}
                dataKey={widget.aggregateColumn || 'value'}
                nameKey={widget.groupByColumn || 'label'}
                label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}
                labelLine={false}
              >
                {data.map((_, index) => (
                  <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                ))}
              </Pie>
              <Tooltip />
              <Legend />
            </PieChart>
          </ResponsiveContainer>
        );

      case 'AREA':
        return (
          <ResponsiveContainer width="100%" height={250}>
            <AreaChart data={data} margin={{ top: 5, right: 20, left: 0, bottom: 5 }}>
              <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
              <XAxis dataKey={widget.groupByColumn || 'label'} tick={{ fontSize: 12 }} />
              <YAxis tick={{ fontSize: 12 }} />
              <Tooltip contentStyle={{ borderRadius: 8, border: 'none', boxShadow: '0 4px 12px rgba(0,0,0,0.1)' }} />
              <Legend />
              <Area
                type="monotone"
                dataKey={widget.aggregateColumn || 'value'}
                stroke="#6366f1"
                fill="rgba(99, 102, 241, 0.2)"
                strokeWidth={2}
              />
            </AreaChart>
          </ResponsiveContainer>
        );

      case 'KPI': {
        const kpiValue = data.length > 0
          ? (data[0][widget.aggregateColumn] ?? data[0].value ?? 0)
          : (metricData.value ?? 0);
        return (
          <div className="kpi-display">
            <div className="kpi-value">
              {typeof kpiValue === 'number' ? kpiValue.toLocaleString() : kpiValue}
            </div>
            <div className="kpi-label">{widget.groupByColumn || widget.title}</div>
          </div>
        );
      }

      default:
        return <div className="chart-widget-empty">Unsupported chart type: {chartType}</div>;
    }
  };

  return (
    <div className="chart-widget">
      <h3 className="chart-widget-title">{widget.title}</h3>
      <div className="chart-widget-content">
        {renderChart()}
      </div>
    </div>
  );
};

export default ChartWidget;
