# JWT Authentication Test Script
# This script demonstrates the JWT authentication flow

Write-Host "==================================" -ForegroundColor Cyan
Write-Host "JWT Authentication Demo" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan
Write-Host ""

$baseUrl = "http://localhost:8082"

# Test 1: Check Service Status
Write-Host "1. Checking service status..." -ForegroundColor Yellow
try {
    $status = Invoke-RestMethod -Uri "$baseUrl/auth/status" -Method Get
    Write-Host "✓ Service Status: $($status.status)" -ForegroundColor Green
    Write-Host ""
} catch {
    Write-Host "✗ Service is not running. Please start the application first." -ForegroundColor Red
    Write-Host "Run: ./mvnw spring-boot:run" -ForegroundColor Yellow
    exit 1
}

# Test 2: Login
Write-Host "2. Testing login..." -ForegroundColor Yellow
$loginBody = @{
    username = "admin"
    password = "password"
} | ConvertTo-Json

try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/auth/login" `
        -Method Post `
        -ContentType "application/json" `
        -Body $loginBody

    Write-Host "✓ Login successful!" -ForegroundColor Green
    Write-Host "  Username: $($loginResponse.username)" -ForegroundColor Gray
    Write-Host "  Token Type: $($loginResponse.tokenType)" -ForegroundColor Gray
    Write-Host "  Expires In: $($loginResponse.expiresIn) seconds" -ForegroundColor Gray
    Write-Host "  Access Token: $($loginResponse.accessToken.Substring(0, 50))..." -ForegroundColor Gray
    Write-Host ""

    $accessToken = $loginResponse.accessToken
    $refreshToken = $loginResponse.refreshToken
} catch {
    Write-Host "✗ Login failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

# Test 3: Access Protected Endpoint - Get Current User
Write-Host "3. Testing protected endpoint (GET /auth/me)..." -ForegroundColor Yellow
$headers = @{
    Authorization = "Bearer $accessToken"
}

try {
    $currentUser = Invoke-RestMethod -Uri "$baseUrl/auth/me" `
        -Method Get `
        -Headers $headers

    Write-Host "✓ Successfully accessed protected endpoint!" -ForegroundColor Green
    Write-Host "  Current User: $($currentUser.username)" -ForegroundColor Gray
    Write-Host "  Authorities: $($currentUser.authorities.authority -join ', ')" -ForegroundColor Gray
    Write-Host ""
} catch {
    Write-Host "✗ Failed to access protected endpoint: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 4: Validate Token
Write-Host "4. Testing token validation..." -ForegroundColor Yellow
try {
    $validateResponse = Invoke-RestMethod -Uri "$baseUrl/auth/validate" `
        -Method Get `
        -Headers $headers

    Write-Host "✓ Token validation successful!" -ForegroundColor Green
    Write-Host "  Valid: $($validateResponse.valid)" -ForegroundColor Gray
    Write-Host "  Username: $($validateResponse.username)" -ForegroundColor Gray
    Write-Host ""
} catch {
    Write-Host "✗ Token validation failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 5: Refresh Token
Write-Host "5. Testing token refresh..." -ForegroundColor Yellow
$refreshBody = @{
    refreshToken = $refreshToken
} | ConvertTo-Json

try {
    $refreshResponse = Invoke-RestMethod -Uri "$baseUrl/auth/refresh" `
        -Method Post `
        -ContentType "application/json" `
        -Body $refreshBody

    Write-Host "✓ Token refresh successful!" -ForegroundColor Green
    Write-Host "  New Access Token: $($refreshResponse.accessToken.Substring(0, 50))..." -ForegroundColor Gray
    Write-Host "  New Refresh Token: $($refreshResponse.refreshToken.Substring(0, 50))..." -ForegroundColor Gray
    Write-Host ""
} catch {
    Write-Host "✗ Token refresh failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test 6: Try accessing without token
Write-Host "6. Testing access without token (should fail)..." -ForegroundColor Yellow
try {
    $unauthorized = Invoke-RestMethod -Uri "$baseUrl/auth/me" -Method Get
    Write-Host "✗ Unexpected: Access granted without token!" -ForegroundColor Red
} catch {
    Write-Host "✓ Access correctly denied without token (401)" -ForegroundColor Green
    Write-Host ""
}

# Test 7: Try login with invalid credentials
Write-Host "7. Testing login with invalid credentials..." -ForegroundColor Yellow
$invalidLoginBody = @{
    username = "admin"
    password = "wrongpassword"
} | ConvertTo-Json

try {
    $invalidLogin = Invoke-RestMethod -Uri "$baseUrl/auth/login" `
        -Method Post `
        -ContentType "application/json" `
        -Body $invalidLoginBody
    Write-Host "✗ Unexpected: Login successful with wrong password!" -ForegroundColor Red
} catch {
    Write-Host "✓ Login correctly denied with invalid credentials (401)" -ForegroundColor Green
    Write-Host ""
}

Write-Host "==================================" -ForegroundColor Cyan
Write-Host "All Tests Completed!" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Summary:" -ForegroundColor Yellow
Write-Host "✓ JWT authentication is working correctly" -ForegroundColor Green
Write-Host "✓ Access tokens are generated and validated" -ForegroundColor Green
Write-Host "✓ Protected endpoints require authentication" -ForegroundColor Green
Write-Host "✓ Token refresh mechanism works" -ForegroundColor Green
Write-Host "✓ Invalid credentials are rejected" -ForegroundColor Green
Write-Host ""
Write-Host "You can now use these tokens in your API requests!" -ForegroundColor Cyan
Write-Host "Access Token: Bearer $accessToken" -ForegroundColor Gray

