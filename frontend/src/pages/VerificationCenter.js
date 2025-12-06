import React, { useState, useEffect } from 'react';
import { Shield, Search, Filter, Play, CheckCircle, Clock, XCircle } from 'lucide-react';
import toast from 'react-hot-toast';
import { verificationApi, personApi } from '../services/api';
import LoadingSpinner from '../components/LoadingSpinner';
import StatusBadge from '../components/StatusBadge';

const VerificationCenter = () => {
  const [persons, setPersons] = useState([]);
  const [loading, setLoading] = useState(true);
  const [verifying, setVerifying] = useState({});
  const [filter, setFilter] = useState('PENDING');

  useEffect(() => {
    loadPersons();
  }, [filter]);

  const loadPersons = async () => {
    try {
      setLoading(true);
      const response = filter ? 
        await personApi.getByStatus(filter) : 
        await personApi.getAll({ size: 50 });
      
      setPersons(Array.isArray(response.data) ? response.data : response.data.content || []);
    } catch (error) {
      console.error('Error loading persons:', error);
      toast.error('Failed to load persons');
    } finally {
      setLoading(false);
    }
  };

  const handleVerification = async (personId, verificationType) => {
    setVerifying(prev => ({ ...prev, [personId]: verificationType }));
    
    try {
      let response;
      switch (verificationType) {
        case 'full':
          response = await verificationApi.fullVerification(personId);
          break;
        case 'trn':
          const person = persons.find(p => p.id === personId);
          if (!person?.identity?.trn) {
            throw new Error('No TRN available for verification');
          }
          response = await verificationApi.verifyTrn({
            trn: person.identity.trn,
            firstName: person.firstName,
            lastName: person.lastName,
            dateOfBirth: person.dateOfBirth
          });
          break;
        default:
          throw new Error('Unknown verification type');
      }
      
      toast.success(`${verificationType.toUpperCase()} verification completed successfully`);
      loadPersons(); // Refresh the list
    } catch (error) {
      console.error('Verification error:', error);
      toast.error(`${verificationType.toUpperCase()} verification failed: ${error.message}`);
    } finally {
      setVerifying(prev => ({ ...prev, [personId]: null }));
    }
  };

  const filterOptions = [
    { value: '', label: 'All Persons' },
    { value: 'PENDING', label: 'Pending Verification' },
    { value: 'VERIFIED', label: 'Verified' },
    { value: 'REJECTED', label: 'Rejected' }
  ];

  return (
    <div className="space-y-6">
      {/* Header */}
      <div>
        <h1 className="text-3xl font-bold text-gray-900">Verification Center</h1>
        <p className="text-gray-600 mt-2">
          Manage and execute identity verification processes
        </p>
      </div>

      {/* Controls */}
      <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
        <div className="flex flex-col sm:flex-row gap-4 items-center">
          <div className="flex items-center gap-2">
            <Filter className="w-5 h-5 text-gray-400" />
            <select
              value={filter}
              onChange={(e) => setFilter(e.target.value)}
              className="form-select"
            >
              {filterOptions.map(option => (
                <option key={option.value} value={option.value}>
                  {option.label}
                </option>
              ))}
            </select>
          </div>
          <div className="text-sm text-gray-600">
            {persons.length} person(s) found
          </div>
        </div>
      </div>

      {/* Verification Queue */}
      <div className="bg-white rounded-xl shadow-lg border border-gray-200">
        <div className="px-6 py-4 border-b border-gray-200">
          <h2 className="text-xl font-semibold text-gray-900 flex items-center">
            <Shield className="w-6 h-6 text-blue-600 mr-3" />
            Verification Queue
          </h2>
        </div>

        {loading ? (
          <div className="flex justify-center items-center py-12">
            <LoadingSpinner size="lg" />
          </div>
        ) : persons.length === 0 ? (
          <div className="text-center py-12">
            <Shield className="w-12 h-12 text-gray-400 mx-auto mb-4" />
            <h3 className="text-lg font-medium text-gray-900 mb-2">No persons to verify</h3>
            <p className="text-gray-600">All persons have been processed or no data available.</p>
          </div>
        ) : (
          <div className="divide-y divide-gray-200">
            {persons.map((person) => (
              <div key={person.id} className="p-6 hover:bg-gray-50">
                <div className="flex items-center justify-between">
                  <div className="flex-1">
                    <div className="flex items-center space-x-4">
                      <div>
                        <h3 className="text-lg font-semibold text-gray-900">
                          {person.firstName} {person.lastName}
                        </h3>
                        <p className="text-sm text-gray-600">
                          {person.contact?.email} • {person.contact?.phoneNumber}
                        </p>
                        <p className="text-sm text-gray-500">
                          TRN: {person.identity?.trn || 'Not provided'} • 
                          ID: {person.identity?.idType} {person.identity?.idNumber}
                        </p>
                      </div>
                      <div className="ml-auto">
                        <StatusBadge status={person.status} type="kyc" />
                      </div>
                    </div>
                  </div>
                  
                  <div className="flex space-x-2 ml-6">
                    {person.status === 'PENDING' && (
                      <>
                        <button
                          onClick={() => handleVerification(person.id, 'trn')}
                          disabled={!!verifying[person.id]}
                          className="btn btn-sm btn-secondary"
                        >
                          {verifying[person.id] === 'trn' ? (
                            <LoadingSpinner size="sm" />
                          ) : (
                            <>
                              <Search className="w-3 h-3" />
                              TRN Only
                            </>
                          )}
                        </button>
                        <button
                          onClick={() => handleVerification(person.id, 'full')}
                          disabled={!!verifying[person.id]}
                          className="btn btn-sm btn-primary"
                        >
                          {verifying[person.id] === 'full' ? (
                            <LoadingSpinner size="sm" className="text-white" />
                          ) : (
                            <>
                              <Play className="w-3 h-3" />
                              Full Verification
                            </>
                          )}
                        </button>
                      </>
                    )}
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

export default VerificationCenter;