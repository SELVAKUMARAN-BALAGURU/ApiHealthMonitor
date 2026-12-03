import React, { useState } from 'react';
import { X, ShieldAlert, Check } from 'lucide-react';
import api from '../api/client';

export default function AddMonitorModal({ isOpen, onClose, onCreated, initialData = null }) {
  const [formData, setFormData] = useState({
    name: initialData?.name || '',
    endpointUrl: initialData?.endpointUrl || '',
    httpMethod: initialData?.httpMethod || 'GET',
    expectedStatus: initialData?.expectedStatus || 200,
    intervalSeconds: initialData?.intervalSeconds || 60,
    timeoutSeconds: initialData?.timeoutSeconds || 5,
    latencyThreshold: initialData?.latencyThreshold || 1000,
    expectedKeyword: initialData?.expectedKeyword || '',
    headers: initialData?.headers || '',
    requestBody: initialData?.requestBody || '',
    authenticationType: initialData?.authenticationType || 'NONE',
    credentials: '',
  });

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  if (!isOpen) return null;

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      if (initialData?.id) {
        await api.put(`/api/monitors/${initialData.id}`, formData);
      } else {
        await api.post('/api/monitors', formData);
      }
      onCreated();
      onClose();
    } catch (err) {
      setError(err.response?.data?.error || err.response?.data?.message || 'Failed to save monitor. Please check your inputs.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 overflow-y-auto bg-slate-900/40 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="bg-white rounded-2xl border border-slate-200 shadow-xl max-w-2xl w-full overflow-hidden">
        {/* Header */}
        <div className="px-6 py-4 border-b border-slate-100 flex items-center justify-between">
          <div>
            <h3 className="text-base font-bold text-slate-900">
              {initialData?.id ? 'Edit API Monitor' : 'Add New API Monitor'}
            </h3>
            <p className="text-xs text-slate-500 mt-0.5">Configure continuous automated health probing and SLA alerts</p>
          </div>
          <button onClick={onClose} className="p-1.5 text-slate-400 hover:text-slate-600 rounded-lg hover:bg-slate-100">
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Form */}
        <form onSubmit={handleSubmit} className="p-6 space-y-4 max-h-[75vh] overflow-y-auto">
          {error && (
            <div className="p-3 bg-red-50 border border-red-200 text-red-700 text-xs rounded-xl flex items-center gap-2">
              <ShieldAlert className="w-4 h-4 shrink-0" />
              <span>{error}</span>
            </div>
          )}

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">API Service Name *</label>
              <input
                type="text"
                required
                value={formData.name}
                onChange={e => setFormData({ ...formData, name: e.target.value })}
                placeholder="e.g. Auth Microservice"
                className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600 focus:border-transparent"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">HTTP Method *</label>
              <select
                value={formData.httpMethod}
                onChange={e => setFormData({ ...formData, httpMethod: e.target.value })}
                className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600 focus:border-transparent bg-white"
              >
                <option value="GET">GET</option>
                <option value="POST">POST</option>
                <option value="PUT">PUT</option>
                <option value="DELETE">DELETE</option>
                <option value="PATCH">PATCH</option>
                <option value="HEAD">HEAD</option>
              </select>
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Endpoint Target URL *</label>
            <input
              type="url"
              required
              value={formData.endpointUrl}
              onChange={e => setFormData({ ...formData, endpointUrl: e.target.value })}
              placeholder="https://api.yourdomain.com/v1/health"
              className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600 focus:border-transparent font-mono"
            />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Expected Status *</label>
              <input
                type="number"
                required
                value={formData.expectedStatus}
                onChange={e => setFormData({ ...formData, expectedStatus: parseInt(e.target.value) || 200 })}
                className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600 focus:border-transparent"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Interval (Seconds) *</label>
              <input
                type="number"
                min="5"
                required
                value={formData.intervalSeconds}
                onChange={e => setFormData({ ...formData, intervalSeconds: parseInt(e.target.value) || 60 })}
                className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600 focus:border-transparent"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Timeout (Seconds) *</label>
              <input
                type="number"
                min="1"
                max="60"
                required
                value={formData.timeoutSeconds}
                onChange={e => setFormData({ ...formData, timeoutSeconds: parseInt(e.target.value) || 5 })}
                className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600 focus:border-transparent"
              />
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Latency SLA Threshold (ms)</label>
              <input
                type="number"
                value={formData.latencyThreshold}
                onChange={e => setFormData({ ...formData, latencyThreshold: parseInt(e.target.value) || 1000 })}
                placeholder="1000"
                className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600 focus:border-transparent"
              />
              <span className="text-[10px] text-slate-400">Response exceeding this triggers Degraded status</span>
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Expected Keyword (Optional)</label>
              <input
                type="text"
                value={formData.expectedKeyword}
                onChange={e => setFormData({ ...formData, expectedKeyword: e.target.value })}
                placeholder="e.g. UP or status:ok"
                className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600 focus:border-transparent"
              />
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Authentication Type</label>
              <select
                value={formData.authenticationType}
                onChange={e => setFormData({ ...formData, authenticationType: e.target.value })}
                className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600 focus:border-transparent bg-white"
              >
                <option value="NONE">None</option>
                <option value="BEARER_TOKEN">Bearer Token</option>
                <option value="API_KEY">API Key (X-API-Key)</option>
              </select>
            </div>

            {formData.authenticationType !== 'NONE' && (
              <div>
                <label className="block text-xs font-semibold text-slate-700 mb-1">Credentials / Token</label>
                <input
                  type="password"
                  value={formData.credentials}
                  onChange={e => setFormData({ ...formData, credentials: e.target.value })}
                  placeholder="Enter secret token"
                  className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600 focus:border-transparent"
                />
              </div>
            )}
          </div>

          {(formData.httpMethod === 'POST' || formData.httpMethod === 'PUT' || formData.httpMethod === 'PATCH') && (
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Request Body (JSON format)</label>
              <textarea
                rows="2"
                value={formData.requestBody}
                onChange={e => setFormData({ ...formData, requestBody: e.target.value })}
                placeholder='{"ping": "test"}'
                className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600 focus:border-transparent font-mono"
              ></textarea>
            </div>
          )}

          {/* Footer buttons */}
          <div className="pt-4 border-t border-slate-100 flex items-center justify-end gap-3">
            <button
              type="button"
              onClick={onClose}
              className="px-4 py-2 text-xs font-semibold text-slate-600 hover:bg-slate-100 rounded-xl transition"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={loading}
              className="px-5 py-2 text-xs font-semibold bg-blue-600 hover:bg-blue-700 text-white rounded-xl shadow-sm transition disabled:opacity-50"
            >
              {loading ? 'Saving...' : initialData?.id ? 'Update Monitor' : 'Save Monitor'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
