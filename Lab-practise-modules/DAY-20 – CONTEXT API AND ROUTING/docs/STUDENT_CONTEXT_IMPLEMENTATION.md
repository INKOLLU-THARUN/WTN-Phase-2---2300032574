# Student Context Implementation

`StudentProvider` owns the shared student array and exposes add, update, delete and clear operations. State updates use functional `setStudents` updates so changes remain synchronized across all consumers.

The provider loads valid arrays from `day20-students` in localStorage and persists later state changes. Invalid or missing JSON safely falls back to sample records.
