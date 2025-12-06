import React, { useState, useCallback } from 'react';
import { useDropzone } from 'react-dropzone';
import { Upload, FileText, Image, CheckCircle, X, Eye } from 'lucide-react';
import toast from 'react-hot-toast';
import { documentApi, personApi } from '../services/api';
import LoadingSpinner from '../components/LoadingSpinner';

const DocumentUpload = () => {
  const [selectedPersonId, setSelectedPersonId] = useState('');
  const [documentType, setDocumentType] = useState('');
  const [uploading, setUploading] = useState(false);
  const [uploadedFiles, setUploadedFiles] = useState([]);
  const [persons, setPersons] = useState([]);

  React.useEffect(() => {
    loadPersons();
  }, []);

  const loadPersons = async () => {
    try {
      const response = await personApi.getAll({ size: 100 });
      setPersons(response.data.content || []);
    } catch (error) {
      console.error('Error loading persons:', error);
    }
  };

  const onDrop = useCallback(async (acceptedFiles) => {
    if (!selectedPersonId || !documentType) {
      toast.error('Please select a person and document type first');
      return;
    }

    setUploading(true);
    
    try {
      for (const file of acceptedFiles) {
        const formData = new FormData();
        formData.append('file', file);
        formData.append('personId', selectedPersonId);
        formData.append('documentType', documentType);
        
        const response = await documentApi.upload(formData);
        
        setUploadedFiles(prev => [...prev, {
          id: response.data.id,
          name: file.name,
          size: file.size,
          type: documentType,
          status: 'UPLOADED',
          uploadedAt: new Date()
        }]);
      }
      
      toast.success(`${acceptedFiles.length} file(s) uploaded successfully`);
    } catch (error) {
      console.error('Upload error:', error);
      toast.error('Upload failed: ' + (error.response?.data?.message || error.message));
    } finally {
      setUploading(false);
    }
  }, [selectedPersonId, documentType]);

  const { getRootProps, getInputProps, isDragActive } = useDropzone({
    onDrop,
    accept: {
      'image/*': ['.jpeg', '.jpg', '.png', '.gif'],
      'application/pdf': ['.pdf']
    },
    maxSize: 10485760, // 10MB
    multiple: true
  });

  const documentTypes = [
    { value: 'PASSPORT', label: 'Passport' },
    { value: 'NATIONAL_ID', label: 'National ID' },
    { value: 'DRIVER_LICENSE', label: 'Driver\'s License' },
    { value: 'UTILITY_BILL', label: 'Utility Bill' },
    { value: 'BANK_STATEMENT', label: 'Bank Statement' },
    { value: 'EMPLOYMENT_LETTER', label: 'Employment Letter' },
    { value: 'PASSPORT_PHOTO', label: 'Passport Photo' },
    { value: 'SELFIE_WITH_ID', label: 'Selfie with ID' }
  ];

  const formatFileSize = (bytes) => {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div>
        <h1 className="text-3xl font-bold text-gray-900">Document Upload</h1>
        <p className="text-gray-600 mt-2">
          Upload identity documents and supporting materials for KYC verification
        </p>
      </div>

      {/* Upload Configuration */}
      <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
        <h2 className="text-xl font-semibold text-gray-900 mb-4">Upload Configuration</h2>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div className="form-group">
            <label className="form-label">Select Person *</label>
            <select
              value={selectedPersonId}
              onChange={(e) => setSelectedPersonId(e.target.value)}
              className="form-select"
              required
            >
              <option value="">Choose a person...</option>
              {persons.map(person => (
                <option key={person.id} value={person.id}>
                  {person.firstName} {person.lastName} - {person.identity?.trn || 'No TRN'}
                </option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label className="form-label">Document Type *</label>
            <select
              value={documentType}
              onChange={(e) => setDocumentType(e.target.value)}
              className="form-select"
              required
            >
              <option value="">Choose document type...</option>
              {documentTypes.map(type => (
                <option key={type.value} value={type.value}>
                  {type.label}
                </option>
              ))}
            </select>
          </div>
        </div>
      </div>

      {/* Upload Area */}
      <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
        <h2 className="text-xl font-semibold text-gray-900 mb-4">Upload Files</h2>
        
        <div
          {...getRootProps()}
          className={`
            border-2 border-dashed rounded-lg p-8 text-center cursor-pointer transition-colors
            ${isDragActive 
              ? 'border-blue-400 bg-blue-50' 
              : 'border-gray-300 hover:border-gray-400 hover:bg-gray-50'
            }
          `}
        >
          <input {...getInputProps()} />
          
          {uploading ? (
            <div className="space-y-4">
              <LoadingSpinner size="lg" className="mx-auto" />
              <p className="text-lg font-medium text-gray-700">Uploading files...</p>
            </div>
          ) : (
            <div className="space-y-4">
              <Upload className="w-12 h-12 text-gray-400 mx-auto" />
              <div>
                <p className="text-lg font-medium text-gray-700">
                  {isDragActive ? 'Drop files here' : 'Drag & drop files here'}
                </p>
                <p className="text-gray-500">or click to browse</p>
              </div>
              <div className="text-sm text-gray-500">
                Supported: JPEG, PNG, GIF, PDF • Max size: 10MB per file
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Upload Requirements */}
      <div className="bg-yellow-50 rounded-xl p-6 border border-yellow-200">
        <h3 className="text-lg font-semibold text-yellow-800 mb-4">Upload Requirements</h3>
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4 text-sm text-yellow-700">
          <div>
            <h4 className="font-medium mb-2">File Requirements:</h4>
            <ul className="space-y-1">
              <li>• Clear, high-resolution images</li>
              <li>• All document corners visible</li>
              <li>• No glare or shadows</li>
              <li>• Text must be readable</li>
            </ul>
          </div>
          <div>
            <h4 className="font-medium mb-2">Document Types:</h4>
            <ul className="space-y-1">
              <li>• Identity documents (front & back)</li>
              <li>• Proof of address (recent)</li>
              <li>• Employment verification</li>
              <li>• Passport-style photos</li>
            </ul>
          </div>
        </div>
      </div>

      {/* Uploaded Files */}
      {uploadedFiles.length > 0 && (
        <div className="bg-white rounded-xl p-6 shadow-lg border border-gray-200">
          <h2 className="text-xl font-semibold text-gray-900 mb-4">Recently Uploaded</h2>
          <div className="space-y-4">
            {uploadedFiles.map((file) => (
              <div key={file.id} className="flex items-center justify-between p-4 bg-gray-50 rounded-lg">
                <div className="flex items-center space-x-3">
                  <div className="p-2 bg-green-100 rounded-lg">
                    {file.name.toLowerCase().includes('.pdf') ? (
                      <FileText className="w-5 h-5 text-green-600" />
                    ) : (
                      <Image className="w-5 h-5 text-green-600" />
                    )}
                  </div>
                  <div>
                    <p className="font-medium text-gray-900">{file.name}</p>
                    <p className="text-sm text-gray-600">
                      {file.type} • {formatFileSize(file.size)}
                    </p>
                  </div>
                </div>
                <div className="flex items-center space-x-2">
                  <div className="flex items-center space-x-1 text-green-600">
                    <CheckCircle className="w-4 h-4" />
                    <span className="text-sm">Uploaded</span>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
};

export default DocumentUpload;