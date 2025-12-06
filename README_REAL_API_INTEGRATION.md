# Real-Life API Integration Guide

## Overview
This comprehensive guide covers the integration of multiple real-world APIs for KYC verification in Jamaica. The system connects to government services, international verification providers, and cloud services for complete identity verification.

## Integrated Services

### 🏛️ Government APIs (Jamaica)

#### 1. Tax Administration Jamaica (TAJ)
**Purpose**: TRN (Tax Registration Number) verification
**API Endpoint**: `https://services.taj.gov.jm/api/v1/trn/verify`
**Authentication**: API Key
**Features**:
- Real-time TRN validation
- Taxpayer status verification
- Name matching confirmation
- Tax compliance checking

**Production Setup**:
```yaml
integration:
  taj:
    enabled: true
    base-url: https://services.taj.gov.jm/api
    api-key: ${TAJ_API_KEY}
```

#### 2. Electoral Office of Jamaica (EOJ) 
**Purpose**: National ID/Voter ID verification
**API Endpoint**: `https://eoj.com.jm/api/v1/voter/verify`
**Authentication**: API Key
**Features**:
- Voter registration verification
- National ID validation
- Electoral district information

#### 3. Island Traffic Authority (ITA)
**Purpose**: Driver's license verification
**API Endpoint**: `https://ita.gov.jm/api/v1/license/verify`
**Authentication**: API Key
**Features**:
- License validity checking
- Class verification
- Suspension/restriction status

#### 4. Passport Immigration & Citizenship Agency (PICA)
**Purpose**: Passport verification
**API Endpoint**: `https://api.pica.gov.jm/v1/passport/verify`
**Authentication**: OAuth 2.0
**Features**:
- Passport authenticity verification
- Travel document validation
- Citizenship confirmation

### 🌍 International Verification Services

#### 1. Trulioo GlobalGateway
**Purpose**: Global identity verification
**API Endpoint**: `https://api.globaldatacompany.com`
**Authentication**: API Key
**Features**:
- 195+ countries coverage
- Government database access
- Real-time verification
- Risk scoring

**Production Setup**:
```bash
# Environment variables
TRULIOO_API_KEY=your_api_key_here

# Test credentials available at: https://www.trulioo.com/developers
```

**Usage Example**:
```bash
curl -X POST https://your-api.com/api/v1/real-integrations/trulioo/verify-identity \
-H "Content-Type: application/json" \
-d '{
  "firstName": "John",
  "lastName": "Brown",
  "dateOfBirth": "1990-05-15",
  "idNumber": "J1234567",
  "idType": "PASSPORT"
}'
```

#### 2. Jumio Netverify
**Purpose**: AI-powered document verification and biometric matching
**API Endpoint**: `https://netverify.com/api`
**Authentication**: Basic Auth (API Token + Secret)
**Features**:
- 4000+ document types supported
- Real-time fraud detection
- Biometric face matching
- Liveness detection

**Production Setup**:
```bash
JUMIO_API_TOKEN=your_api_token
JUMIO_API_SECRET=your_api_secret

# Get sandbox credentials: https://www.jumio.com/contact/
```

#### 3. Onfido Identity Verification
**Purpose**: AI-powered identity verification
**API Endpoint**: `https://api.onfido.com/v3.6`
**Authentication**: API Key
**Features**:
- Document verification
- Biometric verification
- Video verification
- Real-time decision engine

**Production Setup**:
```bash
ONFIDO_API_KEY=your_api_key

# Sandbox access: https://onfido.com/signup/
```

### ☁️ Cloud Services

#### 1. AWS Textract
**Purpose**: Advanced OCR and document analysis
**Authentication**: AWS Access Keys
**Features**:
- Text extraction from images/PDFs
- Form data extraction
- Table recognition
- Handwriting recognition

