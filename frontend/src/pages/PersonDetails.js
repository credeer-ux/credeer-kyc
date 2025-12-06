import React, { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import { 
  ArrowLeft, 
  User, 
  MapPin, 
  Phone, 
  CreditCard, 
  Briefcase,
  Shield,
  FileText,
  Edit,
  Play
} from 'lucide-react';
import toast from 'react-hot-toast';
import { personApi, documentApi, verificationApi } from '../services/api';
import LoadingSpinner from '../components/LoadingSpinner';
import StatusBadge from '../components/StatusBadge';

const PersonDetails = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [person, setPerson] = useState(null);
  const [documents, setDocuments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [verifying, setVerifying] = useState(false);

  useEffect(() => {
    loadPersonData();
  }, [id]);

  const loadPersonData = async () => {
    try {
      setLoading(true);
      const [personRes, documentsRes] = await Promise.all([
        personApi.getById(id),
        documentApi.getByPersonId(id)
      ]);
      
      setPerson(personRes.data);
      setDocuments(documentsRes.data);
    } catch (error) {
      console.error('Error loading person data:', error);
      toast.error('Failed to load person data');
      navigate('/persons');
    } finally {
      setLoading(false);
    }
  };

  const handleVerification = async () => {
    setVerifying(true);
    try {
      await personApi.verify(id);
      toast.success('Verification started successfully');
      loadPersonData(); // Refresh data
    } catch (error) {
      console.error('Verification error:', error);
      toast.error('Failed to start verification');
    } finally {
      setVerifying(false);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <LoadingSpinner size="lg" />
      </div>
    );
  }

  if (!person) {
    return (
      <div className="text-center py-12">
        <User className="w-12 h-12 text-gray-400 mx-auto mb-4" />
        <h3 className="text-lg font-medium text-gray-900 mb-2">Person not found</h3>
        <Link to="/persons" className="btn btn-primary">
          Back to Persons
        </Link>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div className="flex items-center space-x-4">
          <button
            onClick={() => navigate('/persons')}
            className="btn btn-secondary"
          >
            <ArrowLeft className="w-4 h-4" />
            Back
          </button>
          <div>
            <h1 className="text-3xl font-bold text-gray-900">
              {person.firstName} {person.middleName} {person.lastName}
            </h1>
            <p className="text-gray-600">Person Details & Verification Status</p>
          </div>
        </div>
        <div className="flex items-center space-x-2">
          <StatusBadge status={person.status} type="kyc" />
          {person.status === 'PENDING' && (
            <button
              onClick={handleVerification}
              disabled={verifying}
              className="btn btn-primary"
            >
              {verifying ? (
                <LoadingSpinner size="sm" className="text-white" />
              ) : (
                <>
                  <Play className="w-4 h-4" />
                  Start Verification
                </>
              )}
            </button>
          )}
        </div>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Personal Information */}
        <div className="card">
          <div className="flex items-center justify-between mb-6">
            <div className="flex items-center">
              <User className="w-6 h-6 text-blue-600 mr-3" />
              <h2 className="text-xl font-semibold text-gray-900">Personal Information</h2>
            </div>
          </div>

          <div className="space-y-4">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="text-sm font-medium text-gray-600">First Name</label>
                <p className="text-gray-900">{person.firstName}</p>
              </div>
              {person.middleName && (
                <div>
                  <label className="text-sm font-medium text-gray-600">Middle Name</label>
                  <p className="text-gray-900">{person.middleName}</p>
                </div>
              )}
              <div>
                <label className="text-sm font-medium text-gray-600">Last Name</label>
                <p className="text-gray-900">{person.lastName}</p>
              </div>
              <div>
                <label className="text-sm font-medium text-gray-600">Date of Birth</label>
                <p className="text-gray-900">{person.dateOfBirth}</p>
              </div>
              <div>
                <label className="text-sm font-medium text-gray-600">Gender</label>
                <p className="text-gray-900">{person.gender}</p>
              </div>
              <div>
                <label className="text-sm font-medium text-gray-600">Nationality</label>
                <p className="text-gray-900">{person.nationality}</p>
              </div>
            </div>
          </div>
        </div>

        {/* Contact Information */}
        <div className="card">
          <div className="flex items-center mb-6">
            <Phone className="w-6 h-6 text-green-600 mr-3" />
            <h2 className="text-xl font-semibold text-gray-900">Contact Information</h2>
          </div>

          <div className="space-y-4">
            <div>
              <label className="text-sm font-medium text-gray-600">Email Address</label>
              <p className="text-gray-900">{person.contact?.email}</p>
            </div>
            <div>
              <label className="text-sm font-medium text-gray-600">Phone Number</label>
              <p className="text-gray-900">{person.contact?.phoneNumber}</p>
            </div>
          </div>
        </div>

        {/* Address Information */}
        <div className="card">
          <div className="flex items-center mb-6">
            <MapPin className="w-6 h-6 text-purple-600 mr-3" />
            <h2 className="text-xl font-semibold text-gray-900">Address Information</h2>
          </div>

          <div className="space-y-4">
            <div>
              <label className="text-sm font-medium text-gray-600">Street Address</label>
              <p className="text-gray-900">{person.address?.street}</p>
            </div>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="text-sm font-medium text-gray-600">Parish</label>
                <p className="text-gray-900">{person.address?.parish}</p>
              </div>
              <div>
                <label className="text-sm font-medium text-gray-600">Country</label>
                <p className="text-gray-900">{person.address?.country}</p>
              </div>
            </div>
          </div>
        </div>

        {/* Identity Information */}
        <div className="card">
          <div className="flex items-center mb-6">
            <CreditCard className="w-6 h-6 text-orange-600 mr-3" />
            <h2 className="text-xl font-semibold text-gray-900">Identity Information</h2>
          </div>

          <div className="space-y-4">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="text-sm font-medium text-gray-600">ID Type</label>
                <p className="text-gray-900">{person.identity?.idType}</p>
              </div>
              <div>
                <label className="text-sm font-medium text-gray-600">ID Number</label>
                <p className="text-gray-900">{person.identity?.idNumber}</p>
              </div>
              {person.identity?.trn && (
                <div>
                  <label className="text-sm font-medium text-gray-600">TRN</label>
                  <p className="text-gray-900">{person.identity.trn}</p>
                </div>
              )}
              {person.identity?.expiryDate && (
                <div>
                  <label className="text-sm font-medium text-gray-600">Expiry Date</label>
                  <p className="text-gray-900">{person.identity.expiryDate}</p>
                </div>
              )}
            </div>
            {person.identity?.status && (
              <div>
                <label className="text-sm font-medium text-gray-600">Verification Status</label>
                <div className="mt-1">
                  <StatusBadge status={person.identity.status} type="document" />
                </div>
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Employment Information */}
      {person.employment && (
        <div className="card">
          <div className="flex items-center mb-6">
            <Briefcase className="w-6 h-6 text-red-600 mr-3" />
            <h2 className="text-xl font-semibold text-gray-900">Employment Information</h2>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
            <div>
              <label className="text-sm font-medium text-gray-600">Status</label>
              <p className="text-gray-900">{person.employment.status}</p>
            </div>
            {person.employment.employerName && (
              <div>
                <label className="text-sm font-medium text-gray-600">Employer</label>
                <p className="text-gray-900">{person.employment.employerName}</p>
              </div>
            )}
            {person.employment.occupation && (
              <div>
                <label className="text-sm font-medium text-gray-600">Occupation</label>
                <p className="text-gray-900">{person.employment.occupation}</p>
              </div>
            )}
            {person.employment.annualIncome > 0 && (
              <div>
                <label className="text-sm font-medium text-gray-600">Annual Income</label>
                <p className="text-gray-900">
                  JMD {person.employment.annualIncome?.toLocaleString()}
                </p>
              </div>
            )}
          </div>
        </div>
      )}

      {/* Documents */}
      <div className="card">
        <div className="flex items-center justify-between mb-6">
          <div className="flex items-center">
            <FileText className="w-6 h-6 text-indigo-600 mr-3" />
            <h2 className="text-xl font-semibold text-gray-900">Documents</h2>
          </div>
          <Link to="/documents" className="btn btn-secondary btn-sm">
            Upload Documents
          </Link>
        </div>

        {documents.length === 0 ? (
          <div className="text-center py-8">
            <FileText className="w-12 h-12 text-gray-400 mx-auto mb-4" />
            <h3 className="text-lg font-medium text-gray-900 mb-2">No documents uploaded</h3>
            <p className="text-gray-600 mb-4">Upload identity documents to complete verification</p>
            <Link to="/documents" className="btn btn-primary">
              Upload Documents
            </Link>
          </div>
        ) : (
          <div className="space-y-4">
            {documents.map((document) => (
              <div key={document.id} className="flex items-center justify-between p-4 bg-gray-50 rounded-lg">
                <div className="flex items-center space-x-3">
                  <div className="p-2 bg-indigo-100 rounded-lg">
                    <FileText className="w-5 h-5 text-indigo-600" />
                  </div>
                  <div>
                    <p className="font-medium text-gray-900">{document.documentType}</p>
                    <p className="text-sm text-gray-600">{document.originalFileName}</p>
                    <p className="text-sm text-gray-500">
                      Uploaded: {new Date(document.uploadedAt).toLocaleDateString()}
                    </p>
                  </div>
                </div>
                <StatusBadge status={document.status} type="document" />
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

export default PersonDetails;