import React, { useState, useEffect } from 'react';
import {
  Sparkles,
  RefreshCw,
  AlertCircle,
  Clock,
  Wrench,
  ShieldCheck,
  CheckCircle2
} from 'lucide-react';
import api from '../api/client';

const CONFIDENCE_STYLES = {
  HIGH: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  MEDIUM: 'bg-amber-50 text-amber-700 border-amber-200',
  LOW: 'bg-slate-100 text-slate-600 border-slate-200',
};

const CATEGORY_STYLES = {
  NETWORK: 'bg-purple-50 text-purple-700 border-purple-200',
  SERVER: 'bg-red-50 text-red-700 border-red-200',
  TIMEOUT: 'bg-amber-50 text-amber-700 border-amber-200',
  AUTH: 'bg-orange-50 text-orange-700 border-orange-200',
  RATE_LIMIT: 'bg-yellow-50 text-yellow-700 border-yellow-200',
  DATABASE: 'bg-rose-50 text-rose-700 border-rose-200',
  DEPLOY: 'bg-indigo-50 text-indigo-700 border-indigo-200',
  DNS: 'bg-cyan-50 text-cyan-700 border-cyan-200',
  SSL: 'bg-pink-50 text-pink-700 border-pink-200',
  UNKNOWN: 'bg-slate-100 text-slate-600 border-slate-200',
};