**Production Setup**:
```bash
AWS_ACCESS_KEY=your_access_key
AWS_SECRET_KEY=your_secret_key
AWS_REGION=us-east-1

# Setup: https://aws.amazon.com/textract/
```

#### 2. Twilio Verify
**Purpose**: Phone number verification via SMS/Voice
**API Endpoint**: `https://verify.twilio.com/v2`
**Authentication**: Basic Auth (Account SID + Auth Token)
**Features**:
- Global SMS delivery
- Voice verification
- Rate limiting protection
- Analytics dashboard

**Production Setup**:
```bash
TWILIO_ACCOUNT_SID=your_account_sid
TWILIO_AUTH_TOKEN=your_auth_token
TWILIO_VERIFY_SID=your_verify_service_sid

# Get credentials: https://www.twilio.com/console
```

## API Endpoints

### Enhanced Verification Workflow
```bash
# Complete KYC verification with multiple providers
POST /api/v1/real-integrations/{personId}/enhanced-verification
Content-Type: multipart/form-data

# Parameters:
# - documentImage: Document photo (multipart file)
# - selfieImage: Selfie photo (multipart file)

# Response: Complete verification report with scores
{
  "sessionId": "uuid",
  "personId": 1,
  "status": "FULLY_VERIFIED",
  "overallScore": 92.5,
  "scorePercentage": 92.5,
  "trnVerification": {...},
  "documentVerifications": [...],
  "biometricVerification": {...},
  "phoneVerification": {...}
}
```

### Individual Service Testing

#### Document Verification
```bash
# Multi-provider document verification
POST /api/v1/real-integrations/document-verification
Content-Type: multipart/form-data

curl -X POST http://localhost:8080/api/v1/real-integrations/document-verification \
  -F "document=@passport.jpg" \
  -F "documentType=PASSPORT"
```

#### Phone Verification
```bash
# Send SMS verification code
POST /api/v1/real-integrations/twilio/send-verification
{
  "phoneNumber": "+1876234567"
}

# Verify SMS code
POST /api/v1/real-integrations/twilio/verify-code
{
  "phoneNumber": "+1876234567",
  "code": "123456"
}
```

#### Biometric Verification
```bash
# Face matching with Jumio
POST /api/v1/real-integrations/jumio/face-match
Content-Type: multipart/form-data

curl -X POST http://localhost:8080/api/v1/real-integrations/jumio/face-match \
  -F "documentPhoto=@id_photo.jpg" \
  -F "selfiePhoto=@selfie.jpg"
```

## Production Deployment Guide

### 1. Environment Configuration

**Create `.env` file**:
```bash
# Jamaica Government APIs
TAJ_API_KEY=your_taj_api_key
EOJ_API_KEY=your_eoj_api_key
ITA_API_KEY=your_ita_api_key
IMMIGRATION_API_KEY=your_immigration_key

# International Services
TRULIOO_API_KEY=your_trulioo_key
JUMIO_API_TOKEN=your_jumio_token
JUMIO_API_SECRET=your_jumio_secret
ONFIDO_API_KEY=your_onfido_key

# Cloud Services
AWS_ACCESS_KEY=your_aws_access_key
AWS_SECRET_KEY=your_aws_secret_key
TWILIO_ACCOUNT_SID=your_twilio_sid
TWILIO_AUTH_TOKEN=your_twilio_token
TWILIO_VERIFY_SID=your_verify_sid
```

**Update `application.yml`**:
```yaml
integration:
  government:
    enabled: true
  trulioo:
    enabled: true
  jumio:
    enabled: true
  onfido:
    enabled: true
  aws:
    textract:
      enabled: true
  twilio:
    enabled: true
```

### 2. API Rate Limiting & Circuit Breakers

**Implemented Features**:
- Rate limiting: 100 requests/minute per API
- Circuit breakers for service resilience
- Automatic retry with exponential backoff
- Request timeout management

