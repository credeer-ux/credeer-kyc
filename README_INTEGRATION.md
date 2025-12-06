# KYC Integration Services Documentation

## Overview
The KYC Integration Services provide automated verification capabilities for Jamaica-specific identity verification, connecting to government databases and third-party services.

## Integration Services Implemented

### 1. TRN Verification Service
**Purpose**: Verify Tax Registration Numbers against Jamaica Tax Administration (TAJ) systems

**Features**:
- Real-time TRN validation
- Status checking (ACTIVE, INACTIVE, SUSPENDED)
- Name matching with TRN records
- Async processing for performance

**Demo Responses**:
- Valid TRNs: Return ACTIVE status with holder details
- `000000000`: Returns NOT_FOUND
- `111111111`: Returns INACTIVE
- `999999999`: Returns SUSPENDED

### 2. Address Verification Service
**Purpose**: Verify and standardize Jamaica addresses using Postal Service data

**Features**:
- Address standardization
- Parish validation
- Geographic coordinates
- Postal code generation
- Verification scoring (HIGH/MEDIUM/LOW)

**Jamaica-Specific Features**:
- All 14 parishes supported
- Parish-based postal codes (JMKIN, JMSAN, etc.)
- Coordinate mapping for each parish

### 3. Identity Document Verification
**Purpose**: Verify identity documents against government databases

**Supported Documents**:
- **Passports**: Immigration Department verification
- **Driver's License**: Island Traffic Authority (ITA) verification  
- **National ID**: Electoral Office of Jamaica (EOJ) verification

**Features**:
- Document validity checking
- Expiry date validation
- Name and DOB matching
- Match scoring system

### 4. KYC Verification Orchestrator
**Purpose**: Coordinate full KYC verification process

**Features**:
- Parallel execution of all verifications
- Comprehensive scoring system (300 points total)
- Auto-status updates based on results
- Detailed verification reports

## API Endpoints

### Individual Verification Services

#### TRN Verification
```bash
POST /api/v1/verification/trn
{
  "trn": "123456789",
  "firstName": "John",
  "lastName": "Brown",
  "dateOfBirth": "1990-05-15",
  "requestId": "req-001",
  "source": "KYC_VERIFICATION"
}
```

#### Address Verification
```bash
POST /api/v1/verification/address
{
  "street": "123 Hope Road",
  "parish": "Kingston",
  "country": "Jamaica",
  "requestId": "req-002"
}
```

#### Identity Document Verification
```bash
POST /api/v1/verification/identity
{
  "idType": "NATIONAL_ID",
  "idNumber": "ID123456789",
  "firstName": "John",
  "lastName": "Brown", 
  "dateOfBirth": "1990-05-15",
  "expiryDate": "2030-12-31",
  "requestId": "req-003"
}
```

### Full KYC Verification

#### Person Verification (Integrated)
```bash
POST /api/v1/persons/{personId}/verify
```

#### Standalone Verification
```bash
POST /api/v1/verification/person/{personId}/full
```

### Utility Endpoints

#### Check TRN Status
```bash
GET /api/v1/verification/trn/{trn}/status
```

#### Standardize Address
```bash
GET /api/v1/verification/address/standardize?street=123%20Hope%20Road&parish=Kingston
```

## Verification Scoring System

### Scoring Breakdown (300 points total):

**TRN Verification (100 points)**:
- Valid & Active: 100 points
- Valid but Inactive: 50 points
- Invalid/Not Found: 0 points

**Address Verification (100 points)**:
- HIGH confidence: 100 points
- MEDIUM confidence: 75 points
- LOW confidence: 50 points
- Invalid: 0 points

**Identity Document (100 points)**:
- HIGH match: 100 points
- MEDIUM match: 75 points
- LOW match: 50 points
- Invalid: 0 points

