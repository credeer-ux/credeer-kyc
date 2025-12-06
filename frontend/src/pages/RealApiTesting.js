import React, { useState, useEffect } from 'react';
import { Zap, Globe, FileText, Smartphone, Shield, Play, CheckCircle, X } from 'lucide-react';
import toast from 'react-hot-toast';
import { realApiService } from '../services/api';
import LoadingSpinner from '../components/LoadingSpinner';

const RealApiTesting = () => {
  const [apiStatus, setApiStatus] = useState({});
  const [loading, setLoading] = useState(true);
  const [testResults, setTestResults] = useState({});
  const [testing, setTesting] = useState({});

  useEffect(() => {
    loadApiStatus();
  }, []);

  const loadApiStatus = async () => {
    try {
      setLoading(true);
      const response = await realApiService.getStatus();
      setApiStatus(response.data);
    } catch (error) {
      console.error('Error loading API status:', error);
      toast.error('Failed to load API status');
    } finally {
      setLoading(false);
    }
  };

  const testApi = async (apiType, testData = {}) => {
    setTesting(prev => ({ ...prev, [apiType]: true }));
    
    try {
      let response;
      switch (apiType) {
        case 'trulioo':
          response = await realApiService.truliooVerify({
            firstName: testData.firstName || 'John',
            lastName: testData.lastName || 'Brown',
            dateOfBirth: testData.dateOfBirth || '1990-01-01',
            idNumber: testData.idNumber || 'J1234567',
            idType: testData.idType || 'PASSPORT'
          });
          break;
          
        case 'jamaica-gov':
          response = await realApiService.jamaicaGovVerifyTrn({
            trn: testData.trn || '123456789',
            firstName: testData.firstName || 'John',
            lastName: testData.lastName || 'Brown',
            dateOfBirth: testData.dateOfBirth || '1990-01-01'
          });
          break;
          
        case 'twilio':
          response = await realApiService.twilioSendSms({
            phoneNumber: testData.phoneNumber || '+1876234567'
          });
          break;
          
        case 'jamaica-sources':
          response = await realApiService.getJamaicaSources();
          break;
          
        default:
          throw new Error('Unknown API type');
      }
      
      setTestResults(prev => ({
        ...prev,
        [apiType]: {
          success: true,
          data: response.data,
          timestamp: new Date().toISOString()
        }
      }));
      
      toast.success(`${apiType.toUpperCase()} API test successful`);
    } catch (error) {
      console.error(`${apiType} API test error:`, error);
      
      setTestResults(prev => ({
        ...prev,
        [apiType]: {
          success: false,
          error: error.response?.data || error.message,
          timestamp: new Date().toISOString()
        }
      }));
      
      toast.error(`${apiType.toUpperCase()} API test failed`);
    } finally {
      setTesting(prev => ({ ...prev, [apiType]: false }));
    }
  };

  const apiTests = [
    {
      id: 'trulioo',
      name: 'Trulioo Global Gateway',
      description: 'Test identity verification against global databases',
      icon: Globe,
      color: 'blue',
      testData: {
        firstName: 'John',
        lastName: 'Brown',
        dateOfBirth: '1990-01-01',
        idNumber: 'J1234567',
        idType: 'PASSPORT'
      }
    },
    {
      id: 'jamaica-gov',
      name: 'Jamaica Government APIs',
      description: 'Test TRN verification with Tax Administration Jamaica',
      icon: Shield,
      color: 'green',
      testData: {
        trn: '123456789',
        firstName: 'John',
        lastName: 'Brown',
        dateOfBirth: '1990-01-01'
      }
    },
    {
      id: 'twilio',
      name: 'Twilio SMS Verification',
      description: 'Test SMS verification service',
      icon: Smartphone,
      color: 'purple',
      testData: {
        phoneNumber: '+1876234567'
      }
    },
    {
      id: 'jamaica-sources',
      name: 'Jamaica Data Sources',
      description: 'Get available data sources for Jamaica',
      icon: FileText,
      color: 'orange',
      testData: {}
    }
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
      <div className="bg-gradient-to-r from-purple-600 to-blue-600 rounded-xl p-8 text-white">
        <h1 className="text-3xl font-bold mb-2">Real API Testing Center</h1>
        <p className="text-purple-100 text-lg">
          Test live integrations with government APIs and third-party verification services
        </p>
        <div className="mt-4 flex items-center space-x-4">
          <div className="flex items-center space-x-2">
            <Zap className="w-5 h-5 text-yellow-400" />
            <span className="text-purple-100">Live API Endpoints</span>
          </div>
        </div>
      </div>

      {/* API Status Overview */}
      <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
        <h2 className="text-xl font-semibold text-gray-900 mb-4">API Integration Status</h2>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
          {Object.entries(apiStatus).map(([key, value]) => {
            if (typeof value === 'object' && value.enabled !== undefined) {
              return (
                <div key={key} className="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
                  <span className="text-sm font-medium text-gray-700 capitalize">
                    {key.replace(/([A-Z])/g, ' $1').trim()}
                  </span>
                  <div className="flex items-center space-x-2">
                    <div className={`w-2 h-2 rounded-full ${value.enabled ? 'bg-green-500' : 'bg-gray-300'}`} />
                    <span className="text-xs text-gray-500">
                      {value.status || (value.enabled ? 'Available' : 'Disabled')}
                    </span>
                  </div>
                </div>
              );
            }
            return null;
          })}
        </div>
      </div>

      {/* API Tests */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {apiTests.map((test) => {
          const Icon = test.icon;
          const result = testResults[test.id];
          const isLoading = testing[test.id];
          
          return (
            <div key={test.id} className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
              <div className="flex items-start justify-between mb-4">
                <div className="flex items-center">
                  <div className={`p-3 bg-${test.color}-100 rounded-lg mr-4`}>
                    <Icon className={`w-6 h-6 text-${test.color}-600`} />
                  </div>
                  <div>
                    <h3 className="text-lg font-semibold text-gray-900">{test.name}</h3>
                    <p className="text-sm text-gray-600">{test.description}</p>
                  </div>
                </div>
                
                {result && (
                  <div className={`p-2 rounded-full ${
                    result.success ? 'bg-green-100' : 'bg-red-100'
                  }`}>
                    {result.success ? (
                      <CheckCircle className="w-5 h-5 text-green-600" />
                    ) : (
                      <X className="w-5 h-5 text-red-600" />
                    )}
                  </div>
                )}
              </div>

              {/* Test Data Preview */}
              {Object.keys(test.testData).length > 0 && (
                <div className="mb-4 p-3 bg-gray-50 rounded-lg">
                  <p className="text-xs font-medium text-gray-700 mb-2">Test Data:</p>
                  <div className="text-xs text-gray-600 space-y-1">
                    {Object.entries(test.testData).map(([key, value]) => (
                      <div key={key}>
                        <span className="font-medium">{key}:</span> {value}
                      </div>
                    ))}
                  </div>
                </div>
              )}

              {/* Test Result */}
              {result && (
                <div className="mb-4 p-3 bg-gray-50 rounded-lg">
                  <div className="flex items-center justify-between mb-2">
                    <p className="text-xs font-medium text-gray-700">
                      Last Test Result
                    </p>
                    <span className="text-xs text-gray-500">
                      {new Date(result.timestamp).toLocaleTimeString()}
                    </span>
                  </div>
                  
                  {result.success ? (
                    <div className="text-xs text-green-600">
                      ✓ API call successful
                      {result.data && (
                        <details className="mt-2">
                          <summary className="cursor-pointer">View Response</summary>
                          <pre className="mt-2 p-2 bg-white rounded border text-xs overflow-x-auto">
                            {JSON.stringify(result.data, null, 2)}
                          </pre>
                        </details>
                      )}
                    </div>
                  ) : (
                    <div className="text-xs text-red-600">
                      ✗ API call failed: {result.error || 'Unknown error'}
                    </div>
                  )}
                </div>
              )}

              {/* Test Button */}
              <button
                onClick={() => testApi(test.id, test.testData)}
                disabled={isLoading}
                className={`btn btn-${test.color === 'blue' ? 'primary' : 'secondary'} w-full`}
              >
                {isLoading ? (
                  <LoadingSpinner size="sm" className={test.color === 'blue' ? 'text-white' : ''} />
                ) : (
                  <>
                    <Play className="w-4 h-4" />
                    Test API
                  </>
                )}
              </button>
            </div>
          );
        })}
      </div>

      {/* Instructions */}
      <div className="bg-blue-50 rounded-xl p-6 border border-blue-200">
        <h3 className="text-lg font-semibold text-blue-900 mb-4">Testing Instructions</h3>
        <div className="space-y-2 text-sm text-blue-800">
          <p>• Each API test uses predefined test data to ensure consistent results</p>
          <p>• Tests are currently running in <strong>simulation mode</strong> - real API keys needed for production</p>
          <p>• Green checkmarks indicate successful API responses</p>
          <p>• Red X marks indicate API errors or connection issues</p>
          <p>• Click "Test API" buttons to run live tests against each service</p>
        </div>
      </div>
    </div>
  );
};

export default RealApiTesting;