**Configuration**:
```yaml
resilience4j:
  circuitbreaker:
    instances:
      trulioo:
        failure-rate-threshold: 50
        wait-duration-in-open-state: 30s
      jumio:
        failure-rate-threshold: 60
        wait-duration-in-open-state: 60s
```

### 3. Monitoring & Analytics

**Metrics Available**:
- API response times
- Success/failure rates
- Circuit breaker status
- Verification accuracy scores

**Health Checks**:
```bash
GET /actuator/health
GET /actuator/circuitbreakers
GET /api/v1/real-integrations/status
```

## Cost Management

### Typical API Costs (2024 pricing):

**Trulioo**: $1.50 - $3.00 per verification
**Jumio**: $2.00 - $5.00 per verification  
**Onfido**: $2.50 - $4.50 per verification
**AWS Textract**: $0.0015 per page
**Twilio Verify**: $0.05 per verification

### Cost Optimization Strategies:

1. **Tiered Verification**:
   - Use government APIs first (lower cost)
   - Escalate to premium services for edge cases

2. **Caching**:
   - Cache verified results for 30 days
   - Avoid duplicate verifications

3. **Batch Processing**:
   - Group verifications where possible
   - Use scheduled processing for non-urgent checks

## Error Handling & Fallbacks

### Graceful Degradation:
```java
// If Trulioo fails, fallback to Jumio
// If all external services fail, use local verification
// Maintain audit trail of all attempts
```

### Error Response Codes:
- `200`: Verification successful
- `202`: Verification in progress
- `400`: Invalid input data
- `429`: Rate limit exceeded
- `503`: Service temporarily unavailable

## Security Best Practices

### 1. API Key Management
- Store keys in secure environment variables
- Rotate keys regularly (quarterly)
- Use different keys for dev/staging/production
- Monitor API key usage

### 2. Data Protection
- Encrypt sensitive data in transit and at rest
- Implement request/response logging (without sensitive data)
- Use HTTPS for all communications
- Comply with GDPR/local privacy laws

### 3. Network Security
- Whitelist IP addresses where possible
- Use VPN for government API connections
- Implement request signing for critical APIs
- Monitor for suspicious activity

## Testing Guide

### 1. Sandbox Environment Setup
Most services provide sandbox environments:

**Trulioo Sandbox**: `https://api.globaldatacompany.com`
**Jumio Sandbox**: Test credentials available
**Onfido Sandbox**: Separate API keys provided
**AWS**: Use separate test account

### 2. Test Data
Each service provides specific test data:

**Trulioo Test Person**:
- Name: "John Smith"
- DOB: "1990-01-01"
- Returns: Verified

**Jumio Test Documents**: 
- Use sample documents from documentation
- Test various document types

### 3. Integration Testing
```bash
# Test complete workflow
./scripts/test-integration.sh

# Test individual services
./scripts/test-trulioo.sh
./scripts/test-jumio.sh
```

## Performance Optimization

### Response Times (Typical):
- **Government APIs**: 2-5 seconds
- **Trulioo**: 3-8 seconds  
- **Jumio**: 10-30 seconds
- **Onfido**: 30-120 seconds
- **AWS Textract**: 2-10 seconds
- **Twilio**: 1-3 seconds

### Optimization Strategies:
1. **Parallel Processing**: Run multiple verifications simultaneously
2. **Async Processing**: Don't block user interface
3. **Smart Routing**: Route to fastest available service
4. **Connection Pooling**: Reuse HTTP connections
5. **Caching**: Cache OCR results and verification data

## Compliance & Audit

### Audit Trail Requirements:
- Log all API requests/responses
- Track verification decisions
- Maintain data lineage
- Export reports for compliance

### GDPR Compliance:
- Implement data retention policies
- Provide data export functionality  
- Allow data deletion requests
- Maintain consent records

This real-world API integration provides enterprise-grade verification capabilities with proper fallbacks, monitoring, and compliance features for production deployment in Jamaica's KYC infrastructure.