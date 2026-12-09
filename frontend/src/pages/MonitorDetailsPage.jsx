import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { 
  Activity, 
  ArrowLeft, 
  Pause, 
  Play, 
  Edit3, 
  Zap, 
  Clock, 
  CheckCircle2, 
  XCircle, 
  AlertTriangle, 
  Calendar, 
  Globe, 
  ChevronLeft, 
  ChevronRight,
  RefreshCw,
  ShieldCheck,
  TrendingUp,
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
import AddMonitorModal from '../components/AddMonitorModal';
import { useWebSocket } from '../context/WebSocketContext';

export default function MonitorDetailsPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { latestMonitor } = useWebSocket();

  const [monitor, setMonitor] = useState(null);
  const [analytics, setAnalytics] = useState(null);
  const [historyPage, setHistoryPage] = useState({ content: [], totalPages: 0, number: 0, totalElements: 0 });
  const [incidents, setIncidents] = useState([]);
  const [currentPage, setCurrentPage] = useState(0);
  const [timeRange, setTimeRange] = useState('24h');
  const [loading, setLoading] = useState(true);
  const [editModalOpen, setEditModalOpen] = useState(false);
  const [testing, setTesting] = useState(false);

  useEffect(() => {
    loadMonitor();
    loadIncidents();
  }, [id]);

  useEffect(() => {
    loadAnalytics();
  }, [id, timeRange]);

  useEffect(() => {
    loadHistory(currentPage);
  }, [id, currentPage]);

  // If a check for this monitor arrives via WebSocket, update state
  useEffect(() => {
    if (latestMonitor && String(latestMonitor.id) === String(id)) {
      setMonitor(prev => prev ? {
        ...prev,
        currentStatus: latestMonitor.currentStatus,
        lastResponseTimeMs: latestMonitor.lastResponseTimeMs,
        lastChecked: latestMonitor.lastChecked,
        consecutiveFailures: latestMonitor.consecutiveFailures
      } : prev);
      loadAnalytics();
      loadHistory(0);
    }
  }, [latestMonitor, id]);

  const loadMonitor = async () => {
    try {
      const res = await api.get(`/api/monitors/${id}`);
      setMonitor(res.data);
    } catch (e) {
      console.error('Failed to load monitor details', e);
    } finally {
      setLoading(false);
    }
  };

  const loadAnalytics = async () => {
    try {
      const res = await api.get(`/api/monitors/${id}/analytics?timeRange=${timeRange}`);
      setAnalytics(res.data);
    } catch (e) {
      console.error('Failed to load analytics', e);
    }
  };

  const loadHistory = async (page) => {
    try {
      const res = await api.get(`/api/monitors/${id}/history?page=${page}&size=10`);
      setHistoryPage(res.data);
    } catch (e) {
      console.error('Failed to load check history', e);
    }
  };

  const loadIncidents = async () => {
    try {
      const res = await api.get(`/api/monitors/${id}/incidents`);
      setIncidents(res.data || []);
    } catch (e) {
      console.error('Failed to load incidents', e);
    }
  };

  const handlePauseResume = async () => {
    if (!monitor) return;
    try {
      if (monitor.isActive) {
        await api.patch(`/api/monitors/${id}/pause`);
      } else {
        await api.patch(`/api/monitors/${id}/resume`);
      }
      loadMonitor();
    } catch (e) {
      alert('Action failed: ' + (e.response?.data?.error || e.message));
    }
  };

  const handleTestNow = async () => {
    setTesting(true);
    try {
      const res = await api.post(`/api/monitors/${id}/test`);
      alert(`Manual probe complete!\nStatus: ${res.data.status}\nHTTP Code: ${res.data.httpStatusCode}\nLatency: ${res.data.responseTimeMs}ms`);
      loadMonitor();
      loadAnalytics();
      loadHistory(0);
    } catch (e) {
      alert('Probe failed: ' + (e.response?.data?.error || e.message));
    } finally {
      setTesting(false);
    }
  };

  if (loading) {
    return (
      <div className="py-20 flex flex-col items-center justify-center text-slate-400">
        <RefreshCw className="w-6 h-6 animate-spin text-blue-600 mb-2" />
        <span className="text-xs">Loading monitor metrics and audit logs...</span>
      </div>
    );
  }

  if (!monitor) {
    return (
      <div className="py-16 text-center">
        <AlertTriangle className="w-8 h-8 mx-auto text-amber-500 mb-2" />
        <h2 className="text-sm font-bold text-slate-800">Monitor Not Found</h2>
        <p className="text-xs text-slate-500 mt-1">This endpoint may have been removed or you lack permission.</p>
        <Link to="/monitors" className="mt-4 inline-block px-4 py-2 text-xs font-semibold bg-blue-600 text-white rounded-xl">
          Back to Monitors
        </Link>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Back button & Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div className="flex items-center gap-3">
          <button
            onClick={() => navigate('/monitors')}
            className="p-2 text-slate-500 hover:text-slate-800 hover:bg-slate-100 rounded-xl transition"
          >
            <ArrowLeft className="w-5 h-5" />
          </button>
          <div>
            <div className="flex items-center gap-3">
              <h1 className="text-xl font-bold text-slate-900 tracking-tight">{monitor.name}</h1>
              <StatusBadge status={monitor.isActive ? monitor.currentStatus : 'PAUSED'} />
            </div>
            <p className="text-xs text-slate-500 font-mono mt-0.5">{monitor.endpointUrl}</p>
          </div>
        </div>

        {/* Action Buttons */}
        <div className="flex items-center gap-2">
          <button
            onClick={handleTestNow}
            disabled={testing}
            className="flex items-center gap-1.5 px-3 py-1.5 text-xs font-semibold text-slate-700 bg-white border border-slate-200 rounded-xl hover:bg-slate-50 shadow-sm transition disabled:opacity-50"
          >
            <Zap className={`w-3.5 h-3.5 ${testing ? 'animate-spin text-blue-600' : 'text-amber-500'}`} />
            <span>{testing ? 'Testing...' : 'Check Now'}</span>
          </button>
          <button
            onClick={() => setEditModalOpen(true)}
            className="flex items-center gap-1.5 px-3 py-1.5 text-xs font-semibold text-slate-700 bg-white border border-slate-200 rounded-xl hover:bg-slate-50 shadow-sm transition"
          >
            <Edit3 className="w-3.5 h-3.5 text-slate-500" />
            <span>Edit</span>
          </button>
          <button
            onClick={handlePauseResume}
            className={`flex items-center gap-1.5 px-3 py-1.5 text-xs font-semibold rounded-xl shadow-sm transition ${
              monitor.isActive
                ? 'bg-amber-50 text-amber-700 border border-amber-200 hover:bg-amber-100'
                : 'bg-emerald-600 text-white hover:bg-emerald-700'
            }`}
          >
            {monitor.isActive ? <Pause className="w-3.5 h-3.5" /> : <Play className="w-3.5 h-3.5" />}
            <span>{monitor.isActive ? 'Pause Monitor' : 'Resume Monitor'}</span>
          </button>
        </div>
      </div>

      {/* SECTION A: API Information Card */}
      <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-sm">
        <h2 className="text-xs font-bold text-slate-400 uppercase tracking-wider mb-4">API Configuration & Target</h2>
        <div className="grid grid-cols-2 md:grid-cols-4 lg:grid-cols-6 gap-4 text-xs">
          <div>
            <span className="text-slate-400 block mb-1">HTTP Method</span>
            <span className="px-2 py-0.5 rounded font-mono font-bold bg-slate-100 text-slate-700">
              {monitor.httpMethod}
            </span>
          </div>

          <div>
            <span className="text-slate-400 block mb-1">Expected Status</span>
            <span className="font-mono font-semibold text-emerald-600">{monitor.expectedStatus || 200}</span>
          </div>

          <div>
            <span className="text-slate-400 block mb-1">Monitoring Interval</span>
            <span className="font-semibold text-slate-700">{monitor.intervalSeconds}s</span>
          </div>

          <div>
            <span className="text-slate-400 block mb-1">Timeout SLA</span>
            <span className="font-semibold text-slate-700">{monitor.timeoutSeconds}s</span>
          </div>

          <div>
            <span className="text-slate-400 block mb-1">Last Checked</span>
            <span className="font-semibold text-slate-700">
              {monitor.lastChecked ? new Date(monitor.lastChecked).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' }) : 'Never'}
            </span>
          </div>

          <div>
            <span className="text-slate-400 block mb-1">Created Date</span>
            <span className="font-semibold text-slate-700">
              {monitor.createdAt ? new Date(monitor.createdAt).toLocaleDateString() : '—'}
            </span>
          </div>
        </div>
      </div>

      {/* SECTION B: Performance Summary (4 Cards) */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {/* Card 1: Uptime % */}
        <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-sm">
          <div className="flex items-center justify-between text-xs text-slate-400">
            <span>Uptime Percentage</span>
            <ShieldCheck className="w-4 h-4 text-emerald-500" />
          </div>
          <div className="text-2xl font-bold text-slate-900 mt-2">
            {analytics?.uptimePercentage != null ? `${analytics.uptimePercentage}%` : '100%'}
          </div>
          <p className="text-[11px] text-slate-400 mt-1">Evaluated across selected window</p>
        </div>

        {/* Card 2: Average Latency */}
        <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-sm">
          <div className="flex items-center justify-between text-xs text-slate-400">
            <span>Average Latency</span>
            <Clock className="w-4 h-4 text-blue-500" />
          </div>
          <div className="text-2xl font-bold text-blue-600 mt-2">
            {analytics?.averageResponseTime != null ? `${Math.round(analytics.averageResponseTime)} ms` : '—'}
          </div>
          <p className="text-[11px] text-slate-400 mt-1">SLA Threshold: {monitor.latencyThreshold}ms</p>
        </div>

        {/* Card 3: Total Health Checks */}
        <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-sm">
          <div className="flex items-center justify-between text-xs text-slate-400">
            <span>Total Health Checks</span>
            <Activity className="w-4 h-4 text-slate-400" />
          </div>
          <div className="text-2xl font-bold text-slate-900 mt-2">
            {analytics?.totalChecks != null ? analytics.totalChecks : 0}
          </div>
          <p className="text-[11px] text-slate-400 mt-1">Automated execution runs</p>
        </div>

        {/* Card 4: Failed Checks */}
        <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-sm">
          <div className="flex items-center justify-between text-xs text-slate-400">
            <span>Failed Checks</span>
            <XCircle className="w-4 h-4 text-red-500" />
          </div>
          <div className="text-2xl font-bold text-red-600 mt-2">
            {analytics?.failedChecks != null ? analytics.failedChecks : 0}
          </div>
          <p className="text-[11px] text-slate-400 mt-1">Failures / timeout errors</p>
        </div>
      </div>

      {/* SECTION C: Response Time Chart */}
      <div className="bg-white p-6 rounded-2xl border border-slate-200/80 shadow-sm">
        <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3 mb-6">
          <div>
            <h2 className="text-sm font-bold text-slate-900 flex items-center gap-2">
              <TrendingUp className="w-4 h-4 text-blue-600" />
              Response Time Over Time
            </h2>
            <p className="text-xs text-slate-500 mt-0.5">Continuous latency trend vs SLA latency threshold</p>
          </div>

          {/* Time range selector */}
          <div className="flex items-center p-1 bg-slate-100 rounded-xl text-xs font-semibold">
            {['1h', '24h', '7d', '30d'].map((range) => (
              <button
                key={range}
                onClick={() => setTimeRange(range)}
                className={`px-3 py-1 rounded-lg transition ${
                  timeRange === range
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
          {!analytics?.historyPoints || analytics.historyPoints.length === 0 ? (
            <div className="h-full flex items-center justify-center text-xs text-slate-400">
              No historical data points in this time range.
            </div>
          ) : (
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={analytics.historyPoints} margin={{ top: 10, right: 16, left: 4, bottom: 0 }}>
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
                  formatter={(val) => [`${val} ms`, 'Response Time']}
                />
                <Line 
                  type="monotone" 
                  dataKey="responseTimeMs" 
                  stroke="#2563EB" 
                  strokeWidth={2.5}
                  dot={{ r: 2, fill: '#2563EB' }}
                  activeDot={{ r: 5, fill: '#2563EB', stroke: '#DBEAFE', strokeWidth: 3 }}
                />
              </LineChart>
            </ResponsiveContainer>
          )}
        </div>
      </div>

      {/* SECTION D: Monitoring History Table with Pagination */}
      <div className="bg-white rounded-2xl border border-slate-200/80 shadow-sm overflow-hidden">
        <div className="p-5 border-b border-slate-100 flex items-center justify-between">
          <div>
            <h2 className="text-sm font-bold text-slate-900">Monitoring History</h2>
            <p className="text-xs text-slate-500 mt-0.5">Audit log of individual health check executions</p>
          </div>
          <span className="text-xs text-slate-400">Total {historyPage.totalElements} records</span>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left border-collapse">
            <thead>
              <tr className="bg-slate-50/75 border-b border-slate-100 text-[11px] font-bold text-slate-500 uppercase tracking-wider">
                <th className="py-3 px-4">Check Timestamp</th>
                <th className="py-3 px-4">Status Code</th>
                <th className="py-3 px-4">Monitoring Status</th>
                <th className="py-3 px-4">Response Time</th>
                <th className="py-3 px-4">Error / Diagnosis</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 text-xs">
              {historyPage.content.length === 0 ? (
                <tr>
                  <td colSpan="5" className="py-8 text-center text-slate-400">
                    No execution checks logged yet. Checks run according to the {monitor.intervalSeconds}s interval.
                  </td>
                </tr>
              ) : (
                historyPage.content.map((item) => (
                  <tr key={item.id} className="hover:bg-slate-50/70 transition">
                    <td className="py-3 px-4 text-slate-600 font-mono text-[11px] whitespace-nowrap">
                      {new Date(item.checkedAt).toLocaleString()}
                    </td>
                    <td className="py-3 px-4 whitespace-nowrap">
                      <span className={`px-2 py-0.5 rounded font-mono text-[11px] font-bold ${
                        item.httpStatusCode && item.httpStatusCode >= 200 && item.httpStatusCode < 300
                          ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                          : 'bg-red-50 text-red-700 border border-red-200'
                      }`}>
                        {item.httpStatusCode || 'ERR'}
                      </span>
                    </td>
                    <td className="py-3 px-4 whitespace-nowrap">
                      <StatusBadge status={item.status} />
                    </td>
                    <td className="py-3 px-4 whitespace-nowrap font-medium text-slate-700">
                      {item.responseTimeMs ? `${item.responseTimeMs} ms` : '—'}
                    </td>
                    <td className="py-3 px-4 text-slate-500 max-w-xs truncate" title={item.errorMessage}>
                      {item.errorMessage || <span className="text-emerald-600 font-medium">OK (SLA satisfied)</span>}
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        {/* Pagination controls */}
        {historyPage.totalPages > 1 && (
          <div className="p-4 border-t border-slate-100 flex items-center justify-between text-xs text-slate-600">
            <div>
              Page <span className="font-semibold">{historyPage.number + 1}</span> of{' '}
              <span className="font-semibold">{historyPage.totalPages}</span>
            </div>
            <div className="flex items-center gap-2">
              <button
                disabled={currentPage === 0}
                onClick={() => setCurrentPage(p => Math.max(0, p - 1))}
                className="p-1.5 border border-slate-200 rounded-lg hover:bg-slate-50 disabled:opacity-40 transition"
              >
                <ChevronLeft className="w-4 h-4" />
              </button>
              <button
                disabled={currentPage >= historyPage.totalPages - 1}
                onClick={() => setCurrentPage(p => p + 1)}
                className="p-1.5 border border-slate-200 rounded-lg hover:bg-slate-50 disabled:opacity-40 transition"
              >
                <ChevronRight className="w-4 h-4" />
              </button>
            </div>
          </div>
        )}
      </div>

      {/* SECTION E: Recent Incidents for this API */}
      <div className="bg-white rounded-2xl border border-slate-200/80 shadow-sm overflow-hidden">
        <div className="p-5 border-b border-slate-100 flex items-center justify-between">
          <div>
            <h2 className="text-sm font-bold text-slate-900">Incident History</h2>
            <p className="text-xs text-slate-500 mt-0.5">Outages and SLA degradations registered for this API</p>
          </div>
        </div>

        <div className="p-4">
          {incidents.length === 0 ? (
            <div className="py-8 text-center text-xs text-slate-400 flex flex-col items-center">
              <CheckCircle2 className="w-6 h-6 text-emerald-500 mb-1.5" />
              <span className="font-semibold text-slate-700">Clean Incident Record</span>
              <span className="text-[11px] mt-0.5">No incidents recorded for this endpoint.</span>
            </div>
          ) : (
            <div className="space-y-3">
              {incidents.map((inc) => (
                <div
                  key={inc.id}
                  onClick={() => navigate(`/incidents/${inc.id}`)}
                  className="p-4 rounded-xl border border-slate-200 bg-slate-50/50 hover:bg-slate-50 cursor-pointer transition flex flex-col sm:flex-row sm:items-center justify-between gap-3"
                >
                  <div>
                    <div className="flex items-center gap-2">
                      <span className="font-mono font-bold text-xs text-slate-700">{inc.incidentCode}</span>
                      <SeverityBadge severity={inc.severity} />
                      <IncidentStatusBadge status={inc.status} />
                    </div>
                    <div className="text-xs font-semibold text-slate-900 mt-1">{inc.title}</div>
                    <div className="text-[11px] text-slate-400 mt-0.5">
                      Created: {new Date(inc.createdAt).toLocaleString()}
                    </div>
                  </div>
                  <div className="text-xs font-semibold text-blue-600 self-start sm:self-center">
                    Investigate &rarr;
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      {/* Edit Monitor Modal */}
      <AddMonitorModal
        isOpen={editModalOpen}
        onClose={() => setEditModalOpen(false)}
        onCreated={() => {
          loadMonitor();
          loadAnalytics();
        }}
        initialData={monitor}
      />
    </div>
  );
}
