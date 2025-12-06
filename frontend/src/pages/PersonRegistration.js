import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { User, MapPin, Phone, CreditCard, Briefcase, Save, ArrowLeft } from 'lucide-react';
import toast from 'react-hot-toast';
import { personApi, validationApi } from '../services/api';
import LoadingSpinner from '../components/LoadingSpinner';

const PersonRegistration = () => {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [parishes, setParishes] = useState([]);
  const [formData, setFormData] = useState({
    firstName: '',
    middleName: '',
    lastName: '',
    dateOfBirth: '',
    gender: '',
    nationality: 'Jamaican',
    address: {
      street: '',
      parish: '',
      country: 'Jamaica'
    },
    contact: {
      email: '',
      phoneNumber: ''
    },
    identity: {
      idType: '',
      trn: '',
      idNumber: '',
      expiryDate: ''
    },
    employment: {
      employerName: '',
      occupation: '',
      annualIncome: '',
      status: ''
    }
  });

  useEffect(() => {
    loadParishes();
  }, []);

  const loadParishes = async () => {
    try {
      const response = await validationApi.getParishes();
      setParishes(response.data || []);
    } catch (error) {
      console.error('Error loading parishes:', error);
      // Use fallback parishes if API call fails
      setParishes(["Kingston", "St. Andrew", "St. Catherine", "Clarendon", "Manchester", "St. Elizabeth", "Westmoreland", "Hanover", "St. James", "Trelawny", "St. Ann", "St. Mary", "Portland", "St. Thomas"]);
    }
  };

  const handleInputChange = (e, section = null) => {
    const { name, value } = e.target;

    if (section) {
      setFormData(prev => ({
        ...prev,
        [section]: {
          ...prev[section],
          [name]: value
        }
      }));
    } else {
      setFormData(prev => ({
        ...prev,
        [name]: value
      }));
    }
  };

  const validateForm = () => {
    const required = [
      'firstName',
      'lastName',
      'dateOfBirth',
      'gender',
      'nationality'
    ];

    const requiredSections = {
      address: ['street', 'parish', 'country'],
      contact: ['email', 'phoneNumber'],
      identity: ['idType', 'idNumber']
    };

    // Check top-level required fields
    for (const field of required) {
      if (!formData[field]?.trim()) {
        toast.error(`${field.replace(/([A-Z])/g, ' $1').replace(/^./, str => str.toUpperCase())} is required`);
        return false;
      }
    }

    // Check required sections
    for (const [section, fields] of Object.entries(requiredSections)) {
      for (const field of fields) {
        if (!formData[section][field]?.trim()) {
          toast.error(`${field.replace(/([A-Z])/g, ' $1').replace(/^./, str => str.toUpperCase())} is required`);
          return false;
        }
      }
    }

    // Email validation
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(formData.contact.email)) {
      toast.error('Please enter a valid email address');
      return false;
    }

    // TRN validation (if provided)
    if (formData.identity.trn && !/^\d{9}$/.test(formData.identity.trn)) {
      toast.error('TRN must be exactly 9 digits');
      return false;
    }

    return true;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!validateForm()) {
      return;
    }

    setLoading(true);
    try {
      const response = await personApi.register({
        ...formData,
        employment: formData.employment.status ? formData.employment : undefined
      });

      toast.success('Person registered successfully!');
      navigate(`/persons/${response.data.id}`);
    } catch (error) {
      console.error('Registration error:', error);
      const message = error.response?.data?.message || 'Registration failed';
      toast.error(message);
    } finally {
      setLoading(false);
    }
  };

  const genderOptions = [
    { value: 'MALE', label: 'Male' },
    { value: 'FEMALE', label: 'Female' },
    { value: 'OTHER', label: 'Other' }
  ];

  const idTypeOptions = [
    { value: 'PASSPORT', label: 'Passport' },
    { value: 'NATIONAL_ID', label: 'National ID' },
    { value: 'DRIVER_LICENSE', label: 'Driver\'s License' }
  ];

  const employmentStatusOptions = [
    { value: 'EMPLOYED', label: 'Employed' },
    { value: 'SELF_EMPLOYED', label: 'Self Employed' },
    { value: 'UNEMPLOYED', label: 'Unemployed' },
    { value: 'STUDENT', label: 'Student' },
    { value: 'RETIRED', label: 'Retired' }
  ];

  return (
    <div className="max-w-4xl mx-auto">
      {/* Header */}
      <div className="mb-8">
        <button
          onClick={() => navigate(-1)}
          className="btn btn-secondary mb-4"
        >
          <ArrowLeft className="w-4 h-4" />
          Back
        </button>
        <h1 className="text-3xl font-bold text-gray-900">Register New Person</h1>
        <p className="text-gray-600 mt-2">Complete the form below to start the KYC verification process</p>
      </div>

      <form onSubmit={handleSubmit} className="space-y-8">
        {/* Personal Information */}
        <div className="card">
          <div className="flex items-center mb-6">
            <User className="w-6 h-6 text-blue-600 mr-3" />
            <h2 className="text-xl font-semibold text-gray-900">Personal Information</h2>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            <div className="form-group">
              <label className="form-label">First Name *</label>
              <input
                type="text"
                name="firstName"
                value={formData.firstName}
                onChange={handleInputChange}
                className="form-input"
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Middle Name</label>
              <input
                type="text"
                name="middleName"
                value={formData.middleName}
                onChange={handleInputChange}
                className="form-input"
              />
            </div>

            <div className="form-group">
              <label className="form-label">Last Name *</label>
              <input
                type="text"
                name="lastName"
                value={formData.lastName}
                onChange={handleInputChange}
                className="form-input"
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Date of Birth *</label>
              <input
                type="date"
                name="dateOfBirth"
                value={formData.dateOfBirth}
                onChange={handleInputChange}
                className="form-input"
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Gender *</label>
              <select
                name="gender"
                value={formData.gender}
                onChange={handleInputChange}
                className="form-select"
                required
              >
                <option value="">Select Gender</option>
                {genderOptions.map(option => (
                  <option key={option.value} value={option.value}>
                    {option.label}
                  </option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Nationality *</label>
              <input
                type="text"
                name="nationality"
                value={formData.nationality}
                onChange={handleInputChange}
                className="form-input"
                required
              />
            </div>
          </div>
        </div>

        {/* Address Information */}
        <div className="card">
          <div className="flex items-center mb-6">
            <MapPin className="w-6 h-6 text-green-600 mr-3" />
            <h2 className="text-xl font-semibold text-gray-900">Address Information</h2>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
            <div className="form-group lg:col-span-2">
              <label className="form-label">Street Address *</label>
              <input
                type="text"
                name="street"
                value={formData.address.street}
                onChange={(e) => handleInputChange(e, 'address')}
                className="form-input"
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Parish *</label>
              <select
                name="parish"
                value={formData.address.parish}
                onChange={(e) => handleInputChange(e, 'address')}
                className="form-select"
                required
              >
                <option value="">Select Parish</option>
                {parishes.map(parish => (
                  <option key={parish} value={parish}>
                    {parish}
                  </option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Country *</label>
              <input
                type="text"
                name="country"
                value={formData.address.country}
                onChange={(e) => handleInputChange(e, 'address')}
                className="form-input"
                required
                readOnly
              />
            </div>
          </div>
        </div>

        {/* Contact Information */}
        <div className="card">
          <div className="flex items-center mb-6">
            <Phone className="w-6 h-6 text-purple-600 mr-3" />
            <h2 className="text-xl font-semibold text-gray-900">Contact Information</h2>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div className="form-group">
              <label className="form-label">Email Address *</label>
              <input
                type="email"
                name="email"
                value={formData.contact.email}
                onChange={(e) => handleInputChange(e, 'contact')}
                className="form-input"
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Phone Number *</label>
              <input
                type="tel"
                name="phoneNumber"
                value={formData.contact.phoneNumber}
                onChange={(e) => handleInputChange(e, 'contact')}
                className="form-input"
                placeholder="876-123-4567"
                required
              />
            </div>
          </div>
        </div>

        {/* Identity Information */}
        <div className="card">
          <div className="flex items-center mb-6">
            <CreditCard className="w-6 h-6 text-orange-600 mr-3" />
            <h2 className="text-xl font-semibold text-gray-900">Identity Information</h2>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div className="form-group">
              <label className="form-label">ID Type *</label>
              <select
                name="idType"
                value={formData.identity.idType}
                onChange={(e) => handleInputChange(e, 'identity')}
                className="form-select"
                required
              >
                <option value="">Select ID Type</option>
                {idTypeOptions.map(option => (
                  <option key={option.value} value={option.value}>
                    {option.label}
                  </option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">ID Number *</label>
              <input
                type="text"
                name="idNumber"
                value={formData.identity.idNumber}
                onChange={(e) => handleInputChange(e, 'identity')}
                className="form-input"
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">TRN (Tax Registration Number)</label>
              <input
                type="text"
                name="trn"
                value={formData.identity.trn}
                onChange={(e) => handleInputChange(e, 'identity')}
                className="form-input"
                placeholder="123456789"
                maxLength="9"
              />
              <p className="text-sm text-gray-500 mt-1">Must be exactly 9 digits</p>
            </div>

            <div className="form-group">
              <label className="form-label">Expiry Date</label>
              <input
                type="date"
                name="expiryDate"
                value={formData.identity.expiryDate}
                onChange={(e) => handleInputChange(e, 'identity')}
                className="form-input"
              />
            </div>
          </div>
        </div>

        {/* Employment Information */}
        <div className="card">
          <div className="flex items-center mb-6">
            <Briefcase className="w-6 h-6 text-red-600 mr-3" />
            <h2 className="text-xl font-semibold text-gray-900">Employment Information</h2>
            <span className="text-sm text-gray-500 ml-2">(Optional)</span>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div className="form-group">
              <label className="form-label">Employment Status</label>
              <select
                name="status"
                value={formData.employment.status}
                onChange={(e) => handleInputChange(e, 'employment')}
                className="form-select"
              >
                <option value="">Select Status</option>
                {employmentStatusOptions.map(option => (
                  <option key={option.value} value={option.value}>
                    {option.label}
                  </option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Employer Name</label>
              <input
                type="text"
                name="employerName"
                value={formData.employment.employerName}
                onChange={(e) => handleInputChange(e, 'employment')}
                className="form-input"
              />
            </div>

            <div className="form-group">
              <label className="form-label">Occupation</label>
              <input
                type="text"
                name="occupation"
                value={formData.employment.occupation}
                onChange={(e) => handleInputChange(e, 'employment')}
                className="form-input"
              />
            </div>

            <div className="form-group">
              <label className="form-label">Annual Income (JMD)</label>
              <input
                type="number"
                name="annualIncome"
                value={formData.employment.annualIncome}
                onChange={(e) => handleInputChange(e, 'employment')}
                className="form-input"
                min="0"
              />
            </div>
          </div>
        </div>

        {/* Submit Button */}
        <div className="flex justify-end space-x-4">
          <button
            type="button"
            onClick={() => navigate(-1)}
            className="btn btn-secondary"
            disabled={loading}
          >
            Cancel
          </button>
          <button
            type="submit"
            className="btn btn-primary"
            disabled={loading}
          >
            {loading ? (
              <LoadingSpinner size="sm" className="text-white" />
            ) : (
              <>
                <Save className="w-4 h-4" />
                Register Person
              </>
            )}
          </button>
        </div>
      </form>
    </div>
  );
};

export default PersonRegistration;