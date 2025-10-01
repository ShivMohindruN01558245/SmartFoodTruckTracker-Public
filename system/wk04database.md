# Database Status Update

## Recent and current progress
The database is online and syncing with the app. Current Firestore collections and key fields:

- **orders**
  - Fields (present): `customerEmail`, `customerId`, `customerName`, `customerPhone`, `estimatedReadyTime`, `itemCount`, `items[] {category, description, itemId, ...}`
  - Suggested adds: `status` (“placed/accepted/ready/completed/cancelled”), `truckId`, `subtotal`, `tax`, `total`, `paymentMethod`, `createdAt`, `updatedAt`

- **users**
  - Fields: `uid`, `name`, `email`, `phone`, `role` (“customer” / “truckOwner”), `favorites[]`, `lastLogin`, `createdAt`

- **trucks**
  - Fields: `truckId`, `name`, `cuisine`, `menu[] {itemId, name, price, category, description, isAvailable}`, `location {lat,lng}`, `isOpen`, `hours`, `logoUrl`, `ratingAvg`, `ratingCount`, `ownerId`

- **feedbacks**
  - Fields: `userId`, `orderId`, `truckId`, `rating` (1–5), `comment`, `createdAt`

> Notes:
> - Use `createdAt`/`updatedAt` with Firestore `serverTimestamp` for sorting and history.
> - Set `status` on orders to power the kitchen/driver views and notifications.

---

## Problems and hyperlinks/urls to potential solutions

- **Payments not implemented**
  - Stripe Firestore extension: https://firebase.google.com/products/extensions/firestore-stripe-payments  
  - Stripe Android guide: https://stripe.com/docs/payments/accept-a-payment?platform=android

- **Security rules hardening**
  - Get started + samples: https://firebase.google.com/docs/firestore/security/get-started  
  - Validating data with Rules: https://firebase.google.com/docs/rules/samples

- **Query performance & indexing**
  - Indexes and compound queries: https://firebase.google.com/docs/firestore/query-data/indexing  
  - Pagination (cursors): https://firebase.google.com/docs/firestore/query-data/query-cursors

- **Timestamps**
  - Server timestamps: https://firebase.google.com/docs/firestore/manage-data/add-data#server_timestamp

- **Maps & live truck location**
  - Google Maps SDK (Android): https://developers.google.com/maps/documentation/android-sdk  
  - Geoqueries (nearby trucks): https://github.com/firebase/geofire-java

- **Workflow automation**
  - Cloud Functions (auto-update order `status`, compute totals, send notifications): https://firebase.google.com/docs/functions

- **Backups**
  - Export/Import: https://cloud.google.com/firestore/docs/manage-data/export-import

---

## Financial

### Expenditures since previous report
- **GPS HAT** — **$43.63 CAD**  
  https://www.digikey.ca/en/products/detail/adafruit-industries-llc/2324/5356876  
- **ANALOG TO DIGITAL (ADC)** — **$14.50 CAD**  
  https://www.digikey.ca/en/products/detail/adafruit-industries-llc/1083/4990763  
- **Sensors (fingerprint, proximity, ToF, GPS)** — **~$132 CAD**  
- **Raspberry Pi 4 + SD + power** — **~$120 CAD**  
- **Misc. electronics (breadboards, wiring, headers)** — **~$25 CAD**

> Add any team-member receipts here as they come in.

### Planned future expenses
- **Parts kits (x4)** — ~**$400 CAD** (≈$100 each)
- **Extra sensors for redundancy/testing** — ~**$100 CAD**
- **Misc. components** — ~**$50 CAD**
- **Cloud costs** (Firebase Blaze, based on usage) — **$25–50/month**
- **Google Maps API usage** — small monthly cost after free credits
- **Stripe processing fees** — ~**2.9% + $0.30**/transaction
- **Google Play developer account** (one-time) — **$25 USD**
- **Domain + small landing page** — **$20–30 CAD/year**
- **Android test device** (if needed) — **$150–250 CAD** one-time
