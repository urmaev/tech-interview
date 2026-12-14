# Task: promo code activation

Implement activatePromoCode(code, clientId).

Business rules:
- A promo code can be activated at most 10 times in total (maxActivations).
- Each client can activate a given promo code at most once.
- A promo code cannot be activated after validUntil.
- Every promo code has a category (e.g. RETAIL, PREMIUM). Only eligible clients
  may activate it. Eligibility means the client is ACTIVE and belongs to the
  promo code's category. It is checked by ClientServiceApiClient using the client ID
  and promo code category.
- After successful activation, the service must send a PromoCodeActivated event
  to Kafka. The actual benefit is applied by a downstream consumer of that event.

The service runs as multiple instances behind a load balancer. The business rules
must hold under concurrent requests. The endpoint must return the activation
outcome in the HTTP response (synchronous flow).

You may add repository methods, DB columns, constraints and indexes as needed.
