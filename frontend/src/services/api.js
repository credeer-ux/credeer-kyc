import axios from 'axios';

// Create axios instance with default config
const api = axios.create({
  baseURL: process.env.REACT_APP_API_URL || 'http://localhost:8080/api/v1',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor
api.interceptors.request.use(
  (config) => {
    console.log(`API Request: ${config.method?.toUpperCase()} ${config.url}`);
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Response interceptor
api.interceptors.response.use(
  (response) => {
    console.log(`API Response: ${response.status} ${response.config.url}`);
    return response;
  },
  (error) => {
    console.error(`API Error: ${error.response?.status} ${error.config?.url}`, error.response?.data);
    return Promise.reject(error);
  }
);

// Person API
export const personApi = {
  // Get all persons with pagination
  getAll: (params = {}) => {
    const { page = 0, size = 20, sortBy = 'id', sortDir = 'asc' } = params;
    return api.get('/persons', { params: { page, size, sortBy, sortDir } });
  },

  // Get person by ID
  getById: (id) => api.get(`/persons/${id}`),

  // Get person by TRN
  getByTrn: (trn) => api.get(`/persons/trn/${trn}`),

  // Get persons by status
  getByStatus: (status) => api.get(`/persons/status/${status}`),

  // Register new person
  register: (personData) => api.post('/persons', personData),

  // Update person
  update: (id, personData) => api.put(`/persons/${id}`, personData),

  // Update KYC status
  updateStatus: (id, statusData) => api.patch(`/persons/${id}/status`, statusData),

  // Start verification process
  verify: (id) => api.post(`/persons/${id}/verify`),
};

// Document API
export const documentApi = {
  // Upload document
  upload: (formData) => {
    return api.post('/documents', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },

  // Get document by ID
  getById: (id) => api.get(`/documents/${id}`),

  // Get documents for person
  getByPersonId: (personId) => api.get(`/documents/person/${personId}`),

  // Get documents by status
  getByStatus: (status) => api.get(`/documents/status/${status}`),

  // Download document
  download: (id) => api.get(`/documents/${id}/download`, { responseType: 'blob' }),

  // Verify document
  verify: (id, data) => api.post(`/documents/${id}/verify`, data),

  // Reject document
  reject: (id, data) => api.post(`/documents/${id}/reject`, data),

  // Delete document
  delete: (id) => api.delete(`/documents/${id}`),

  // Get statistics
  getStatistics: () => api.get('/documents/statistics'),

  // Get document types
  getTypes: () => api.get('/documents/types'),
};

// Verification API
export const verificationApi = {
  // TRN verification
  verifyTrn: (data) => api.post('/verification/trn', data),

  // Address verification
  verifyAddress: (data) => api.post('/verification/address', data),

  // Identity verification
  verifyIdentity: (data) => api.post('/verification/identity', data),

  // Full verification for person
  fullVerification: (personId) => api.post(`/verification/person/${personId}/full`),

  // Check TRN status
  checkTrnStatus: (trn) => api.get(`/verification/trn/${trn}/status`),

  // Standardize address
  standardizeAddress: (street, parish) => 
    api.get('/verification/address/standardize', { params: { street, parish } }),
};

// Real API Integration
export const realApiService = {
  // Get integration status
  getStatus: () => api.get('/real-integrations/status'),

  // Enhanced verification
  enhancedVerification: (personId, formData) => {
    return api.post(`/real-integrations/${personId}/enhanced-verification`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },

  // Trulioo verification
  truliooVerify: (data) => api.post('/real-integrations/trulioo/verify-identity', data),

  // Get Jamaica data sources
  getJamaicaSources: () => api.get('/real-integrations/trulioo/jamaica-sources'),

  // Jumio document verification
  jumioVerifyDocument: (formData) => {
    return api.post('/real-integrations/jumio/verify-document', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },

  // Jumio face matching
  jumioFaceMatch: (formData) => {
    return api.post('/real-integrations/jumio/face-match', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },

  // Onfido create applicant
  onfidoCreateApplicant: (data) => api.post('/real-integrations/onfido/create-applicant', data),

  // AWS Textract analysis
  textractAnalyze: (formData) => {
    return api.post('/real-integrations/textract/analyze', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },

  // Twilio send SMS
  twilioSendSms: (data) => api.post('/real-integrations/twilio/send-verification', data),

  // Twilio verify code
  twilioVerifyCode: (data) => api.post('/real-integrations/twilio/verify-code', data),

  // Jamaica Government TRN verification
  jamaicaGovVerifyTrn: (data) => api.post('/real-integrations/jamaica-gov/verify-trn', data),

  // Document verification with OCR
  documentVerification: (formData) => {
    return api.post('/real-integrations/document-verification', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
};

// Statistics API
export const statisticsApi = {
  // Get KYC statistics
  getKycStats: () => api.get('/kyc/statistics'),

  // Get document statistics
  getDocumentStats: () => api.get('/documents/statistics'),
};

// Validation API
export const validationApi = {
  // Get Jamaica parishes
  getParishes: () => api.get('/validation/parishes'),

  // Validate TRN
  validateTrn: (data) => api.post('/validation/trn', data),

  // Validate phone number
  validatePhone: (data) => api.post('/validation/phone', data),

  // Validate parish
  validateParish: (data) => api.post('/validation/parish', data),
};

// Health check
export const healthApi = {
  check: () => api.get('/health'),
};

export default api;