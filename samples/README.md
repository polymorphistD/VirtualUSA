# Sample Input Files

This directory contains sample input files for testing the Instructions Capture Service API.

## Files

### CSV Files
- **trades_sample.csv**: Sample CSV file with multiple trade instructions
  - Format: CSV with header row
  - Columns: account_number, security_id, trade_type, quantity, price, trade_date, currency

### JSON Files
- **trades_sample_single.json**: Single trade instruction object
  - Format: JSON object
  - Fields: accountNumber, securityId, tradeType, quantity, price, tradeDate, currency

- **trades_sample_array.json**: Array of trade instructions
  - Format: JSON array
  - Contains multiple trade instruction objects

### Postman Collection
- **Instructions_Capture_Service.postman_collection.json**: Postman collection with all API endpoints
  - Import this file into Postman to test the API
  - Includes pre-configured requests for CSV and JSON file uploads
  - Includes Swagger UI endpoints

## Usage

### Using Postman
1. Import the `Instructions_Capture_Service.postman_collection.json` file into Postman
2. Update the `baseUrl` variable if needed (default: http://localhost:8080)
3. Select a request and attach the appropriate sample file
4. Send the request

### Using cURL

#### Upload CSV File
```bash
curl -X POST http://localhost:8080/api/trades/upload/csv \
  -F "file=@trades_sample.csv"
```

#### Upload JSON File (Single Object)
```bash
curl -X POST http://localhost:8080/api/trades/upload/json \
  -F "file=@trades_sample_single.json"
```

#### Upload JSON File (Array)
```bash
curl -X POST http://localhost:8080/api/trades/upload/json \
  -F "file=@trades_sample_array.json"
```

## File Format Requirements

### CSV Format
- Header row required: `account_number,security_id,trade_type,quantity,price,trade_date,currency`
- Account number: 6-20 digits
- Security ID: Alphanumeric, 2-20 characters
- Trade type: Buy, Sell, B, or S
- Quantity: Positive number
- Price: Positive number
- Trade date: ISO format (YYYY-MM-DD)
- Currency: ISO 4217 format (e.g., USD, EUR, GBP)

### JSON Format
- Single object or array of objects
- Fields:
  - `accountNumber`: String (6-20 digits)
  - `securityId`: String (2-20 alphanumeric characters)
  - `tradeType`: String ("Buy", "Sell", "B", or "S")
  - `quantity`: Number (positive)
  - `price`: Number (positive)
  - `tradeDate`: String (ISO format: YYYY-MM-DD)
  - `currency`: String (ISO 4217 format)

## Expected Response

### Success Response (200 OK)
```
CSV file processed successfully
```
or
```
JSON file processed successfully
```

### Error Response (400 Bad Request)
```
File is empty
```
or
```
File must be a CSV file
```
or
```
File must be a JSON file
```

### Error Response (500 Internal Server Error)
```
Error processing CSV file: [error message]
```
or
```
Error processing JSON file: [error message]
```