export default function AiAnalysisCard({ incidentId }) {
  const [analysis, setAnalysis] = useState(null);
  const [loadingCached, setLoadingCached] = useState(true);
  const [generating, setGenerating] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!incidentId) return;
    loadCachedAnalysis();
  }, [incidentId]);

  const loadCachedAnalysis = async () => {
    setLoadingCached(true);
    setError('');
    try {
      const res = await api.get(`/api/incidents/${incidentId}/ai-analysis`);
      if (res.status === 200 && res.data) {
        setAnalysis(res.data);
      } else {
        setAnalysis(null);
      }
    } catch (e) {
      // Ignore 204 or 404 for ungenerated analyses
      setAnalysis(null);
    } finally {
      setLoadingCached(false);
    }
  };

  const handleAnalyze = async () => {
    setGenerating(true);
    setError('');
    try {
      const res = await api.post(`/api/incidents/${incidentId}/ai-analysis`);
      setAnalysis(res.data);
    } catch (err) {
      const msg =
        err.response?.data?.message ||
        err.response?.data?.error ||
        'Failed to generate AI analysis. Please verify your Gemini API key.';
      setError(msg);
    } finally {
      setGenerating(false);
    }
  };

  return (
    <div className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-sm">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3 mb-4">
        <div className="flex items-center gap-2">
          <div className="w-7 h-7 rounded-lg bg-blue-50 text-blue-600 flex items-center justify-center">
            <Sparkles className="w-4 h-4" />
          </div>
          <div>
            <h2 className="text-xs font-bold text-slate-800 uppercase tracking-wider flex items-center gap-2">
              AI Root Cause Analysis
              <span className="text-[10px] font-semibold normal-case px-2 py-0.5 rounded-full bg-blue-50 text-blue-600 border border-blue-100">
                Llama 3 AI
              </span>
            </h2>
          </div>
        </div>

        <button
          onClick={handleAnalyze}
          disabled={generating || loadingCached}
          className="inline-flex items-center gap-1.5 px-3 py-1.5 text-xs font-semibold rounded-xl text-white bg-blue-600 hover:bg-blue-700 shadow-sm transition disabled:opacity-50 self-start sm:self-auto"
        >
          {generating ? (
            <>
              <RefreshCw className="w-3.5 h-3.5 animate-spin" />
              <span>Analyzing...</span>
            </>
          ) : (
            <>
              <Sparkles className="w-3.5 h-3.5" />
              <span>{analysis ? 'Re-analyze' : 'Analyze with AI'}</span>
            </>
          )}
        </button>
      </div>

      {/* Error Message */}
      {error && (
        <div className="mb-4 p-3 bg-red-50 border border-red-200 text-red-700 text-xs rounded-xl flex items-start gap-2">
          <AlertCircle className="w-4 h-4 shrink-0 mt-0.5" />
          <span>{error}</span>
        </div>
      )}

      {/* Loading Cached / Generating State */}
      {(loadingCached || generating) && !analysis && (
        <div className="py-8 flex flex-col items-center justify-center text-slate-400">
          <RefreshCw className="w-5 h-5 animate-spin text-blue-600 mb-2" />
          <span className="text-xs">
            {generating
              ? 'Analyzing recent health checks and error logs with AI...'
              : 'Checking for existing analysis...'}
          </span>
        </div>
      )}

      {/* Empty State */}
      {!loadingCached && !generating && !analysis && (
        <div className="py-6 px-4 rounded-xl border border-dashed border-slate-200 bg-slate-50/50 text-center">
          <Sparkles className="w-6 h-6 text-blue-500 mx-auto mb-2" />
          <p className="text-xs font-semibold text-slate-700">
            Get an AI-powered root cause diagnosis
          </p>
          <p className="text-[11px] text-slate-500 mt-1 max-w-md mx-auto">
            Click <span className="font-semibold text-slate-700">Analyze with AI</span> to inspect HTTP status codes,
            latency spikes, and error messages to receive prioritized troubleshooting steps.
          </p>
        </div>
      )}

      {/* Analysis Result */}
      {analysis && (
        <div className="space-y-4 text-xs">
          {/* Badges Row */}
          <div className="flex flex-wrap items-center gap-2">
            <span
              className={`px-2.5 py-0.5 rounded-full text-[11px] font-bold border ${
                CATEGORY_STYLES[analysis.causeCategory] || CATEGORY_STYLES.UNKNOWN
              }`}
            >
              Category: {analysis.causeCategory}
            </span>
            <span
              className={`px-2.5 py-0.5 rounded-full text-[11px] font-bold border ${
                CONFIDENCE_STYLES[analysis.confidence] || CONFIDENCE_STYLES.LOW
              }`}
            >
              Confidence: {analysis.confidence}
            </span>
            {analysis.estimatedResolutionTime && (
              <span className="inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-[11px] font-medium bg-slate-100 text-slate-600 border border-slate-200">
                <Clock className="w-3 h-3" />
                Est. Resolution: {analysis.estimatedResolutionTime}
              </span>
            )}
          </div>

          {/* Likely Cause */}
          <div className="p-3.5 rounded-xl bg-blue-50/60 border border-blue-200/80">
            <div className="text-[11px] font-bold text-blue-800 uppercase tracking-wider mb-1">
              Likely Root Cause
            </div>
            <p className="text-slate-800 leading-relaxed">{analysis.likelyCause}</p>
          </div>

          {/* Troubleshooting Steps */}
          {analysis.troubleshootingSteps && analysis.troubleshootingSteps.length > 0 && (
            <div>
              <h3 className="text-[11px] font-bold text-slate-500 uppercase tracking-wider mb-2 flex items-center gap-1.5">
                <Wrench className="w-3.5 h-3.5 text-slate-500" />
                Recommended Troubleshooting Steps
              </h3>
              <ol className="space-y-2">
                {analysis.troubleshootingSteps.map((step, idx) => (
                  <li
                    key={idx}
                    className="flex items-start gap-2.5 p-2.5 rounded-xl bg-slate-50 border border-slate-100"
                  >
                    <span className="w-5 h-5 rounded-full bg-blue-600 text-white text-[10px] font-bold flex items-center justify-center shrink-0 mt-0.5">
                      {idx + 1}
                    </span>
                    <span className="text-slate-700 leading-relaxed">{step}</span>
                  </li>
                ))}
              </ol>
            </div>
          )}

          {/* Prevention Tips */}
          {analysis.preventionTips && analysis.preventionTips.length > 0 && (
            <div>
              <h3 className="text-[11px] font-bold text-slate-500 uppercase tracking-wider mb-2 flex items-center gap-1.5">
                <ShieldCheck className="w-3.5 h-3.5 text-emerald-600" />
                Prevention Recommendations
              </h3>
              <ul className="space-y-1.5">
                {analysis.preventionTips.map((tip, idx) => (
                  <li key={idx} className="flex items-start gap-2 text-slate-600">
                    <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600 shrink-0 mt-0.5" />
                    <span>{tip}</span>
                  </li>
                ))}
              </ul>
            </div>
          )}

          {/* Footer metadata */}
          <div className="pt-2 border-t border-slate-100 flex items-center justify-between text-[11px] text-slate-400">
            <span>AI-suggested diagnosis — verify before applying production changes.</span>
            {analysis.generatedAt && (
              <span>
                {analysis.cached ? 'Cached · ' : 'Generated · '}
                {new Date(analysis.generatedAt).toLocaleString()}
              </span>
            )}
          </div>
        </div>
      )}
    </div>
  );
}
