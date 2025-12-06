# Credeer KYC API Documentation

## Overview
This is the REST API for the Credeer KYC (Know Your Customer) system designed specifically for Jamaica. The system handles person registration, identity verification, and KYC status management.

## Base URL
```
http://localhost:8080/api/v1
```

## Authentication
*Note: Authentication will be implemented in future versions*

## API Endpoints

### Person Management

#### 1. Register a New Person
- **POST** `/persons`
- **Description**: Register a new person for KYC processing
- **Request Body**:
```json
{
  "firstName": "John",
  "middleName": "Anthony",
  "lastName": "Brown",
  "dateOfBirth": "1990-05-15",
  "gender": "MALE",
  "nationality": "Jamaican",
  "address": {
    "street": "123 Hope Road",
    "parish": "Kingston",
    "country": "Jamaica"
  },
  "contact": {
    "email": "john.brown@email.com",
    "phoneNumber": "8761234567"
  },
  "identity": {
    "idType": "NATIONAL_ID",
    "trn": "123456789",
    "idNumber": "ID123456789",
    "expiryDate": "2030-12-31T00:00:00.000+00:00"
  },
  "employment": {
    "employerName": "ABC Company",
    "occupation": "Software Engineer",
    "annualIncome": 1200000,
    "status": "EMPLOYED"
  }
}
```
- **Response**: `201 Created` with person details

#### 2. Get Person by ID
- **GET** `/persons/{id}`
- **Description**: Retrieve person details by ID
- **Response**: `200 OK` with person details or `404 Not Found`

#### 3. Get Person by TRN
- **GET** `/persons/trn/{trn}`
- **Description**: Retrieve person details by TRN (Tax Registration Number)
- **Example**: `/persons/trn/123456789`
- **Response**: `200 OK` with person details or `404 Not Found`

#### 4. Get All Persons (Paginated)
- **GET** `/persons`
- **Query Parameters**:
  - `page` (default: 0)
  - `size` (default: 20)
  - `sortBy` (default: "id")
  - `sortDir` (default: "asc")
- **Example**: `/persons?page=0&size=10&sortBy=lastName&sortDir=desc`
- **Response**: `200 OK` with paginated person list

#### 5. Get Persons by KYC Status
- **GET** `/persons/status/{status}`
- **Description**: Get all persons with specific KYC status
- **Valid Status Values**: `VERIFIED`, `PENDING`, `REJECTED`
- **Example**: `/persons/status/PENDING`
- **Response**: `200 OK` with list of persons

#### 6. Update Person Details
- **PUT** `/persons/{id}`
- **Description**: Update person information
- **Request Body**: Same as registration request
- **Response**: `200 OK` with updated person details or `404 Not Found`

#### 7. Update KYC Status
- **PATCH** `/persons/{id}/status`
- **Description**: Update KYC status and verification status
- **Request Body**:
```json
{
  "kycStatus": "VERIFIED",
  "identityVerificationStatus": "VERIFIED",
  "comment": "All documents verified successfully",
  "verifiedBy": "admin@credeer.com"
}
```
- **Response**: `200 OK` with updated person details

### KYC Statistics

#### 8. Get KYC Statistics
- **GET** `/kyc/statistics`
- **Description**: Get overall KYC statistics
- **Response**:
```json
{
  "totalPersons": 150,
  "verifiedCount": 120,
  "pendingCount": 25,
  "rejectedCount": 5,
  "verificationRate": 80.0,
  "pendingRate": 16.67,
  "rejectionRate": 3.33
}
```

### Validation Utilities

#### 9. Get Jamaica Parishes
- **GET** `/validation/parishes`
- **Description**: Get list of valid Jamaica parishes
- **Response**: Array of parish names

#### 10. Validate TRN
- **POST** `/validation/trn`
- **Request Body**:
```json
{
  "trn": "123456789"
}
```
- **Response**:
```json
{
  "valid": true,
  "message": "Valid TRN format"
}
```

#### 11. Validate Phone Number
- **POST** `/validation/phone`
- **Request Body**:
```json
{
  "phoneNumber": "8761234567"
}
```
- **Response**:
```json
{
  "valid": true,
  "message": "Valid Jamaica phone number"
}
```

#### 12. Validate Parish
- **POST** `/validation/parish`
- **Request Body**:
```json
{
  "parish": "Kingston"
}
```
- **Response**:
```json
{
  "valid": true,
  "message": "Valid Jamaica parish"
}
```

## Data Models

### Enums

#### Gender
- `MALE`
- `FEMALE`
- `Other`

#### IDType
- `PASSPORT`
- `DRIVER_LICENSE`
- `NATIONAL_ID`

#### KYCStatus
- `VERIFIED`
- `PENDING`
- `REJECTED`

#### EmploymentStatus
- `EMPLOYED`
- `UNEMPLOYED`
- `SELF_EMPLOYED`
- `STUDENT`
- `RETIRED`

#### VerificationStatus
- `UNVERIFIED`
- `VERIFIED`
- `PENDING`
- `REJECTED`

### Jamaica-Specific Validations

#### TRN (Tax Registration Number)
- Must be exactly 9 digits
- Pattern: `\d{9}`

#### Phone Number
- Accepts formats:
  - `+1876XXXXXXX` (international format)
  - `876XXXXXXX` (local with area code)
  - `XXXXXXX` (7 digits only)

#### Parishes
Valid Jamaica parishes:
- Kingston, St. Andrew, St. Catherine, Clarendon, Manchester
- St. Elizabeth, Westmoreland, Hanover, St. James, Trelawny
- St. Ann, St. Mary, Portland, St. Thomas

## Error Responses

### Validation Errors (400 Bad Request)
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid input parameters",
  "path": "/api/v1/persons",
  "validationErrors": {
    "firstName": "First name is required",
    "trn": "TRN must be 9 digits"
  }
}
```

### Not Found (404)
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Person not found with ID: 123",
  "path": "/api/v1/persons/123"
}
```

### Conflict (409)
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 409,
  "error": "Conflict",
  "message": "Person with TRN 123456789 already exists",
  "path": "/api/v1/persons"
}
```

## Usage Examples

### Register a Person with cURL
```bash
curl -X POST http://localhost:8080/api/v1/persons \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Brown",
    "dateOfBirth": "1990-05-15",
    "gender": "MALE",
    "nationality": "Jamaican",
    "address": {
      "street": "123 Hope Road",
      "parish": "Kingston",
      "country": "Jamaica"
    },
    "contact": {
      "email": "john.brown@email.com",
      "phoneNumber": "8761234567"
    },
    "identity": {
      "idType": "NATIONAL_ID",
      "trn": "123456789",
      "idNumber": "ID123456789"
    },
    "employment": {
      "status": "EMPLOYED",
      "annualIncome": 1200000
    }
  }'
```

### Get KYC Statistics
```bash
curl http://localhost:8080/api/v1/kyc/statistics
```

### Update KYC Status
```bash
curl -X PATCH http://localhost:8080/api/v1/persons/1/status \
  -H "Content-Type: application/json" \
  -d '{
    "kycStatus": "VERIFIED",
    "identityVerificationStatus": "VERIFIED",
    "comment": "Documents verified successfully"
  }'
```