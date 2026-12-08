# Data model

- **User** stores a normalized email, display name, BCrypt password hash, and role.
- **Event** stores event details, start time, capacity, and the count of confirmed seats.
- **Registration** connects one user to one event and tracks confirmed, waitlisted, or cancelled state plus waitlist ordering.
- **Ticket** stores the private ticket code associated with a confirmed registration.

The event's registered count represents confirmed seats, not waitlisted attendees. Registration changes and the corresponding event count update together in a transaction. Do not manually edit counts in the database; doing so can make availability inconsistent with registrations.
