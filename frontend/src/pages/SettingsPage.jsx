import React, { useState, useEffect } from 'react';
import { 
  User, 
  Mail, 
  Lock, 
  Bell, 
  Sliders, 
  CheckCircle2, 
  AlertCircle, 
  Save, 
  Building, 
  ShieldCheck,
  RefreshCw
} from 'lucide-react';
import api from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function SettingsPage() {
  const { user, updateUser } = useAuth();

  // Profile states
  const [profile, setProfile] = useState({ fullName: '', email: '', role: '', organizationName: '' });
  const [profileSaving, setProfileSaving] = useState(false);
  const [profileSuccess, setProfileSuccess] = useState('');
  const [profileError, setProfileError] = useState('');

  // Password states
  const [passwords, setPasswords] = useState({ currentPassword: '', newPassword: '', confirmPassword: '' });
  const [passwordSaving, setPasswordSaving] = useState(false);
  const [passwordSuccess, setPasswordSuccess] = useState('');
  const [passwordError, setPasswordError] = useState('');

  // Notification states
  const [notifications, setNotifications] = useState({
    emailEnabled: true,
    incidentAlerts: true,
    recoveryAlerts: true
  });
  const [notifSaving, setNotifSaving] = useState(false);
  const [notifSuccess, setNotifSuccess] = useState('');
  const [notifError, setNotifError] = useState('');

  // Monitoring Preferences states
  const [preferences, setPreferences] = useState({
    defaultIntervalSeconds: 60,
    defaultTimeoutSeconds: 5,
    defaultLatencyThreshold: 1000
  });
  const [prefSaving, setPrefSaving] = useState(false);
  const [prefSuccess, setPrefSuccess] = useState('');
  const [prefError, setPrefError] = useState('');

  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadSettingsData();
  }, []);

  const loadSettingsData = async () => {
    setLoading(true);
    try {
      const [profRes, notifRes, prefRes] = await Promise.all([
        api.get('/api/settings/profile'),
        api.get('/api/notifications/preferences'),
        api.get('/api/settings/preferences')
      ]);

      setProfile(profRes.data);
      if (notifRes.data) {
        setNotifications({
          emailEnabled: notifRes.data.emailEnabled ?? true,
          incidentAlerts: notifRes.data.incidentAlerts ?? true,
          recoveryAlerts: notifRes.data.recoveryAlerts ?? true
        });
      }
      if (prefRes.data) {
        setPreferences({
          defaultIntervalSeconds: prefRes.data.defaultIntervalSeconds || 60,
          defaultTimeoutSeconds: prefRes.data.defaultTimeoutSeconds || 5,
          defaultLatencyThreshold: prefRes.data.defaultLatencyThreshold || 1000
        });
      }
    } catch (e) {
      console.error('Failed to load settings data', e);
    } finally {
      setLoading(false);
    }
  };

  // Save Profile
  const handleSaveProfile = async (e) => {
    e.preventDefault();
    setProfileSaving(true);
    setProfileSuccess('');
    setProfileError('');

    try {
      const res = await api.put('/api/settings/profile', {
        fullName: profile.fullName,
        email: profile.email
      });
      setProfile(res.data);
      updateUser({ fullName: res.data.fullName, email: res.data.email });
      setProfileSuccess('Profile details updated successfully.');
      setTimeout(() => setProfileSuccess(''), 4000);
    } catch (err) {
      setProfileError(err.response?.data?.error || err.response?.data?.message || 'Failed to update profile.');
    } finally {
      setProfileSaving(false);
    }
  };

  // Change Password
  const handleChangePassword = async (e) => {
    e.preventDefault();
    setPasswordSaving(true);
    setPasswordSuccess('');
    setPasswordError('');

    if (passwords.newPassword !== passwords.confirmPassword) {
      setPasswordError('New password and confirm password do not match.');
      setPasswordSaving(false);
      return;
    }

    if (passwords.newPassword.length < 6) {
      setPasswordError('New password must be at least 6 characters long.');
      setPasswordSaving(false);
      return;
    }

    try {
      await api.put('/api/settings/password', {
        currentPassword: passwords.currentPassword,
        newPassword: passwords.newPassword
      });
      setPasswordSuccess('Password changed successfully.');
      setPasswords({ currentPassword: '', newPassword: '', confirmPassword: '' });
      setTimeout(() => setPasswordSuccess(''), 4000);
    } catch (err) {
      setPasswordError(err.response?.data?.error || err.response?.data?.message || 'Failed to change password. Verify your current password.');
    } finally {
      setPasswordSaving(false);
    }
  };

  // Save Notifications
  const handleSaveNotifications = async (e) => {
    e.preventDefault();
    setNotifSaving(true);
    setNotifSuccess('');
    setNotifError('');

    try {
      await api.put('/api/notifications/preferences', notifications);
      setNotifSuccess('Notification alert preferences saved.');
      setTimeout(() => setNotifSuccess(''), 4000);
    } catch (err) {
      setNotifError('Failed to save notification preferences.');
    } finally {
      setNotifSaving(false);
    }
  };

  // Save Monitoring Preferences
  const handleSavePreferences = async (e) => {
    e.preventDefault();
    setPrefSaving(true);
    setPrefSuccess('');
    setPrefError('');

    try {
      await api.put('/api/settings/preferences', preferences);
      setPrefSuccess('Monitoring defaults saved.');
      setTimeout(() => setPrefSuccess(''), 4000);
    } catch (err) {
      setPrefError('Failed to save monitoring preferences.');
    } finally {
      setPrefSaving(false);
    }
  };

  if (loading) {
    return (
      <div className="py-20 flex flex-col items-center justify-center text-slate-400">
        <RefreshCw className="w-6 h-6 animate-spin text-blue-600 mb-2" />
        <span className="text-xs">Loading preferences...</span>
      </div>
    );
  }

  return (
    <div className="space-y-6 max-w-4xl">
      {/* Header */}
      <div>
        <h1 className="text-xl font-bold text-slate-900 tracking-tight">Platform Settings</h1>
        <p className="text-xs text-slate-500 mt-0.5">Manage user profile, email alerts, and default SLA thresholds</p>
      </div>

      {/* SECTION A: Profile Settings & Password Change */}
      <div className="bg-white p-6 rounded-2xl border border-slate-200/80 shadow-sm space-y-6">
        <div>
          <h2 className="text-sm font-bold text-slate-900 flex items-center gap-2">
            <User className="w-4 h-4 text-blue-600" />
            Profile Settings
          </h2>
          <p className="text-xs text-slate-500 mt-0.5">Update personal identification and team affiliation</p>
        </div>

        {profileSuccess && (
          <div className="p-3 bg-emerald-50 border border-emerald-200 text-emerald-700 text-xs rounded-xl flex items-center gap-2">
            <CheckCircle2 className="w-4 h-4 shrink-0 text-emerald-600" />
            <span>{profileSuccess}</span>
          </div>
        )}

        {profileError && (
          <div className="p-3 bg-red-50 border border-red-200 text-red-700 text-xs rounded-xl flex items-center gap-2">
            <AlertCircle className="w-4 h-4 shrink-0" />
            <span>{profileError}</span>
          </div>
        )}

        <form onSubmit={handleSaveProfile} className="space-y-4">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Full Name</label>
              <input
                type="text"
                required
                value={profile.fullName}
                onChange={e => setProfile({ ...profile, fullName: e.target.value })}
                className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Email Address</label>
              <input
                type="email"
                required
                value={profile.email}
                onChange={e => setProfile({ ...profile, email: e.target.value })}
                className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600"
              />
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-4 pt-1">
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Organization</label>
              <input
                type="text"
                disabled
                value={profile.organizationName || 'Personal Workspace'}
                className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl bg-slate-50 text-slate-500 cursor-not-allowed"
              />
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">System Role</label>
              <input
                type="text"
                disabled
                value={profile.role || 'DEVELOPER'}
                className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl bg-slate-50 text-slate-500 cursor-not-allowed"
              />
            </div>
          </div>

          <div className="flex justify-end pt-2">
            <button
              type="submit"
              disabled={profileSaving}
              className="flex items-center gap-1.5 px-4 py-2 text-xs font-semibold text-white bg-blue-600 hover:bg-blue-700 rounded-xl shadow-sm transition disabled:opacity-50"
            >
              <Save className="w-3.5 h-3.5" />
              <span>{profileSaving ? 'Saving Profile...' : 'Save Profile'}</span>
            </button>
          </div>
        </form>

        {/* Change Password Sub-section */}
        <div className="pt-6 border-t border-slate-100">
          <h3 className="text-xs font-bold text-slate-800 uppercase tracking-wider mb-3 flex items-center gap-1.5">
            <Lock className="w-3.5 h-3.5 text-slate-500" /> Change Password
          </h3>

          {passwordSuccess && (
            <div className="mb-4 p-3 bg-emerald-50 border border-emerald-200 text-emerald-700 text-xs rounded-xl flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 shrink-0 text-emerald-600" />
              <span>{passwordSuccess}</span>
            </div>
          )}

          {passwordError && (
            <div className="mb-4 p-3 bg-red-50 border border-red-200 text-red-700 text-xs rounded-xl flex items-center gap-2">
              <AlertCircle className="w-4 h-4 shrink-0" />
              <span>{passwordError}</span>
            </div>
          )}

          <form onSubmit={handleChangePassword} className="space-y-4">
            <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
              <div>
                <label className="block text-xs font-semibold text-slate-700 mb-1">Current Password</label>
                <input
                  type="password"
                  required
                  value={passwords.currentPassword}
                  onChange={e => setPasswords({ ...passwords, currentPassword: e.target.value })}
                  placeholder="••••••••"
                  className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-700 mb-1">New Password</label>
                <input
                  type="password"
                  required
                  value={passwords.newPassword}
                  onChange={e => setPasswords({ ...passwords, newPassword: e.target.value })}
                  placeholder="Min 6 characters"
                  className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-slate-700 mb-1">Confirm New Password</label>
                <input
                  type="password"
                  required
                  value={passwords.confirmPassword}
                  onChange={e => setPasswords({ ...passwords, confirmPassword: e.target.value })}
                  placeholder="Re-type new password"
                  className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600"
                />
              </div>
            </div>

            <div className="flex justify-end pt-2">
              <button
                type="submit"
                disabled={passwordSaving}
                className="px-4 py-2 text-xs font-semibold text-slate-700 bg-slate-100 hover:bg-slate-200 rounded-xl transition disabled:opacity-50"
              >
                {passwordSaving ? 'Updating Password...' : 'Update Password'}
              </button>
            </div>
          </form>
        </div>
      </div>

      {/* SECTION B: Notification Settings */}
      <div className="bg-white p-6 rounded-2xl border border-slate-200/80 shadow-sm space-y-4">
        <div>
          <h2 className="text-sm font-bold text-slate-900 flex items-center gap-2">
            <Bell className="w-4 h-4 text-blue-600" />
            Notification Settings
          </h2>
          <p className="text-xs text-slate-500 mt-0.5">Control email notifications and automated dispatch triggers</p>
        </div>

        {notifSuccess && (
          <div className="p-3 bg-emerald-50 border border-emerald-200 text-emerald-700 text-xs rounded-xl flex items-center gap-2">
            <CheckCircle2 className="w-4 h-4 shrink-0 text-emerald-600" />
            <span>{notifSuccess}</span>
          </div>
        )}

        <form onSubmit={handleSaveNotifications} className="space-y-4 pt-2">
          <div className="divide-y divide-slate-100">
            {/* Toggle 1: Email Notifications */}
            <div className="py-3 flex items-center justify-between">
              <div>
                <div className="text-xs font-semibold text-slate-900">Enable Email Notifications</div>
                <div className="text-[11px] text-slate-500">Receive alerts directly in your inbox</div>
              </div>
              <input
                type="checkbox"
                checked={notifications.emailEnabled}
                onChange={e => setNotifications({ ...notifications, emailEnabled: e.target.checked })}
                className="w-4 h-4 text-blue-600 rounded border-slate-300 focus:ring-blue-500 cursor-pointer"
              />
            </div>

            {/* Toggle 2: Incident Alerts */}
            <div className="py-3 flex items-center justify-between">
              <div>
                <div className="text-xs font-semibold text-slate-900">Incident Outage Alerts</div>
                <div className="text-[11px] text-slate-500">Trigger notifications when an API fails 3 consecutive checks</div>
              </div>
              <input
                type="checkbox"
                checked={notifications.incidentAlerts}
                onChange={e => setNotifications({ ...notifications, incidentAlerts: e.target.checked })}
                className="w-4 h-4 text-blue-600 rounded border-slate-300 focus:ring-blue-500 cursor-pointer"
              />
            </div>

            {/* Toggle 3: Recovery Alerts */}
            <div className="py-3 flex items-center justify-between">
              <div>
                <div className="text-xs font-semibold text-slate-900">Auto-Recovery Alerts</div>
                <div className="text-[11px] text-slate-500">Notify when a down API returns to 200 OK operational state</div>
              </div>
              <input
                type="checkbox"
                checked={notifications.recoveryAlerts}
                onChange={e => setNotifications({ ...notifications, recoveryAlerts: e.target.checked })}
                className="w-4 h-4 text-blue-600 rounded border-slate-300 focus:ring-blue-500 cursor-pointer"
              />
            </div>
          </div>

          <div className="flex justify-end pt-2">
            <button
              type="submit"
              disabled={notifSaving}
              className="flex items-center gap-1.5 px-4 py-2 text-xs font-semibold text-white bg-blue-600 hover:bg-blue-700 rounded-xl shadow-sm transition disabled:opacity-50"
            >
              <Save className="w-3.5 h-3.5" />
              <span>{notifSaving ? 'Saving...' : 'Save Notification Preferences'}</span>
            </button>
          </div>
        </form>
      </div>

      {/* SECTION C: Monitoring Preferences */}
      <div className="bg-white p-6 rounded-2xl border border-slate-200/80 shadow-sm space-y-4">
        <div>
          <h2 className="text-sm font-bold text-slate-900 flex items-center gap-2">
            <Sliders className="w-4 h-4 text-blue-600" />
            Monitoring Preferences
          </h2>
          <p className="text-xs text-slate-500 mt-0.5">Default intervals and SLA thresholds for newly created monitors</p>
        </div>

        {prefSuccess && (
          <div className="p-3 bg-emerald-50 border border-emerald-200 text-emerald-700 text-xs rounded-xl flex items-center gap-2">
            <CheckCircle2 className="w-4 h-4 shrink-0 text-emerald-600" />
            <span>{prefSuccess}</span>
          </div>
        )}

        <form onSubmit={handleSavePreferences} className="space-y-4 pt-2">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Default Interval (Seconds)</label>
              <input
                type="number"
                min="10"
                max="86400"
                required
                value={preferences.defaultIntervalSeconds}
                onChange={e => setPreferences({ ...preferences, defaultIntervalSeconds: parseInt(e.target.value) || 60 })}
                className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600"
              />
              <span className="text-[10px] text-slate-400 mt-1 block">Default: 60 seconds</span>
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Default Timeout (Seconds)</label>
              <input
                type="number"
                min="1"
                max="60"
                required
                value={preferences.defaultTimeoutSeconds}
                onChange={e => setPreferences({ ...preferences, defaultTimeoutSeconds: parseInt(e.target.value) || 5 })}
                className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600"
              />
              <span className="text-[10px] text-slate-400 mt-1 block">Default: 5 seconds</span>
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Default Latency Threshold (ms)</label>
              <input
                type="number"
                min="10"
                max="30000"
                required
                value={preferences.defaultLatencyThreshold}
                onChange={e => setPreferences({ ...preferences, defaultLatencyThreshold: parseInt(e.target.value) || 1000 })}
                className="w-full px-3 py-2 text-xs border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-600"
              />
              <span className="text-[10px] text-slate-400 mt-1 block">Default: 1000ms SLA</span>
            </div>
          </div>

          <div className="flex justify-end pt-2">
            <button
              type="submit"
              disabled={prefSaving}
              className="flex items-center gap-1.5 px-4 py-2 text-xs font-semibold text-white bg-blue-600 hover:bg-blue-700 rounded-xl shadow-sm transition disabled:opacity-50"
            >
              <Save className="w-3.5 h-3.5" />
              <span>{prefSaving ? 'Saving...' : 'Save Monitoring Defaults'}</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
