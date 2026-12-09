import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { 
  Activity, 
  CheckCircle2, 
  AlertTriangle, 
  XCircle, 
  Clock, 
  ArrowUpRight, 
  RefreshCw, 
  ExternalLink, 
  TrendingUp,
  ShieldCheck,
  AlertCircle
} from 'lucide-react';
import { 
  ResponsiveContainer, 
  LineChart, 
  Line, 
  XAxis, 
  YAxis, 
  Tooltip, 
  CartesianGrid 
} from 'recharts';
import api from '../api/client';
import StatusBadge from '../components/StatusBadge';
import SeverityBadge from '../components/SeverityBadge';
import IncidentStatusBadge from '../components/IncidentStatusBadge';
import { useWebSocket } from '../context/WebSocketContext';

export default function DashboardPage() {
  const navigate = useNavigate();
  const { latestMonitor, latestIncident } = useWebSocket();

  const [summary, setSummary] = useState({
    totalApis: 0,
    operationalApis: 0,
    degradedApis: 0,
    downApis: 0,
    overallUptime: 100.0,
    openIncidents: 0,
    avgResponseTimeMs: 0
  });

  const [monitors, setMonitors] = useState([]);
  const [incidents, setIncidents] = useState([]);
  const [perfRange, setPerfRange] = useState('24h');
  const [chartData, setChartData] = useState([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);

  useEffect(() => {
    loadDashboardData();
  }, []);

  useEffect(() => {
    loadPerformanceData(perfRange);
  }, [perfRange]);

  // Refresh upon receiving real-time WebSocket check or incident
  useEffect(() => {
    if (latestMonitor || latestIncident) {
      loadDashboardData(true);
    }
  }, [latestMonitor, latestIncident]);

  const loadDashboardData = async (silent = false) => {
    if (!silent) setLoading(true);
    try {
      const [sumRes, monRes, incRes] = await Promise.all([
        api.get('/api/dashboard/summary'),
        api.get('/api/monitors'),
        api.get('/api/dashboard/recent-incidents')
      ]);
      setSummary(sumRes.data);
      setMonitors(monRes.data || []);
      setIncidents(incRes.data || []);
    } catch (e) {
      console.error('Failed to load dashboard data', e);
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  };

  const loadPerformanceData = async (range) => {
    try {
      const res = await api.get(`/api/dashboard/performance?timeRange=${range}`);
      setChartData(res.data.points || []);
    } catch (e) {
      console.error('Failed to load performance metrics', e);
    }
  };

  const handleManualRefresh = () => {
    setRefreshing(true);
    loadDashboardData(true);
    loadPerformanceData(perfRange);
  };

  return (
    <div className="space-y-6">
      {/* Top Welcome / Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-xl font-bold text-slate-900 tracking-tight">System Reliability Overview</h1>
          <p className="text-xs text-slate-500 mt-0.5">Real-time availability, latency SLA metrics, and active incidents</p>
        </div>
        <div className="flex items-center gap-2">
          <button
            onClick={handleManualRefresh}
            disabled={refreshing}
            className="flex items-center gap-1.5 px-3 py-1.5 text-xs font-semibold text-slate-700 bg-white border border-slate-200 rounded-xl hover:bg-slate-50 transition shadow-sm"
          >
            <RefreshCw className={`w-3.5 h-3.5 ${refreshing ? 'animate-spin text-blue-600' : 'text-slate-500'}`} />
            <span>Sync</span>
          </button>
          <Link
            to="/monitors"
            className="flex items-center gap-1.5 px-3 py-1.5 text-xs font-semibold text-white bg-blue-600 hover:bg-blue-700 rounded-xl shadow-sm transition"
          >
            <Activity className="w-3.5 h-3.5" />
            <span>Add Monitor</span>
          </Link>
        </div>
      </div>

      {/* 4 Summary Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {/* Card 1: Total APIs */}
        <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-sm flex items-center justify-between">
          <div>
            <div className="text-xs font-semibold text-slate-500 uppercase tracking-wider">Total APIs</div>
            <div className="text-2xl font-bold text-slate-900 mt-1.5">{summary.totalApis}</div>
            <div className="text-[11px] text-slate-400 mt-1">Fleet under continuous check</div>
          </div>
          <div className="w-12 h-12 rounded-xl bg-blue-50 text-blue-600 flex items-center justify-center">
            <Activity className="w-6 h-6" />
          </div>
        </div>

        {/* Card 2: Operational APIs */}
        <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-sm flex items-center justify-between">
          <div>
            <div className="text-xs font-semibold text-slate-500 uppercase tracking-wider">Operational</div>
            <div className="text-2xl font-bold text-emerald-600 mt-1.5">{summary.operationalApis}</div>
            <div className="text-[11px] text-emerald-600 font-medium mt-1 flex items-center gap-1">
              <CheckCircle2 className="w-3.5 h-3.5" /> Normal SLA &amp; 200 OK
            </div>
          </div>
          <div className="w-12 h-12 rounded-xl bg-emerald-50 text-emerald-600 flex items-center justify-center">
            <ShieldCheck className="w-6 h-6" />
          </div>
        </div>

        {/* Card 3: Degraded APIs */}
        <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-sm flex items-center justify-between">
          <div>
            <div className="text-xs font-semibold text-slate-500 uppercase tracking-wider">Degraded</div>
            <div className="text-2xl font-bold text-amber-500 mt-1.5">{summary.degradedApis}</div>
            <div className="text-[11px] text-amber-600 font-medium mt-1 flex items-center gap-1">
              <Clock className="w-3.5 h-3.5" /> High response latency
            </div>
          </div>
          <div className="w-12 h-12 rounded-xl bg-amber-50 text-amber-600 flex items-center justify-center">
            <AlertTriangle className="w-6 h-6" />
          </div>
        </div>

        {/* Card 4: Down APIs */}
        <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-sm flex items-center justify-between">
          <div>
            <div className="text-xs font-semibold text-slate-500 uppercase tracking-wider">Down APIs</div>
            <div className="text-2xl font-bold text-red-600 mt-1.5">{summary.downApis}</div>
            <div className="text-[11px] text-red-600 font-medium mt-1 flex items-center gap-1">
              <XCircle className="w-3.5 h-3.5" /> Consecutive failures
            </div>
          </div>
          <div className="w-12 h-12 rounded-xl bg-red-50 text-red-600 flex items-center justify-center">
            <AlertCircle className="w-6 h-6" />
          </div>
        </div>
      </div>

      {/* SECTION A: API Performance Overview */}
      <div className="bg-white p-6 rounded-2xl border border-slate-200/80 shadow-sm">
        <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3 mb-6">
          <div>
            <h2 className="text-sm font-bold text-slate-900 flex items-center gap-2">
              <TrendingUp className="w-4 h-4 text-blue-600" />
              API Performance Overview
            </h2>
            <p className="text-xs text-slate-500 mt-0.5">Average latency trend across all active endpoints</p>
          </div>

          {/* Time range selector */}
          <div className="flex items-center p-1 bg-slate-100 rounded-xl text-xs font-semibold">
            {['1h', '24h', '7d'].map((range) => (
              <button
                key={range}
                onClick={() => setPerfRange(range)}
                className={`px-3 py-1 rounded-lg transition ${
                  perfRange === range
                    ? 'bg-white text-blue-600 shadow-sm font-bold'
                    : 'text-slate-600 hover:text-slate-900'
                }`}
              >
                Last {range.toUpperCase()}
              </button>
            ))}
          </div>
        </div>

        <div className="h-64 w-full">
          {chartData.length === 0 ? (
            <div className="h-full flex items-center justify-center text-xs text-slate-400">
              No historical metrics collected yet. Probing active monitors...
            </div>
          ) : (
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={chartData} margin={{ top: 10, right: 16, left: 4, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#E2E8F0" />
                <XAxis 
                  dataKey="timestamp" 
                  tick={{ fontSize: 11, fill: '#64748B' }} 
                  axisLine={{ stroke: '#CBD5E1' }}
                  tickLine={false}
                />
                <YAxis 
                  width={60}
                  tick={{ fontSize: 11, fill: '#64748B' }} 
                  axisLine={false} 
                  tickLine={false}
                  unit="ms"
                />
                <Tooltip
                  contentStyle={{
                    backgroundColor: '#FFFFFF',
                    borderRadius: '12px',
                    border: '1px solid #E2E8F0',
                    boxShadow: '0 4px 6px -1px rgb(0 0 0 / 0.1)',
                    fontSize: '12px',
                  }}
                  formatter={(val) => [`${val} ms`, 'Avg Latency']}
                  labelFormatter={(lbl) => `Time: ${lbl}`}
                />
                <Line 
                  type="monotone" 
                  dataKey="avgResponseTimeMs" 
                  stroke="#2563EB" 
                  strokeWidth={2.5}
                  dot={false}
                  activeDot={{ r: 5, fill: '#2563EB', stroke: '#DBEAFE', strokeWidth: 3 }}
                />
              </LineChart>
            </ResponsiveContainer>
          )}
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* SECTION B: API Status Overview (2 Columns) */}
        <div className="lg:col-span-2 bg-white rounded-2xl border border-slate-200/80 shadow-sm overflow-hidden flex flex-col">
          <div className="p-5 border-b border-slate-100 flex items-center justify-between">
            <div>
              <h2 className="text-sm font-bold text-slate-900">API Status Overview</h2>
              <p className="text-xs text-slate-500 mt-0.5">Fleet health, endpoint targets, and real-time latency</p>
            </div>
            <Link to="/monitors" className="text-xs font-semibold text-blue-600 hover:text-blue-700 flex items-center gap-1">
              Manage APIs <ArrowUpRight className="w-3.5 h-3.5" />
            </Link>
          </div>

          <div className="overflow-x-auto flex-1">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="bg-slate-50/75 border-b border-slate-100 text-[11px] font-bold text-slate-500 uppercase tracking-wider">
                  <th className="py-3 px-4">API Name</th>
                  <th className="py-3 px-4">Endpoint</th>
                  <th className="py-3 px-4">Status</th>
                  <th className="py-3 px-4">Latency</th>
                  <th className="py-3 px-4">Last Checked</th>
                  <th className="py-3 px-4 text-right">Action</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 text-xs">
                {monitors.length === 0 ? (
                  <tr>
                    <td colSpan="6" className="py-8 text-center text-slate-400">
                      No APIs registered yet. Click "Add Monitor" to start tracking.
                    </td>
                  </tr>
                ) : (
                  monitors.map((m) => (
                    <tr key={m.id} className="hover:bg-slate-50/60 transition">
                      <td className="py-3 px-4 font-semibold text-slate-900 whitespace-nowrap">
                        {m.name}
                      </td>
                      <td className="py-3 px-4 text-slate-500 font-mono text-[11px] max-w-[200px] truncate" title={m.endpointUrl}>
                        {m.endpointUrl}
                      </td>
                      <td className="py-3 px-4 whitespace-nowrap">
                        <StatusBadge status={m.currentStatus} />
                      </td>
                      <td className="py-3 px-4 whitespace-nowrap font-medium text-slate-700">
                        {m.lastResponseTimeMs ? `${m.lastResponseTimeMs} ms` : '—'}
                      </td>
                      <td className="py-3 px-4 text-slate-400 whitespace-nowrap">
                        {m.lastChecked ? new Date(m.lastChecked).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' }) : 'Pending'}
                      </td>
                      <td className="py-3 px-4 text-right whitespace-nowrap">
                        <button
                          onClick={() => navigate(`/monitors/${m.id}`)}
                          className="px-2.5 py-1 text-xs font-semibold text-blue-600 bg-blue-50 hover:bg-blue-100 rounded-lg transition"
                        >
                          View Details
                        </button>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>

        {/* SECTION C: Recent Incidents (1 Column) */}
        <div className="bg-white rounded-2xl border border-slate-200/80 shadow-sm flex flex-col">
          <div className="p-5 border-b border-slate-100 flex items-center justify-between">
            <div>
              <h2 className="text-sm font-bold text-slate-900">Recent Incidents</h2>
              <p className="text-xs text-slate-500 mt-0.5">Latest service disruptions</p>
            </div>
            <Link to="/incidents" className="text-xs font-semibold text-blue-600 hover:text-blue-700 flex items-center gap-1">
              View All <ArrowUpRight className="w-3.5 h-3.5" />
            </Link>
          </div>

          <div className="p-4 flex-1 space-y-3">
            {incidents.length === 0 ? (
              <div className="h-48 flex flex-col items-center justify-center text-center p-4">
                <CheckCircle2 className="w-8 h-8 text-emerald-500 mb-2" />
                <span className="text-xs font-bold text-slate-800">All Systems Operational</span>
                <span className="text-[11px] text-slate-400 mt-0.5">No open incidents detected</span>
              </div>
            ) : (
              incidents.slice(0, 3).map((inc) => (
                <div
                  key={inc.id}
                  onClick={() => navigate(`/incidents/${inc.id}`)}
                  className="p-3.5 rounded-xl border border-slate-100 bg-slate-50/50 hover:bg-slate-50 hover:border-slate-200 cursor-pointer transition"
                >
                  <div className="flex items-center justify-between gap-2 mb-1.5">
                    <span className="text-[11px] font-mono font-bold text-slate-600">{inc.incidentCode}</span>
                    <SeverityBadge severity={inc.severity} />
                  </div>
                  <div className="text-xs font-semibold text-slate-900 line-clamp-1">{inc.title}</div>
                  <div className="text-[11px] text-slate-500 mt-0.5">Affected: {inc.apiName}</div>
                  <div className="mt-2 pt-2 border-t border-slate-200/60 flex items-center justify-between text-[11px]">
                    <IncidentStatusBadge status={inc.status} />
                    <span className="text-slate-400">
                      {inc.createdAt ? new Date(inc.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }) : ''}
                    </span>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
