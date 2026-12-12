# Demo payment testing

This project includes a **local payment simulator**, not a live Razorpay integration. It does not create a Razorpay order, call UPI, authorize a card, or transfer/collect money.

## POS options

- **Cash**: completes the sale directly and records `CASH`.
- **QR payment (removed) (Demo)**: the backend creates a one-time demo payment reference. The frontend displays a QR containing only a `SMARTRETAIL-DEMO-PAYMENT` text payload. Scan it with a phone camera to inspect the payload, then click **I scanned the demo QR**. This confirms the simulated payment through the backend; it does not open a UPI app.
- **Card (Demo)**: the backend generates a random six-digit OTP and returns it to the UI for testing. Enter the displayed test OTP and verify it. Real card OTPs must never be generated or displayed by a POS application.

After a demo payment is confirmed, the sale endpoint checks that the payment reference is confirmed, that its method matches, and that its amount exactly matches the server-calculated sale total. The reference is consumed once. The selected payment method is saved on the sale and returned in the sale response/receipt.

## API endpoints

- `POST /api/payments/demo/start` — authenticated; body: `{ "method": "CARD" | "RAZORPAY_QR", "amount": 123.45 }`.
- `POST /api/payments/demo/confirm` — authenticated; body: `{ "reference": "DEMO-...", "otp": "123456" }` (OTP is required for CARD; ignored for QR).
- `POST /api/sales` — include `paymentMethod` and, for CARD/RAZORPAY_QR, the verified `paymentReference`.

Demo sessions are held in backend memory and are lost when Spring Boot restarts. This is intentional for a test-only flow. Do not deploy this simulator as a production payment processor. For real Razorpay payments, use Razorpay Test Mode with server-side order creation and signature verification; production mode additionally requires live credentials and actual gateway callbacks.
