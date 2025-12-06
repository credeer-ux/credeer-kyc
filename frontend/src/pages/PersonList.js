import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { 
  Users, 
  Plus, 
  Search, 
  Filter,
  Eye,
  Shield,
  ChevronLeft,
  ChevronRight,
  RefreshCw
} from 'lucide-react';
import toast from 'react-hot-toast';
import { personApi } from '../services/api';
import LoadingSpinner from '../components/LoadingSpinner';
import StatusBadge from '../components/StatusBadge';

const PersonList = () => {
  const [persons, setPersons] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [pagination, setPagination] = useState({
    currentPage: 0,
    totalPages: 0,
    totalElements: 0,
    size: 10
  });

  useEffect(() => {
    loadPersons();
  }, [pagination.currentPage, pagination.size, statusFilter]);

  const loadPersons = async () => {
    try {
      setLoading(true);
      let response;

      if (statusFilter) {
        response = await personApi.getByStatus(statusFilter);
        const data = response.data;
        setPersons(Array.isArray(data) ? data : []);
        setPagination(prev => ({
          ...prev,
          totalElements: Array.isArray(data) ? data.length : 0,
          totalPages: 1
        }));
      } else {
        response = await personApi.getAll({
          page: pagination.currentPage,
          size: pagination.size,
          sortBy: 'id',
          sortDir: 'desc'
        });
        const data = response.data;
        setPersons(data.content || []);
        setPagination(prev => ({
          ...prev,
          totalElements: data.totalElements || 0,
          totalPages: data.totalPages || 0
        }));
      }
    } catch (error) {
      console.error('Error loading persons:', error);
      toast.error('Failed to load persons');
      setPersons([]);
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = async () => {
    if (!searchTerm.trim()) {
      loadPersons();
      return;
    }

    try {
      setLoading(true);
      const response = await personApi.getByTrn(searchTerm);
      setPersons([response.data]);
      setPagination(prev => ({
        ...prev,
        totalElements: 1,
        totalPages: 1
      }));
    } catch (error) {
      if (error.response?.status === 404) {
        setPersons([]);
        setPagination(prev => ({
          ...prev,
          totalElements: 0,
          totalPages: 0
        }));
        toast.error('Person not found');
      } else {
        console.error('Search error:', error);
        toast.error('Search failed');
      }
    } finally {
      setLoading(false);
    }
  };

  const handleVerifyPerson = async (personId) => {
    try {
      await personApi.verify(personId);
      toast.success('Verification started successfully');
      loadPersons(); // Refresh the list
    } catch (error) {
      console.error('Verification error:', error);
      toast.error('Failed to start verification');
    }
  };

  const filteredPersons = persons.filter(person => {
    if (!searchTerm) return true;
    const searchLower = searchTerm.toLowerCase();
    return (
      person.firstName?.toLowerCase().includes(searchLower) ||
      person.lastName?.toLowerCase().includes(searchLower) ||
      person.identity?.trn?.includes(searchTerm) ||
      person.contact?.email?.toLowerCase().includes(searchLower)
    );
  });

  const statusOptions = [
    { value: '', label: 'All Status' },
    { value: 'VERIFIED', label: 'Verified' },
    { value: 'PENDING', label: 'Pending' },
    { value: 'REJECTED', label: 'Rejected' }
  ];

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-3xl font-bold text-gray-900">All Persons</h1>
          <p className="text-gray-600 mt-2">
            Manage and view all registered persons in the KYC system
          </p>
        </div>
        <div className="mt-4 sm:mt-0">
          <Link to="/persons/new" className="btn btn-primary">
            <Plus className="w-4 h-4" />
            Add New Person
          </Link>
        </div>
      </div>

      {/* Search and Filters */}
      <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
        <div className="flex flex-col sm:flex-row gap-4">
          <div className="flex-1">
            <div className="relative">
              <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-5 h-5" />
              <input
                type="text"
                placeholder="Search by name, TRN, or email..."
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
                onKeyPress={(e) => e.key === 'Enter' && handleSearch()}
                className="pl-10 form-input"
              />
            </div>
          </div>
          <div className="flex gap-2">
            <select
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value)}
              className="form-select"
            >
              {statusOptions.map(option => (
                <option key={option.value} value={option.value}>
                  {option.label}
                </option>
              ))}
            </select>
            <button onClick={handleSearch} className="btn btn-primary">
              <Search className="w-4 h-4" />
            </button>
            <button onClick={loadPersons} className="btn btn-secondary">
              <RefreshCw className="w-4 h-4" />
            </button>
          </div>
        </div>
      </div>

      {/* Statistics */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <div className="bg-white rounded-xl p-4 shadow-lg border border-gray-200">
          <div className="text-center">
            <div className="text-2xl font-bold text-gray-900">{pagination.totalElements}</div>
            <div className="text-sm text-gray-600">Total Persons</div>
          </div>
        </div>
        <div className="bg-white rounded-xl p-4 shadow-lg border border-gray-200">
          <div className="text-center">
            <div className="text-2xl font-bold text-green-600">
              {persons.filter(p => p.status === 'VERIFIED').length}
            </div>
            <div className="text-sm text-gray-600">Verified</div>
          </div>
        </div>
        <div className="bg-white rounded-xl p-4 shadow-lg border border-gray-200">
          <div className="text-center">
            <div className="text-2xl font-bold text-yellow-600">
              {persons.filter(p => p.status === 'PENDING').length}
            </div>
            <div className="text-sm text-gray-600">Pending</div>
          </div>
        </div>
      </div>

      {/* Persons Table */}
      <div className="bg-white rounded-xl shadow-lg border border-gray-200 overflow-hidden">
        {loading ? (
          <div className="flex justify-center items-center py-12">
            <LoadingSpinner size="lg" />
          </div>
        ) : filteredPersons.length === 0 ? (
          <div className="text-center py-12">
            <Users className="w-12 h-12 text-gray-400 mx-auto mb-4" />
            <h3 className="text-lg font-medium text-gray-900 mb-2">No persons found</h3>
            <p className="text-gray-600 mb-4">
              {searchTerm || statusFilter 
                ? 'Try adjusting your search or filter criteria' 
                : 'Get started by registering a new person'
              }
            </p>
            {!searchTerm && !statusFilter && (
              <Link to="/persons/new" className="btn btn-primary">
                <Plus className="w-4 h-4" />
                Register First Person
              </Link>
            )}
          </div>
        ) : (
          <>
            <div className="overflow-x-auto">
              <table className="min-w-full divide-y divide-gray-200">
                <thead className="bg-gray-50">
                  <tr>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Person
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Contact
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Identity
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Status
                    </th>
                    <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                      Actions
                    </th>
                  </tr>
                </thead>
                <tbody className="bg-white divide-y divide-gray-200">
                  {filteredPersons.map((person) => (
                    <tr key={person.id} className="hover:bg-gray-50">
                      <td className="px-6 py-4 whitespace-nowrap">
                        <div>
                          <div className="text-sm font-medium text-gray-900">
                            {person.firstName} {person.middleName} {person.lastName}
                          </div>
                          <div className="text-sm text-gray-500">
                            Born: {person.dateOfBirth} • {person.gender}
                          </div>
                          <div className="text-sm text-gray-500">
                            {person.nationality}
                          </div>
                        </div>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <div className="text-sm text-gray-900">{person.contact?.email}</div>
                        <div className="text-sm text-gray-500">{person.contact?.phoneNumber}</div>
                        <div className="text-sm text-gray-500">
                          {person.address?.parish}, {person.address?.country}
                        </div>
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <div className="text-sm text-gray-900">
                          {person.identity?.idType}: {person.identity?.idNumber}
                        </div>
                        {person.identity?.trn && (
                          <div className="text-sm text-gray-500">
                            TRN: {person.identity.trn}
                          </div>
                        )}
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap">
                        <StatusBadge status={person.status} type="kyc" />
                      </td>
                      <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                        <div className="flex space-x-2">
                          <Link
                            to={`/persons/${person.id}`}
                            className="btn btn-sm btn-secondary"
                          >
                            <Eye className="w-3 h-3" />
                            View
                          </Link>
                          {person.status === 'PENDING' && (
                            <button
                              onClick={() => handleVerifyPerson(person.id)}
                              className="btn btn-sm btn-success"
                            >
                              <Shield className="w-3 h-3" />
                              Verify
                            </button>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {/* Pagination */}
            {pagination.totalPages > 1 && (
              <div className="px-6 py-3 flex items-center justify-between border-t border-gray-200">
                <div className="flex-1 flex justify-between sm:hidden">
                  <button
                    onClick={() => setPagination(prev => ({ ...prev, currentPage: prev.currentPage - 1 }))}
                    disabled={pagination.currentPage === 0}
                    className="btn btn-secondary btn-sm"
                  >
                    Previous
                  </button>
                  <button
                    onClick={() => setPagination(prev => ({ ...prev, currentPage: prev.currentPage + 1 }))}
                    disabled={pagination.currentPage >= pagination.totalPages - 1}
                    className="btn btn-secondary btn-sm"
                  >
                    Next
                  </button>
                </div>
                <div className="hidden sm:flex-1 sm:flex sm:items-center sm:justify-between">
                  <div>
                    <p className="text-sm text-gray-700">
                      Showing{' '}
                      <span className="font-medium">
                        {pagination.currentPage * pagination.size + 1}
                      </span>{' '}
                      to{' '}
                      <span className="font-medium">
                        {Math.min((pagination.currentPage + 1) * pagination.size, pagination.totalElements)}
                      </span>{' '}
                      of{' '}
                      <span className="font-medium">{pagination.totalElements}</span>{' '}
                      results
                    </p>
                  </div>
                  <div>
                    <nav className="relative z-0 inline-flex rounded-md shadow-sm -space-x-px">
                      <button
                        onClick={() => setPagination(prev => ({ ...prev, currentPage: prev.currentPage - 1 }))}
                        disabled={pagination.currentPage === 0}
                        className="btn btn-secondary btn-sm rounded-r-none"
                      >
                        <ChevronLeft className="w-4 h-4" />
                      </button>
                      <span className="relative inline-flex items-center px-4 py-2 border border-gray-300 bg-white text-sm font-medium text-gray-700">
                        Page {pagination.currentPage + 1} of {pagination.totalPages}
                      </span>
                      <button
                        onClick={() => setPagination(prev => ({ ...prev, currentPage: prev.currentPage + 1 }))}
                        disabled={pagination.currentPage >= pagination.totalPages - 1}
                        className="btn btn-secondary btn-sm rounded-l-none"
                      >
                        <ChevronRight className="w-4 h-4" />
                      </button>
                    </nav>
                  </div>
                </div>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
};

export default PersonList;