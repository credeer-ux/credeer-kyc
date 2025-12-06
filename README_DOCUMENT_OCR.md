# Document Upload & OCR System Documentation

## Overview
The KYC Document Upload and OCR system provides comprehensive document management capabilities with automated text extraction and verification for Jamaica's KYC requirements.

## System Architecture

### 1. Document Management Entity Model

**Document Entity**:
- File metadata (name, size, type, path)
- Document categorization (19 different document types)
- Processing status tracking
- OCR results storage
- Verification status and audit trail
- Checksum-based duplicate prevention

**Document Types Supported**:
```
Identity Documents: PASSPORT, NATIONAL_ID, DRIVER_LICENSE, VOTER_ID
Address Proofs: UTILITY_BILL, BANK_STATEMENT, LEASE_AGREEMENT, PROPERTY_TAX_BILL
Employment: EMPLOYMENT_LETTER, PAYSLIP, BUSINESS_REGISTRATION, TAX_COMPLIANCE_CERTIFICATE
Photos: PASSPORT_PHOTO, SELFIE_WITH_ID
Certificates: BIRTH_CERTIFICATE, MARRIAGE_CERTIFICATE, POLICE_RECORD, REFERENCE_LETTER
Other: OTHER
```

**Document Status Flow**:
```
UPLOADED → PROCESSING → OCR_COMPLETED → VALIDATED → VERIFIED
                     ↓               ↓
                   REJECTED    VERIFICATION_PENDING
```

### 2. File Storage System

**Features**:
- Organized directory structure: `uploads/YYYY/MM/DD/personId/`
- Unique filename generation with UUIDs
- File validation (type, size limits)
- Checksum calculation for duplicate detection
- Secure file access via download endpoints

**Supported File Types**:
- Images: JPEG, PNG, GIF, WebP
- Documents: PDF, DOC, DOCX
- Maximum file size: 10MB

### 3. OCR Processing Engine

**Intelligent Text Extraction**:
- Document type-specific pattern recognition
- Multi-engine support (Tesseract, AWS Textract, Google Vision)
- Async processing for performance
- Confidence scoring
- Structured data extraction

**Jamaica-Specific Pattern Recognition**:

#### Passport Patterns:
- Passport Number: `J1234567`
- Name extraction from surname/given names fields
- Date formats: `DD/MM/YYYY`
- Authority: `PASSPORT IMMIGRATION & CITIZENSHIP AGENCY`

#### Driver's License Patterns:
- License Number: `DL987654321`
- Issue/Expiry dates
- Address extraction
- Authority: `ISLAND TRAFFIC AUTHORITY`

#### National ID Patterns:
- ID Number: `ID123456789`
- Name and DOB extraction
- Authority: `ELECTORAL OFFICE OF JAMAICA`

#### TRN Certificate Patterns:
- TRN: 9-digit format `123456789`
- Taxpayer name extraction

### 4. Document Validation System

**Multi-layer Validation**:
1. **File Validation**: Type, size, format checks
2. **OCR Quality**: Confidence threshold validation
3. **Content Validation**: Required field extraction verification
4. **Business Rules**: Document-specific validation logic

**Confidence Scoring**:
- Base confidence: 70%
- Field extraction bonuses: +10% per critical field
- File quality factors: PDF format (+5%), file size (+2%)
- Final confidence capped at 100%

## API Endpoints

### Document Upload
```bash
POST /api/v1/documents
Content-Type: multipart/form-data

Parameters:
- file: Document file (multipart)
- documentType: Document type enum
- personId: Person ID (required)
- description: Optional description
```

### Document Management
```bash
# Get document by ID
GET /api/v1/documents/{id}

# Get all documents for a person
GET /api/v1/documents/person/{personId}

# Get documents by type for person
GET /api/v1/documents/person/{personId}/type/{documentType}

# Get documents by status
GET /api/v1/documents/status/{status}

# Get all documents (paginated)
GET /api/v1/documents?page=0&size=20&sortBy=uploadedAt&sortDir=desc
```

### Document Verification
```bash
# Verify document
POST /api/v1/documents/{id}/verify
{
  "verifiedBy": "admin@credeer.com"
}

# Reject document
POST /api/v1/documents/{id}/reject
{
  "rejectedBy": "admin@credeer.com",
  "rejectionReason": "Document unclear"
}
```

### File Operations
```bash
# Download document
GET /api/v1/documents/{id}/download

# Delete document
DELETE /api/v1/documents/{id}
```

### Statistics & Metadata
```bash
# Get document statistics
GET /api/v1/documents/statistics

# Get available document types
GET /api/v1/documents/types

# Get available statuses
GET /api/v1/documents/statuses
```

## OCR Processing Workflow

### 1. Upload Phase
1. File validation (type, size, format)
2. Duplicate detection via checksum
3. Secure file storage with organized structure
4. Database record creation with UPLOADED status