### Overall Status Classification:
- **VERIFIED**: ≥80% (240+ points)
- **PARTIAL**: 60-79% (180-239 points)  
- **FAILED**: <60% (<180 points)

## Auto-Status Updates

The system automatically updates KYC status based on verification results:

- **VERIFIED** (≥80%): Person status → `VERIFIED`, Identity status → `VERIFIED`
- **PARTIAL** (60-79%): Person status → `PENDING`, Identity status → `PENDING`
- **FAILED** (<60%): Person status → `REJECTED`, Identity status → `REJECTED`

## Configuration

### Environment Variables
```bash
# TAJ (Tax Administration Jamaica)
TAJ_API_KEY=your_taj_api_key
INTEGRATION_TAJ_ENABLED=true

# Jamaica Postal Service
POSTAL_API_KEY=your_postal_api_key
INTEGRATION_POSTAL_ENABLED=true

# Immigration Department
IMMIGRATION_API_KEY=your_immigration_api_key

# Island Traffic Authority
ITA_API_KEY=your_ita_api_key

# Electoral Office of Jamaica
EOJ_API_KEY=your_eoj_api_key
```

### Application Properties
```yaml
integration:
  taj:
    enabled: false  # Set to true for production
    base-url: https://api.taj.gov.jm
    timeout: 30000
    
  postal:
    enabled: false
    base-url: https://api.jamaicapost.gov.jm
    timeout: 20000
```

## Demo Mode

Currently running in **DEMO MODE** with simulated responses:

- All external API calls are simulated
- Realistic response times (800-1200ms)
- Pattern-based demo responses for testing
- Full verification workflow functional

## Production Readiness

### To Enable Production APIs:
1. Set `integration.{service}.enabled=true` in configuration
2. Provide real API keys via environment variables
3. Configure actual service base URLs
4. Test with real government API endpoints

### Security Considerations:
- API keys stored securely
- Request/response logging for audit trails
- Rate limiting implementation
- Circuit breaker patterns for resilience
- Timeout configurations for stability

## Error Handling

### Common Error Responses:

**Service Unavailable**:
```json
{
  "isValid": false,
  "errorMessage": "TAJ service temporarily unavailable",
  "errorCode": "TAJ_503"
}
```

**Invalid Input**:
```json
{
  "isValid": false,
  "errorMessage": "Invalid TRN format. Must be 9 digits.",
  "errorCode": "TRN_001"
}
```

## Monitoring & Audit

### Verification Audit Service
- Logs all verification requests and responses
- Tracks processing times
- Success/failure rates
- Request correlation IDs for tracing

### Performance Metrics
- Average verification time: ~1-3 seconds
- Parallel processing of all verification types
- Async execution prevents blocking
- Configurable thread pool (5-15 threads)

## Jamaica Government API Integration Points

### Planned Real Integrations:

1. **Tax Administration Jamaica (TAJ)**
   - TRN validation and status checking
   - Taxpayer information verification

2. **Jamaica Postal Corporation**
   - Address standardization
   - Postal code validation

3. **Passport Immigration & Citizenship Agency (PICA)**
   - Passport verification
   - Immigration status checking

4. **Island Traffic Authority (ITA)**
   - Driver's license verification
   - License status and validity

5. **Electoral Office of Jamaica (EOJ)**
   - Voter ID verification
   - Electoral registration status

## Usage Examples

### Full Person Verification
```bash
# Start verification for person ID 1
curl -X POST http://localhost:8080/api/v1/persons/1/verify

# Response includes detailed verification results:
{
  "requestId": "uuid-12345",
  "personId": 1,
  "overallStatus": "VERIFIED",
  "overallScore": 275,
  "maxScore": 300,
  "verificationPercentage": 91.67,
  "trnVerification": { ... },
  "addressVerification": { ... },
  "identityVerification": { ... }
}
```

This integration system provides a robust foundation for automated KYC verification in Jamaica, with the flexibility to enable real government API integrations when ready for production deployment.