# Test attendant and request creation
$attBody = @{ id='att-test-1'; name='Maria'; team='Cartao' } | ConvertTo-Json
$att = Invoke-RestMethod -Uri 'http://localhost:8080/attendants' -Method Post -Body $attBody -ContentType 'application/json'
Write-Host "Attendant created: $($att | ConvertTo-Json)"

# Create a request
$reqBody = @{ user='customer1'; type='Cartao'; info='Problema no cartao' } | ConvertTo-Json
$req = Invoke-RestMethod -Uri 'http://localhost:8080/requests' -Method Post -Body $reqBody -ContentType 'application/json'
Write-Host "Request created: $($req | ConvertTo-Json)"

# Check request status
Start-Sleep -Seconds 1
$reqId = $req.id
$reqStatus = Invoke-RestMethod -Uri "http://localhost:8080/requests/$reqId" -Method Get
Write-Host "Request status: $($reqStatus | ConvertTo-Json)"