### 2. Processing Phase (Async)
1. Status update to PROCESSING
2. OCR engine invocation with document type awareness
3. Text extraction with pattern matching
4. Structured data extraction
5. Confidence calculation
6. Status update to OCR_COMPLETED

### 3. Validation Phase
1. OCR quality assessment
2. Required field validation
3. Business rule validation
4. Status determination (VALIDATED vs VERIFICATION_PENDING)

### 4. Verification Phase (Manual)
1. Human review for edge cases
2. Verification or rejection with audit trail
3. Final status update (VERIFIED or REJECTED)

## Extracted Data Structure

```json
{
  "ocrResult": {
    "fullText": "Complete OCR extracted text",
    "documentNumber": "J1234567",
    "holderName": "SARAH MICHELLE WILLIAMS",
    "dateOfBirth": "22/03/1988",
    "expiryDate": "31/12/2029",
    "issueDate": "01/01/2020",
    "confidence": 0.95,
    "processingTime": "2350ms"
  }
}
```

## Configuration

### Application Properties
```yaml
# File upload settings
spring:
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 15MB

# Storage configuration  
file:
  upload:
    dir: ./uploads
  max-size: 10485760

# OCR configuration
ocr:
  enabled: false  # Demo mode
  engine: TESSERACT
  tesseract:
    data-path: /usr/share/tesseract-ocr/tessdata
    language: eng
```

### Production OCR Integration

#### Tesseract Setup:
```bash
# Ubuntu/Debian
sudo apt-get install tesseract-ocr tesseract-ocr-eng

# macOS
brew install tesseract

# Set ocr.enabled=true in application.yml
```

#### AWS Textract Integration:
```yaml
ocr:
  engine: AWS_TEXTRACT
aws:
  region: us-east-1
  access-key: ${AWS_ACCESS_KEY}
  secret-key: ${AWS_SECRET_KEY}
```

#### Google Vision API:
```yaml
ocr:
  engine: GOOGLE_VISION
google:
  credentials-path: ${GOOGLE_CREDENTIALS_PATH}
```

## Demo Mode Features

**Simulated OCR Results**:
- Realistic processing times (1-3 seconds)
- Document type-specific generated text
- Pattern-based data extraction
- Confidence scoring simulation
- Error condition testing

**Test Scenarios**:
- Valid passport with all fields extracted
- Driver's license with expiry date handling
- Utility bills with address extraction
- Low-quality documents with reduced confidence

## Security & Compliance

### File Security
- Organized storage structure prevents path traversal
- Checksum validation prevents tampering
- Access control via download endpoints
- File type validation prevents malicious uploads

### Data Privacy
- OCR text stored securely
- Audit trail for all document operations
- Soft delete options for compliance
- Encryption at rest (configurable)

### Audit Trail
- Complete document lifecycle tracking
- Verification history with timestamps
- User attribution for all actions
- Processing time and confidence logging

## Performance Characteristics

### Processing Times (Demo Mode)
- Passport: 2-3 seconds
- Driver's License: 1.5-2.3 seconds  
- National ID: 1.2-1.8 seconds
- Utility Bills: 1-1.5 seconds

### Scalability Features
- Async processing prevents blocking
- Configurable thread pools
- File storage optimization
- Database indexing on key fields

### Error Handling
- Graceful OCR failure recovery
- Automatic retry mechanisms
- Comprehensive error logging
- User-friendly error messages

## Integration Points

### Person Entity Integration
- Bidirectional relationship with Person entity
- Document verification impacts KYC status
- Bulk document operations per person
- Document-based verification workflows

### KYC Workflow Integration
- Document requirements by verification level
- Automatic status updates based on document verification
- Document expiry monitoring
- Compliance reporting

## Jamaica-Specific Features

### Government Document Support
- All major Jamaican identity documents
- Authority recognition (PICA, ITA, EOJ, TAJ)
- Parish-specific address validation
- TRN format validation and extraction

### Local Compliance
- Data retention policies
- Privacy regulations compliance
- Government reporting formats
- Audit trail requirements

## Usage Examples

### Complete Document Upload Workflow
```bash
# 1. Upload passport document
curl -X POST http://localhost:8080/api/v1/documents \
  -F "file=@passport.jpg" \
  -F "documentType=PASSPORT" \
  -F "personId=1"

# 2. Check processing status
curl http://localhost:8080/api/v1/documents/1

# 3. Verify document after review
curl -X POST http://localhost:8080/api/v1/documents/1/verify \
  -H "Content-Type: application/json" \
  -d '{"verifiedBy": "admin@credeer.com"}'

# 4. Download verified document
curl http://localhost:8080/api/v1/documents/1/download -o verified_passport.jpg
```

This document upload and OCR system provides a robust foundation for automated document processing in Jamaica's KYC infrastructure, with the flexibility to integrate real OCR engines and scale to production requirements.