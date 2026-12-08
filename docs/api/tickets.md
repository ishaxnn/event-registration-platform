# Ticket API

## Load a ticket QR

`GET /api/tickets/{code}/qr` returns a PNG image. The ticket owner or an admin must authenticate. The response is marked `Cache-Control: no-store` because the QR code grants access to ticket details.

Example:

```powershell
Invoke-WebRequest -Uri "http://localhost:8080/api/tickets/TICKET_CODE/qr" `
  -Headers @{ Authorization = "Bearer $token" } -OutFile ticket.png
```

## Validate at the door

`GET /api/admin/tickets/{code}` requires an admin token and returns ticket validation details. Treat ticket codes as private credentials; avoid putting them in logs, public URLs, or screenshots.
