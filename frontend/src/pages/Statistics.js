import React, { useState, useEffect } from 'react';
import { BarChart3, Users, FileText, Shield, TrendingUp } from 'lucide-react';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, PieChart, Pie, Cell } from 'recharts';
import { statisticsApi } from '../services/api';
import LoadingSpinner from '../components/LoadingSpinner';

const Statistics = () => {
  const [kycStats, setKycStats] = useState(null);
  const [documentStats, setDocumentStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadStatistics();
  }, []);

  const loadStatistics = async () => {
    try {
      setLoading(true);
      const [kycRes, docRes] = await Promise.all([
        statisticsApi.getKycStats(),
        statisticsApi.getDocumentStats()
      ]);

      setKycStats(kycRes.data);
      setDocumentStats(docRes.data);
    } catch (error) {
      console.error('Error loading statistics:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <LoadingSpinner size="lg" />
      </div>
    );
  }

  const kycData = kycStats ? [
    { name: 'Verified', value: kycStats.verifiedCount, color: '#10b981' },
    { name: 'Pending', value: kycStats.pendingCount, color: '#f59e0b' },
    { name: 'Rejected', value: kycStats.rejectedCount, color: '#ef4444' }
  ] : [];

  const documentData = documentStats ? [
    { name: 'Verified', value: documentStats.verifiedCount, color: '#10b981' },
    { name: 'Processing', value: documentStats.processingCount, color: '#3b82f6' },
    { name: 'Uploaded', value: documentStats.uploadedCount, color: '#8b5cf6' },
    { name: 'Rejected', value: documentStats.rejectedCount, color: '#ef4444' }
  ] : [];

  return (
    <div className="space-y-6">
      {/* Header */}
      <div>
        <h1 className="text-3xl font-bold text-gray-900">Statistics & Analytics</h1>
        <p className="text-gray-600 mt-2">
          Overview of KYC verification performance and system metrics
        </p>
      </div>

      {/* KYC Overview Cards */}
      {kycStats && (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
          <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
            <div className="flex items-center">
              <div className="p-3 bg-blue-100 rounded-lg">
                <Users className="w-8 h-8 text-blue-600" />
              </div>
              <div className="ml-4">
                <p className="text-sm font-medium text-gray-600">Total Persons</p>
                <p className="text-2xl font-bold text-gray-900">{kycStats.totalPersons}</p>
              </div>
            </div>
          </div>

          <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
            <div className="flex items-center">
              <div className="p-3 bg-green-100 rounded-lg">
                <Shield className="w-8 h-8 text-green-600" />
              </div>
              <div className="ml-4">
                <p className="text-sm font-medium text-gray-600">Verified</p>
                <p className="text-2xl font-bold text-gray-900">{kycStats.verifiedCount}</p>
                <p className="text-sm text-green-600">{kycStats.verificationRate?.toFixed(1)}%</p>
              </div>
            </div>
          </div>

          <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
            <div className="flex items-center">
              <div className="p-3 bg-yellow-100 rounded-lg">
                <TrendingUp className="w-8 h-8 text-yellow-600" />
              </div>
              <div className="ml-4">
                <p className="text-sm font-medium text-gray-600">Pending</p>
                <p className="text-2xl font-bold text-gray-900">{kycStats.pendingCount}</p>
                <p className="text-sm text-yellow-600">{kycStats.pendingRate?.toFixed(1)}%</p>
              </div>
            </div>
          </div>

          <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
            <div className="flex items-center">
              <div className="p-3 bg-red-100 rounded-lg">
                <FileText className="w-8 h-8 text-red-600" />
              </div>
              <div className="ml-4">
                <p className="text-sm font-medium text-gray-600">Rejected</p>
                <p className="text-2xl font-bold text-gray-900">{kycStats.rejectedCount}</p>
                <p className="text-sm text-red-600">{kycStats.rejectionRate?.toFixed(1)}%</p>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Charts */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* KYC Status Distribution */}
        <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
          <h2 className="text-xl font-semibold text-gray-900 mb-6">KYC Status Distribution</h2>
          <div className="h-80">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie
                  data={kycData}
                  cx="50%"
                  cy="50%"
                  outerRadius={100}
                  fill="#8884d8"
                  dataKey="value"
                  label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}
                >
                  {kycData.map((entry, index) => (
                    <Cell key={`cell-${index}`} fill={entry.color} />
                  ))}
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Document Processing */}
        <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
          <h2 className="text-xl font-semibold text-gray-900 mb-6">Document Processing Status</h2>
          <div className="h-80">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={documentData}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="name" />
                <YAxis />
                <Tooltip />
                <Bar dataKey="value" fill="#3b82f6" />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {/* Document Statistics */}
      {documentStats && (
        <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
          <h2 className="text-xl font-semibold text-gray-900 mb-6">Document Statistics</h2>
          <div className="grid grid-cols-1 md:grid-cols-3 lg:grid-cols-5 gap-6">
            <div className="text-center">
              <div className="text-2xl font-bold text-blue-600">{documentStats.totalDocuments}</div>
              <div className="text-sm text-gray-600">Total Documents</div>
            </div>
            <div className="text-center">
              <div className="text-2xl font-bold text-green-600">{documentStats.verifiedCount}</div>
              <div className="text-sm text-gray-600">Verified</div>
              <div className="text-xs text-green-600">{documentStats.verificationRate?.toFixed(1)}%</div>
            </div>
            <div className="text-center">
              <div className="text-2xl font-bold text-blue-600">{documentStats.processingCount}</div>
              <div className="text-sm text-gray-600">Processing</div>
            </div>
            <div className="text-center">
              <div className="text-2xl font-bold text-purple-600">{documentStats.uploadedCount}</div>
              <div className="text-sm text-gray-600">Uploaded</div>
            </div>
            <div className="text-center">
              <div className="text-2xl font-bold text-red-600">{documentStats.rejectedCount}</div>
              <div className="text-sm text-gray-600">Rejected</div>
              <div className="text-xs text-red-600">{documentStats.rejectionRate?.toFixed(1)}%</div>
            </div>
          </div>
        </div>
      )}

      {/* Performance Metrics */}
      <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
        <h2 className="text-xl font-semibold text-gray-900 mb-6">System Performance</h2>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          <div className="text-center p-4 bg-green-50 rounded-lg">
            <div className="text-2xl font-bold text-green-600">99.9%</div>
            <div className="text-sm text-gray-600">System Uptime</div>
          </div>
          <div className="text-center p-4 bg-blue-50 rounded-lg">
            <div className="text-2xl font-bold text-blue-600">1.2s</div>
            <div className="text-sm text-gray-600">Avg Response Time</div>
          </div>
          <div className="text-center p-4 bg-purple-50 rounded-lg">
            <div className="text-2xl font-bold text-purple-600">11</div>
            <div className="text-sm text-gray-600">API Integrations</div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Statistics;