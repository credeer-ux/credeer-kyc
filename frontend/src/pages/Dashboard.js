import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { 
  Users, 
  FileText, 
  Shield, 
  BarChart3, 
  Plus,
  CheckCircle,
  Clock,
  XCircle,
  TrendingUp,
  Globe,
  Smartphone
} from 'lucide-react';
import { statisticsApi, healthApi } from '../services/api';
import LoadingSpinner from '../components/LoadingSpinner';
import StatusBadge from '../components/StatusBadge';

const Dashboard = () => {
  const [stats, setStats] = useState(null);
  const [systemHealth, setSystemHealth] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadDashboardData();
  }, []);

  const loadDashboardData = async () => {
    try {
      setLoading(true);
      const [kycStatsRes, healthRes] = await Promise.all([
        statisticsApi.getKycStats(),
        healthApi.check(),
      ]);

      setStats(kycStatsRes.data);
      setSystemHealth(healthRes.data);
    } catch (error) {
      console.error('Error loading dashboard data:', error);
    } finally {
      setLoading(false);
    }
  };

  const quickActions = [
    {
      title: 'Register New Person',
      description: 'Start KYC process for a new individual',
      icon: Plus,
      link: '/persons/new',
      color: 'bg-blue-500',
    },
    {
      title: 'View All Persons',
      description: 'Browse and manage registered persons',
      icon: Users,
      link: '/persons',
      color: 'bg-green-500',
    },
    {
      title: 'Upload Documents',
      description: 'Upload identity documents for verification',
      icon: FileText,
      link: '/documents',
      color: 'bg-purple-500',
    },
    {
      title: 'Verification Center',
      description: 'Manage verification processes',
      icon: Shield,
      link: '/verification',
      color: 'bg-orange-500',
    },
  ];

  const features = [
    {
      title: 'Government API Integration',
      description: 'Connect with TAJ, EOJ, ITA, and PICA for real-time verification',
      icon: Globe,
      status: 'Available',
    },
    {
      title: 'International Verification',
      description: 'Trulioo, Jumio, and Onfido for global identity validation',
      icon: Shield,
      status: 'Integrated',
    },
    {
      title: 'Document OCR Processing',
      description: 'AWS Textract for advanced document analysis',
      icon: FileText,
      status: 'Active',
    },
    {
      title: 'SMS Verification',
      description: 'Twilio integration for phone number verification',
      icon: Smartphone,
      status: 'Ready',
    },
  ];

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <LoadingSpinner size="lg" />
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="bg-gradient-to-r from-blue-600 to-purple-600 rounded-xl p-8 text-white">
        <h1 className="text-3xl font-bold mb-2">Welcome to Credeer KYC</h1>
        <p className="text-blue-100 text-lg">
          Jamaica's premier identity verification platform with real-world API integrations
        </p>
        <div className="mt-4 flex items-center space-x-4">
          <div className="flex items-center space-x-2">
            <div className="w-3 h-3 bg-green-400 rounded-full animate-pulse"></div>
            <span className="text-blue-100">System Operational</span>
          </div>
          <div className="text-blue-100">•</div>
          <div className="text-blue-100">6 Government APIs Ready</div>
          <div className="text-blue-100">•</div>
          <div className="text-blue-100">5 International Services</div>
        </div>
      </div>

      {/* Quick Stats */}
      {stats && (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
          <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
            <div className="flex items-center">
              <div className="p-3 bg-blue-100 rounded-lg">
                <Users className="w-8 h-8 text-blue-600" />
              </div>
              <div className="ml-4">
                <p className="text-sm font-medium text-gray-600">Total Persons</p>
                <p className="text-2xl font-bold text-gray-900">{stats.totalPersons}</p>
              </div>
            </div>
          </div>

          <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
            <div className="flex items-center">
              <div className="p-3 bg-green-100 rounded-lg">
                <CheckCircle className="w-8 h-8 text-green-600" />
              </div>
              <div className="ml-4">
                <p className="text-sm font-medium text-gray-600">Verified</p>
                <p className="text-2xl font-bold text-gray-900">{stats.verifiedCount}</p>
                <p className="text-sm text-green-600">{stats.verificationRate?.toFixed(1)}%</p>
              </div>
            </div>
          </div>

          <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
            <div className="flex items-center">
              <div className="p-3 bg-yellow-100 rounded-lg">
                <Clock className="w-8 h-8 text-yellow-600" />
              </div>
              <div className="ml-4">
                <p className="text-sm font-medium text-gray-600">Pending</p>
                <p className="text-2xl font-bold text-gray-900">{stats.pendingCount}</p>
                <p className="text-sm text-yellow-600">{stats.pendingRate?.toFixed(1)}%</p>
              </div>
            </div>
          </div>

          <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
            <div className="flex items-center">
              <div className="p-3 bg-red-100 rounded-lg">
                <XCircle className="w-8 h-8 text-red-600" />
              </div>
              <div className="ml-4">
                <p className="text-sm font-medium text-gray-600">Rejected</p>
                <p className="text-2xl font-bold text-gray-900">{stats.rejectedCount}</p>
                <p className="text-sm text-red-600">{stats.rejectionRate?.toFixed(1)}%</p>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Quick Actions */}
      <div>
        <h2 className="text-2xl font-bold text-gray-900 mb-6">Quick Actions</h2>
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
          {quickActions.map((action, index) => {
            const Icon = action.icon;
            return (
              <Link
                key={index}
                to={action.link}
                className="bg-white rounded-xl p-6 shadow-lg border border-gray-200 hover:shadow-xl transition-shadow group"
              >
                <div className="flex items-center mb-4">
                  <div className={`p-3 ${action.color} rounded-lg group-hover:scale-110 transition-transform`}>
                    <Icon className="w-6 h-6 text-white" />
                  </div>
                </div>
                <h3 className="text-lg font-semibold text-gray-900 mb-2">{action.title}</h3>
                <p className="text-gray-600 text-sm">{action.description}</p>
              </Link>
            );
          })}
        </div>
      </div>

      {/* Platform Features */}
      <div>
        <h2 className="text-2xl font-bold text-gray-900 mb-6">Platform Features</h2>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          {features.map((feature, index) => {
            const Icon = feature.icon;
            return (
              <div key={index} className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
                <div className="flex items-start">
                  <div className="p-3 bg-gray-100 rounded-lg">
                    <Icon className="w-6 h-6 text-gray-600" />
                  </div>
                  <div className="ml-4 flex-1">
                    <div className="flex items-center justify-between">
                      <h3 className="text-lg font-semibold text-gray-900">{feature.title}</h3>
                      <StatusBadge status={feature.status} />
                    </div>
                    <p className="text-gray-600 text-sm mt-2">{feature.description}</p>
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      </div>

      {/* Recent Activity */}
      <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
        <h2 className="text-xl font-bold text-gray-900 mb-4">System Status</h2>
        <div className="space-y-4">
          <div className="flex items-center justify-between py-3 border-b border-gray-100">
            <div className="flex items-center">
              <div className="w-2 h-2 bg-green-500 rounded-full mr-3"></div>
              <span className="text-gray-700">KYC Backend Services</span>
            </div>
            <span className="text-green-600 text-sm font-medium">Operational</span>
          </div>
          <div className="flex items-center justify-between py-3 border-b border-gray-100">
            <div className="flex items-center">
              <div className="w-2 h-2 bg-green-500 rounded-full mr-3"></div>
              <span className="text-gray-700">Real API Integrations</span>
            </div>
            <span className="text-green-600 text-sm font-medium">Ready</span>
          </div>
          <div className="flex items-center justify-between py-3 border-b border-gray-100">
            <div className="flex items-center">
              <div className="w-2 h-2 bg-green-500 rounded-full mr-3"></div>
              <span className="text-gray-700">Document Processing</span>
            </div>
            <span className="text-green-600 text-sm font-medium">Active</span>
          </div>
          <div className="flex items-center justify-between py-3">
            <div className="flex items-center">
              <div className="w-2 h-2 bg-blue-500 rounded-full mr-3"></div>
              <span className="text-gray-700">Database Connection</span>
            </div>
            <span className="text-blue-600 text-sm font-medium">Connected</span>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;