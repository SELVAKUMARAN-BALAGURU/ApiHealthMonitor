import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { 
  Activity, 
  Plus, 
  Search, 
  Play, 
  Pause, 
  Edit3, 
  Trash2, 
  ExternalLink, 
  RefreshCw,
  Clock,
  Zap,
  AlertCircle
} from 'lucide-react';
import api from '../api/client';
import StatusBadge from '../components/StatusBadge';
import AddMonitorModal from '../components/AddMonitorModal';
import { useWebSocket } from '../context/WebSocketContext';

export default function MonitorsPage() {
  const navigate = useNavigate();
  const { latestMonitor } = useWebSocket();

  const [monitors, setMonitors] = useState([]);
  const [loading, setLoading] = useState(true);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [searchTerm, setSearchTerm] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [editingMonitor, setEditingMonitor] = useState(null);
  const [actionInProgress, setActionInProgress] = useState(null);

  const filterTabs = [
    { label: 'All', value: 'ALL' },
    { label: 'Operational', value: 'OPERATIONAL' },
    { label: 'Degraded', value: 'DEGRADED' },
    { label: 'Down', value: 'DOWN' },
    { label: 'Paused', value: 'PAUSED' },
  ];

  useEffect(() => {
    loadMonitors();
  }, [statusFilter]);

  // Refresh table when WebSocket reports a check update
  useEffect(() => {
    if (latestMonitor) {
      setMonitors(prev => prev.map(m => {
        if (m.id === latestMonitor.id) {
          return {
            ...m,
            currentStatus: latestMonitor.currentStatus,
            lastResponseTimeMs: latestMonitor.lastResponseTimeMs,
            lastChecked: latestMonitor.lastChecked,
            consecutiveFailures: latestMonitor.consecutiveFailures
          };
        }
        return m;
      }));
    }
  }, [latestMonitor]);

  const loadMonitors = async () => {
    setLoading(true);
    try {
      const url = statusFilter === 'ALL' 
        ? '/api/monitors' 
        : `/api/monitors?status=${statusFilter}`;
      const res = await api.get(url);
      setMonitors(res.data || []);
    } catch (e) {
      console.error('Failed to load monitors', e);
    } finally {
      setLoading(false);
    }
  };

  const handlePauseResume = async (monitor) => {
    setActionInProgress(monitor.id);
    try {
      if (monitor.isActive) {
        await api.patch(`/api/monitors/${monitor.id}/pause`);
      } else {
        await api.patch(`/api/monitors/${monitor.id}/resume`);
      }
      loadMonitors();
    } catch (e) {
      alert('Failed to update monitor state: ' + (e.response?.data?.error || e.message));
    } finally {
      setActionInProgress(null);
    }
  };

  const handleDelete = async (id, name) => {
    if (!window.confirm(`Are you sure you want to permanently delete monitor "${name}"? This will also remove its check history.`)) {
      return;
    }
    setActionInProgress(id);
    try {
      await api.delete(`/api/monitors/${id}`);
      loadMonitors();
    } catch (e) {
      alert('Failed to delete monitor: ' + (e.response?.data?.error || e.message));
    } finally {
      setActionInProgress(null);
    }
  };

  const handleTestNow = async (id) => {
    setActionInProgress(id);
    try {
      const res = await api.post(`/api/monitors/${id}/test`);
      alert(`Manual check complete!\nStatus: ${res.data.status}\nHTTP Code: ${res.data.httpStatusCode}\nLatency: ${res.data.responseTimeMs}ms`);
      loadMonitors();
    } catch (e) {
      alert('Test check failed: ' + (e.response?.data?.error || e.message));
    } finally {
      setActionInProgress(null);
    }
  };

  const filteredMonitors = monitors.filter(m => {
    if (!searchTerm) return true;
    const term = searchTerm.toLowerCase();
    return m.name.toLowerCase().includes(term) || m.endpointUrl.toLowerCase().includes(term);
  });

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-xl font-bold text-slate-900 tracking-tight">API Monitors</h1>
          <p className="text-xs text-slate-500 mt-0.5">Fleet health, automated checks, and performance tracking</p>
        </div>
        <div className="flex items-center gap-2">
          <button
            onClick={() => {
              setEditingMonitor(null);
              setModalOpen(true);
            }}
            className="flex items-center gap-2 px-3.5 py-2 text-xs font-semibold text-white bg-blue-600 hover:bg-blue-700 rounded-xl shadow-sm transition"
          >
            <Plus className="w-4 h-4" />
            <span>Add New Monitor</span>
          </button>
        </div>
      </div>

      {/* Filters and Search Bar */}
      <div className="bg-white p-4 rounded-2xl border border-slate-200/80 shadow-sm flex flex-col md:flex-row items-center justify-between gap-4">
        {/* Status filter tabs */}
        <div className="flex items-center gap-1 overflow-x-auto w-full md:w-auto pb-1 md:pb-0">
          {filterTabs.map(tab => (
            <button
              key={tab.value}
              onClick={() => setStatusFilter(tab.value)}
              className={`px-3 py-1.5 rounded-xl text-xs font-semibold whitespace-nowrap transition ${
                statusFilter === tab.value
                  ? 'bg-blue-50 text-blue-600 border border-blue-200 shadow-sm'
                  : 'text-slate-600 hover:bg-slate-50 border border-transparent'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>

        {/* Search Input */}
        <div className="relative w-full md:w-72">
          <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
          <input
            type="text"
            placeholder="Search by API name or URL..."
            value={searchTerm}
            onChange={e => setSearchTerm(e.target.value)}
            className="w-full pl-9 pr-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600 focus:border-transparent"
          />
        </div>
      </div>

      {/* Monitors Table */}
      <div className="bg-white rounded-2xl border border-slate-200/80 shadow-sm overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left border-collapse">
            <thead>
              <tr className="bg-slate-50/75 border-b border-slate-100 text-[11px] font-bold text-slate-500 uppercase tracking-wider">
                <th className="py-3.5 px-4">API Name</th>
                <th className="py-3.5 px-4">Endpoint URL</th>
                <th className="py-3.5 px-4">HTTP Method</th>
                <th className="py-3.5 px-4">Status</th>
                <th className="py-3.5 px-4">Response Time</th>
                <th className="py-3.5 px-4">Last Checked</th>
                <th className="py-3.5 px-4 text-right">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 text-xs">
              {loading ? (
                <tr>
                  <td colSpan="7" className="py-12 text-center text-slate-400">
                    <RefreshCw className="w-5 h-5 animate-spin mx-auto text-blue-600 mb-2" />
                    <span>Loading registered API monitors...</span>
                  </td>
                </tr>
              ) : filteredMonitors.length === 0 ? (
                <tr>
                  <td colSpan="7" className="py-12 text-center text-slate-400">
                    <Activity className="w-6 h-6 mx-auto text-slate-300 mb-2" />
                    <p className="font-semibold text-slate-700">No API monitors found</p>
                    <p className="text-[11px] mt-0.5">Try selecting another filter or register a new endpoint.</p>
                  </td>
                </tr>
              ) : (
                filteredMonitors.map(m => (
                  <tr key={m.id} className="hover:bg-slate-50/70 transition">
                    <td className="py-3.5 px-4 font-semibold text-slate-900 whitespace-nowrap">
                      <div className="flex items-center gap-2">
                        <span>{m.name}</span>
                        {!m.isActive && (
                          <span className="text-[10px] px-1.5 py-0.2 bg-slate-100 text-slate-500 rounded font-normal">
                            Paused
                          </span>
                        )}
                      </div>
                    </td>
                    <td className="py-3.5 px-4 text-slate-500 font-mono text-[11px] max-w-[240px] truncate" title={m.endpointUrl}>
                      {m.endpointUrl}
                    </td>
                    <td className="py-3.5 px-4 whitespace-nowrap">
                      <span className="px-2 py-0.5 rounded font-mono text-[11px] font-bold bg-slate-100 text-slate-700 border border-slate-200">
                        {m.httpMethod}
                      </span>
                    </td>
                    <td className="py-3.5 px-4 whitespace-nowrap">
                      <StatusBadge status={m.isActive ? m.currentStatus : 'PAUSED'} />
                    </td>
                    <td className="py-3.5 px-4 whitespace-nowrap font-medium text-slate-700">
                      {m.lastResponseTimeMs ? `${m.lastResponseTimeMs} ms` : '—'}
                    </td>
                    <td className="py-3.5 px-4 text-slate-400 whitespace-nowrap">
                      {m.lastChecked 
                        ? new Date(m.lastChecked).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' })
                        : 'Never'
                      }
                    </td>
                    <td className="py-3.5 px-4 text-right whitespace-nowrap">
                      <div className="flex items-center justify-end gap-1.5">
                        {/* Test Now */}
                        <button
                          onClick={() => handleTestNow(m.id)}
                          disabled={actionInProgress === m.id}
                          title="Trigger immediate health check"
                          className="p-1.5 text-slate-500 hover:text-blue-600 hover:bg-blue-50 rounded-lg transition"
                        >
                          <Zap className="w-4 h-4" />
                        </button>

                        {/* View Details */}
                        <button
                          onClick={() => navigate(`/monitors/${m.id}`)}
                          title="View API Details & History"
                          className="p-1.5 text-slate-500 hover:text-blue-600 hover:bg-blue-50 rounded-lg transition"
                        >
                          <ExternalLink className="w-4 h-4" />
                        </button>

                        {/* Edit */}
                        <button
                          onClick={() => {
                            setEditingMonitor(m);
                            setModalOpen(true);
                          }}
                          title="Edit Monitor"
                          className="p-1.5 text-slate-500 hover:text-blue-600 hover:bg-blue-50 rounded-lg transition"
                        >
                          <Edit3 className="w-4 h-4" />
                        </button>

                        {/* Pause / Resume */}
                        <button
                          onClick={() => handlePauseResume(m)}
                          disabled={actionInProgress === m.id}
                          title={m.isActive ? 'Pause Monitoring' : 'Resume Monitoring'}
                          className={`p-1.5 rounded-lg transition ${
                            m.isActive 
                              ? 'text-amber-500 hover:text-amber-700 hover:bg-amber-50'
                              : 'text-emerald-500 hover:text-emerald-700 hover:bg-emerald-50'
                          }`}
                        >
                          {m.isActive ? <Pause className="w-4 h-4" /> : <Play className="w-4 h-4" />}
                        </button>

                        {/* Delete */}
                        <button
                          onClick={() => handleDelete(m.id, m.name)}
                          disabled={actionInProgress === m.id}
                          title="Delete Monitor"
                          className="p-1.5 text-slate-400 hover:text-red-600 hover:bg-red-50 rounded-lg transition"
                        >
                          <Trash2 className="w-4 h-4" />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Add / Edit Monitor Modal */}
      <AddMonitorModal
        isOpen={modalOpen}
        onClose={() => {
          setModalOpen(false);
          setEditingMonitor(null);
        }}
        onCreated={loadMonitors}
        initialData={editingMonitor}
      />
    </div>
  );
}
