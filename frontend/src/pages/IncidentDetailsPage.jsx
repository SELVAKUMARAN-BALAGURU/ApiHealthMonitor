import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { 
  AlertTriangle, 
  ArrowLeft, 
  CheckCircle2, 
  Clock, 
  Send, 
  User, 
  ShieldAlert, 
  Radio, 
  MessageSquare, 
  GitCommit, 
  Activity, 
  RefreshCw,
  ExternalLink,
  ChevronRight
} from 'lucide-react';
import api from '../api/client';
import SeverityBadge from '../components/SeverityBadge';
import IncidentStatusBadge from '../components/IncidentStatusBadge';
import ResolveIncidentModal from '../components/ResolveIncidentModal';
import AiAnalysisCard from '../components/AiAnalysisCard';
import { useAuth } from '../context/AuthContext';
import { useWebSocket } from '../context/WebSocketContext';

export default function IncidentDetailsPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user } = useAuth();
  const { latestIncident } = useWebSocket();

  const [incident, setIncident] = useState(null);
  const [developers, setDevelopers] = useState([]);
  const [newComment, setNewComment] = useState('');
  const [loading, setLoading] = useState(true);
  const [commentSubmitting, setCommentSubmitting] = useState(false);
  const [resolveModalOpen, setResolveModalOpen] = useState(false);
  const [assigning, setAssigning] = useState(false);

  useEffect(() => {
    loadIncidentDetails();
    loadDevelopers();
  }, [id]);

  // If this incident gets updated via WebSocket, reload
  useEffect(() => {
    if (latestIncident && latestIncident.id === id) {
      loadIncidentDetails();
    }
  }, [latestIncident, id]);

  const loadIncidentDetails = async () => {
    try {
      const res = await api.get(`/api/incidents/${id}`);
      setIncident(res.data);
    } catch (e) {
      console.error('Failed to load incident details', e);
    } finally {
      setLoading(false);
    }
  };

  const loadDevelopers = async () => {
    try {
      const res = await api.get('/api/incidents/developers');
      setDevelopers(res.data || []);
    } catch (e) {
      console.error('Failed to load developers list', e);
    }
  };

  const handleAcknowledge = async () => {
    try {
      await api.post(`/api/incidents/${id}/acknowledge`);
      loadIncidentDetails();
    } catch (e) {
      alert('Failed to acknowledge: ' + (e.response?.data?.error || e.message));
    }
  };

  const handleStartInvestigation = async () => {
    try {
      await api.post(`/api/incidents/${id}/investigate`);
      loadIncidentDetails();
    } catch (e) {
      alert('Failed to start investigation: ' + (e.response?.data?.error || e.message));
    }
  };

  const handleAssignDeveloper = async (developerId) => {
    if (!developerId) return;
    setAssigning(true);
    try {
      await api.patch(`/api/incidents/${id}/assign`, { userId: developerId });
      loadIncidentDetails();
    } catch (e) {
      alert('Failed to assign developer: ' + (e.response?.data?.error || e.message));
    } finally {
      setAssigning(false);
    }
  };

  const handleAddComment = async (e) => {
    e.preventDefault();
    if (!newComment.trim()) return;

    setCommentSubmitting(true);
    try {
      await api.post(`/api/incidents/${id}/comments`, { comment: newComment.trim() });
      setNewComment('');
      loadIncidentDetails();
    } catch (e) {
      alert('Failed to add comment: ' + (e.response?.data?.error || e.message));
    } finally {
      setCommentSubmitting(false);
    }
  };

  if (loading) {
    return (
      <div className="py-20 flex flex-col items-center justify-center text-slate-400">
        <RefreshCw className="w-6 h-6 animate-spin text-blue-600 mb-2" />
        <span className="text-xs">Loading incident investigation details...</span>
      </div>
    );
  }

  if (!incident) {
    return (
      <div className="py-16 text-center">
        <AlertTriangle className="w-8 h-8 mx-auto text-amber-500 mb-2" />
        <h2 className="text-sm font-bold text-slate-800">Incident Not Found</h2>
        <p className="text-xs text-slate-500 mt-1">This incident record may not exist or has been archived.</p>
        <Link to="/incidents" className="mt-4 inline-block px-4 py-2 text-xs font-semibold bg-blue-600 text-white rounded-xl">
          Back to Incidents
        </Link>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Top Header & Navigation */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div className="flex items-center gap-3">
          <button
            onClick={() => navigate('/incidents')}
            className="p-2 text-slate-500 hover:text-slate-800 hover:bg-slate-100 rounded-xl transition"
          >
            <ArrowLeft className="w-5 h-5" />
          </button>
          <div>
            <div className="flex items-center gap-2">
              <span className="font-mono text-sm font-bold text-slate-700">{incident.incidentCode}</span>
              <SeverityBadge severity={incident.severity} />
              <IncidentStatusBadge status={incident.status} />
            </div>
            <h1 className="text-lg font-bold text-slate-900 tracking-tight mt-0.5">{incident.title}</h1>
          </div>
        </div>

        {/* SECTION F: Action Buttons */}
        <div className="flex items-center gap-2">
          {incident.status === 'OPEN' && (
            <button
              onClick={handleAcknowledge}
              className="px-3.5 py-1.5 text-xs font-semibold bg-amber-500 hover:bg-amber-600 text-white rounded-xl shadow-sm transition"
            >
              Acknowledge Incident
            </button>
          )}

          {(incident.status === 'OPEN' || incident.status === 'ACKNOWLEDGED') && (
            <button
              onClick={handleStartInvestigation}
              className="px-3.5 py-1.5 text-xs font-semibold bg-blue-600 hover:bg-blue-700 text-white rounded-xl shadow-sm transition"
            >
              Start Investigation
            </button>
          )}

          {incident.status !== 'RESOLVED' && (
            <button
              onClick={() => setResolveModalOpen(true)}
              className="px-3.5 py-1.5 text-xs font-semibold bg-emerald-600 hover:bg-emerald-700 text-white rounded-xl shadow-sm transition"
            >
              Resolve Incident
            </button>
          )}
        </div>
      </div>

      {/* Grid: Left Column (Info, Error, Timeline), Right Column (Assignment, Comments) */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Left Side (2 Columns) */}
        <div className="lg:col-span-2 space-y-6">
          {/* SECTION A: Incident Information */}
          <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-sm">
            <h2 className="text-xs font-bold text-slate-400 uppercase tracking-wider mb-4">Incident Information</h2>
            <div className="grid grid-cols-2 sm:grid-cols-3 gap-4 text-xs">
              <div>
                <span className="text-slate-400 block mb-1">Affected API</span>
                <Link to={`/monitors/${incident.apiId}`} className="font-semibold text-blue-600 hover:underline flex items-center gap-1">
                  {incident.apiName} <ExternalLink className="w-3 h-3" />
                </Link>
              </div>

              <div>
                <span className="text-slate-400 block mb-1">Severity Level</span>
                <SeverityBadge severity={incident.severity} />
              </div>

              <div>
                <span className="text-slate-400 block mb-1">Current Lifecycle</span>
                <IncidentStatusBadge status={incident.status} />
              </div>

              <div>
                <span className="text-slate-400 block mb-1">Created At</span>
                <span className="font-semibold text-slate-700">{new Date(incident.createdAt).toLocaleString()}</span>
              </div>

              <div>
                <span className="text-slate-400 block mb-1">Assigned Engineer</span>
                <span className="font-semibold text-slate-700">{incident.assignedUserName || 'Unassigned'}</span>
              </div>

              <div>
                <span className="text-slate-400 block mb-1">Resolution State</span>
                <span className={`font-semibold ${incident.resolvedAt ? 'text-emerald-600' : 'text-amber-600'}`}>
                  {incident.resolvedAt ? `Resolved (${new Date(incident.resolvedAt).toLocaleTimeString()})` : 'Active Outage'}
                </span>
              </div>
            </div>

            {incident.resolutionNote && (
              <div className="mt-4 p-3.5 bg-emerald-50/70 border border-emerald-200 rounded-xl text-xs">
                <span className="font-bold text-emerald-800 block mb-1">Resolution Post-Mortem Note:</span>
                <p className="text-emerald-900">{incident.resolutionNote}</p>
              </div>
            )}
          </div>

          {/* SECTION B: Error Information */}
          <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-sm">
            <h2 className="text-xs font-bold text-slate-400 uppercase tracking-wider mb-4 flex items-center gap-1.5">
              <ShieldAlert className="w-4 h-4 text-red-600" />
              Failure Diagnostics &amp; Health Checks
            </h2>

            <div className="space-y-3 text-xs">
              <div>
                <span className="text-slate-400 block mb-1">Endpoint Target</span>
                <div className="p-2.5 bg-slate-50 border border-slate-200 rounded-xl font-mono text-[11px] text-slate-800 break-all">
                  <span className="font-bold text-blue-600 mr-2">{incident.httpMethod}</span>
                  {incident.apiEndpoint}
                </div>
              </div>

              <div className="grid grid-cols-2 sm:grid-cols-4 gap-4 pt-1">
                <div>
                  <span className="text-slate-400 block mb-1">Expected HTTP Status</span>
                  <span className="font-mono font-semibold text-emerald-600">{incident.expectedStatus || 200}</span>
                </div>

                <div>
                  <span className="text-slate-400 block mb-1">Actual HTTP Status</span>
                  <span className="font-mono font-semibold text-red-600">{incident.actualStatus || 'ERR / Timeout'}</span>
                </div>

                <div>
                  <span className="text-slate-400 block mb-1">Response Latency</span>
                  <span className="font-semibold text-slate-700">{incident.responseTimeMs ? `${incident.responseTimeMs} ms` : 'N/A'}</span>
                </div>

                <div>
                  <span className="text-slate-400 block mb-1">Detected At</span>
                  <span className="font-semibold text-slate-700">{new Date(incident.createdAt).toLocaleTimeString()}</span>
                </div>
              </div>

              {incident.errorMessage && (
                <div className="mt-2">
                  <span className="text-slate-400 block mb-1">Diagnostic Error Message</span>
                  <div className="p-3 bg-red-50/60 border border-red-200 rounded-xl text-red-800 font-mono text-[11px]">
                    {incident.errorMessage}
                  </div>
                </div>
              )}
            </div>
          </div>

          {/* SECTION C: AI Root Cause Analysis */}
          <AiAnalysisCard incidentId={incident.id} />

          {/* SECTION D: Incident Timeline */}
          <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-sm">
            <h2 className="text-xs font-bold text-slate-400 uppercase tracking-wider mb-4 flex items-center gap-1.5">
              <Clock className="w-4 h-4 text-blue-600" />
              Incident Audit Timeline
            </h2>

            <div className="relative pl-6 space-y-6 before:absolute before:left-2 before:top-2 before:bottom-2 before:w-0.5 before:bg-slate-200">
              {(!incident.timeline || incident.timeline.length === 0) ? (
                <div className="text-xs text-slate-400">No events logged yet.</div>
              ) : (
                incident.timeline.map((event, idx) => (
                  <div key={event.id || idx} className="relative">
                    {/* Circle marker */}
                    <div className="absolute -left-6 top-0.5 w-4 h-4 rounded-full border-2 border-white bg-blue-600 shadow-sm flex items-center justify-center">
                      <div className="w-1.5 h-1.5 rounded-full bg-white"></div>
                    </div>

                    <div className="text-xs">
                      <div className="flex items-center justify-between">
                        <span className="font-bold text-slate-800">{event.eventType.replace(/_/g, ' ')}</span>
                        <span className="text-[11px] text-slate-400">
                          {new Date(event.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' })}
                        </span>
                      </div>
                      <p className="text-slate-600 mt-0.5">{event.description}</p>
                      {event.performedBy && (
                        <span className="text-[10px] text-slate-400 mt-1 block">By: {event.performedBy}</span>
                      )}
                    </div>
                  </div>
                ))
              )}
            </div>
          </div>
        </div>

        {/* Right Side (1 Column): Assignment & Comments */}
        <div className="space-y-6">
          {/* SECTION C: Assignment Card */}
          <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-sm">
            <h2 className="text-xs font-bold text-slate-400 uppercase tracking-wider mb-3 flex items-center gap-1.5">
              <User className="w-4 h-4 text-blue-600" />
              Developer Assignment
            </h2>
            <p className="text-xs text-slate-500 mb-3">Assign an on-call engineer to lead triage and remediation</p>

            <select
              value={incident.assignedUserId || ''}
              onChange={(e) => handleAssignDeveloper(e.target.value)}
              disabled={assigning || incident.status === 'RESOLVED'}
              className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600 bg-white"
            >
              <option value="">Unassigned</option>
              {developers.map(dev => (
                <option key={dev.id} value={dev.id}>
                  {dev.fullName} ({dev.role})
                </option>
              ))}
            </select>
          </div>

          {/* SECTION E: Comments & Investigation Feed */}
          <div className="bg-white rounded-2xl border border-slate-200/80 shadow-sm overflow-hidden flex flex-col">
            <div className="p-4 border-b border-slate-100 flex items-center justify-between">
              <div className="flex items-center gap-1.5">
                <MessageSquare className="w-4 h-4 text-blue-600" />
                <h2 className="text-xs font-bold text-slate-900">Investigation Comments</h2>
              </div>
              <span className="text-[11px] text-slate-400">{incident.comments ? incident.comments.length : 0} notes</span>
            </div>

            {/* Comment list */}
            <div className="p-4 max-h-96 overflow-y-auto space-y-3 flex-1">
              {(!incident.comments || incident.comments.length === 0) ? (
                <div className="py-8 text-center text-xs text-slate-400">
                  No investigation notes added yet. Add observations below.
                </div>
              ) : (
                incident.comments.map(c => (
                  <div key={c.id} className="p-3 rounded-xl bg-slate-50 border border-slate-100 text-xs">
                    <div className="flex items-center justify-between mb-1">
                      <span className="font-semibold text-slate-800">{c.userName}</span>
                      <span className="text-[10px] text-slate-400">
                        {new Date(c.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                      </span>
                    </div>
                    <p className="text-slate-600 whitespace-pre-wrap">{c.comment}</p>
                  </div>
                ))
              )}
            </div>

            {/* Add comment input */}
            <form onSubmit={handleAddComment} className="p-3 border-t border-slate-100 bg-slate-50/50 flex gap-2">
              <input
                type="text"
                placeholder="Write an investigation note or update..."
                value={newComment}
                onChange={e => setNewComment(e.target.value)}
                className="flex-1 px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600 bg-white"
              />
              <button
                type="submit"
                disabled={commentSubmitting || !newComment.trim()}
                className="px-3 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-xl text-xs font-semibold shadow-sm transition disabled:opacity-50"
              >
                <Send className="w-3.5 h-3.5" />
              </button>
            </form>
          </div>
        </div>
      </div>

      {/* Resolve Incident Modal */}
      <ResolveIncidentModal
        isOpen={resolveModalOpen}
        onClose={() => setResolveModalOpen(false)}
        incidentId={incident.id}
        onResolved={loadIncidentDetails}
      />
    </div>
  );
}
